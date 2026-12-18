import asyncio

from datetime import datetime, timezone

from app.adapters.sec_edgar import SecEdgarAdapter
from app.services.raw_storage import RawStorage


class IngestionService:

    def __init__(
        self,
        adapter: SecEdgarAdapter,
        storage: RawStorage,
    ):
        self.adapter = adapter
        self.storage = storage

    async def ingest_sec_company(
        self,
        identifier: str,
    ) -> dict:

        cik = self.adapter.normalize_cik(identifier)

        payload = await self.adapter.fetch_submissions(cik)

        stored = await asyncio.to_thread(
            self.storage.save,
            payload,
        )

        filings = self.adapter.normalize(cik, payload)

        return {
            "source": "US_SEC_EDGAR",
            "cik": cik,
            "company_name": payload["name"],
            "fetched_at": datetime.now(timezone.utc),
            "records_found": len(filings),
            "raw_content_hash": stored["content_hash"],
            "new_raw_object": stored["created"],
            "filings": filings,
        }
