import asyncio
import logging

from datetime import datetime, timedelta
from zoneinfo import ZoneInfo

import httpx

from app.adapters.sec_index import SecIndexAdapter
from app.services.core_client import CoreClient

logger = logging.getLogger(__name__)


async def run_sec_job(settings, ingestion):

    index = SecIndexAdapter(settings)
    core = CoreClient(settings)

    today = datetime.now(
        ZoneInfo("America/New_York")
    ).date()

    identifiers = set()

    for offset in range(1, 8):

        day = today - timedelta(days=offset)

        if day.weekday() >= 5:
            continue

        try:
            await asyncio.sleep(1)

            identifiers.update(
                await index.discover(day)
            )

        except httpx.HTTPStatusError as exc:

            if exc.response.status_code == 404:
                logger.warning(
                    "SEC index unavailable for %s", day
                )
                continue

            raise

    for cik in sorted(identifiers):

        try:
            await asyncio.sleep(1)

            result = await ingestion.ingest_sec_company(
                cik
            )

            await core.persist_filings(
                result["filings"],
                result["raw_content_hash"],
            )

            logger.info("Processed SEC filer %s", cik)

        except httpx.HTTPStatusError as exc:

            if exc.response.status_code in {403, 429}:
                logger.warning(
                    "Access restricted; stopping job"
                )
                return

            logger.exception(
                "Failed to process filer %s", cik
            )

        except Exception:
            logger.exception(
                "Failed to process filer %s", cik
            )
