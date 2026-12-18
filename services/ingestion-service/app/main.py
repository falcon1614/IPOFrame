import httpx

from fastapi import FastAPI, HTTPException

from app.adapters.sec_edgar import (
    SecEdgarAdapter,
    RetryableSourceError,
)

from app.core.config import get_settings
from app.services.ingestion import IngestionService
from app.services.raw_storage import RawStorage


settings = get_settings()

adapter = SecEdgarAdapter(settings)

storage = RawStorage(
    settings.raw_data_directory
)

ingestion = IngestionService(
    adapter,
    storage,
)


import os
from contextlib import asynccontextmanager
from apscheduler.schedulers.asyncio import AsyncIOScheduler
from app.jobs.sec_job import run_sec_job


@asynccontextmanager
async def lifespan(app):

    scheduler = AsyncIOScheduler(timezone="UTC")

    enabled = (
        os.getenv("ENABLE_SEC_SCHEDULER", "false")
        .lower() == "true"
    )

    if enabled:
        scheduler.add_job(
            run_sec_job,
            "interval",
            hours=6,
            args=[settings, ingestion],
            id="sec-discovery",
            max_instances=1,
            coalesce=True,
        )

        scheduler.start()

    try:
        yield
    finally:
        if scheduler.running:
            scheduler.shutdown(wait=False)


app = FastAPI(\n    lifespan=lifespan,
    title=settings.app_name,
    version="0.1.0",
    description="Internal IPOFrame data ingestion service",
)


@app.get("/health")
async def health():
    return {
        "status": "UP",
        "service": "ingestion-service",
        "environment": settings.environment,
    }


@app.get("/api/v1/sources")
async def sources():
    return [
        {
            "code": "US_SEC_EDGAR",
            "adapter_available": True,
            "scope": "Company registration filings",
            "canonical_persistence": False,
        }
    ]


@app.post("/internal/v1/ingestion/sec/{cik}")
async def ingest_sec_company(cik: str):

    try:
        adapter.normalize_cik(cik)
    except ValueError as exc:
        raise HTTPException(
            status_code=400,
            detail=str(exc),
        ) from exc

    if not settings.sec_user_agent.strip():
        raise HTTPException(
            status_code=503,
            detail="SEC source is not configured",
        )

    try:
        return await ingestion.ingest_sec_company(cik)

    except httpx.HTTPStatusError as exc:

        status = exc.response.status_code

        if status == 404:
            raise HTTPException(
                status_code=404,
                detail="SEC company not found",
            ) from exc

        if status in {403, 429}:
            raise HTTPException(
                status_code=503,
                detail="SEC access temporarily restricted",
            ) from exc

        raise HTTPException(
            status_code=502,
            detail="SEC source request failed",
        ) from exc

    except (
        httpx.TransportError,
        RetryableSourceError,
        ValueError,
        KeyError,
        TypeError,
    ) as exc:

        raise HTTPException(
            status_code=502,
            detail="Source retrieval or validation failed",
        ) from exc


@app.post("/internal/v1/persist/sec/{cik}")
async def persist_sec_company(cik: str):

    from app.services.core_client import CoreClient

    result = await ingest_sec_company(cik)

    try:
        saved = await CoreClient(
            settings
        ).persist_filings(
            result["filings"],
            result["raw_content_hash"],
        )

    except (httpx.HTTPError, RuntimeError) as exc:
        raise HTTPException(
            status_code=502,
            detail="IPO Core persistence failed",
        ) from exc

    return {
        "source": result["source"],
        "cik": result["cik"],
        "records_found": result["records_found"],
        "records_accepted": len(saved),
        "records": saved,
    }
