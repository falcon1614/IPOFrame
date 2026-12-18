import httpx

from app.core.config import Settings
from app.models.filing import NormalizedFiling


class CoreClient:

    def __init__(self, settings: Settings):
        self.settings = settings

    async def persist_filings(
        self,
        filings: list[NormalizedFiling],
        content_hash: str,
    ) -> list[dict]:

        if not self.settings.ipo_ingestion_token:
            raise RuntimeError(
                "IPO Core service token is missing"
            )

        results = []

        async with httpx.AsyncClient(
            base_url=self.settings.ipo_core_url,
            timeout=30,
            headers={
                "X-Service-Token":
                    self.settings.ipo_ingestion_token
            },
        ) as client:

            for filing in filings:

                response = await client.post(
                    "/internal/v1/ingestion/sec/filings",
                    json={
                        "externalRecordId":
                            filing.external_record_id,
                        "companyName":
                            filing.company_name,
                        "cik":
                            filing.cik,
                        "filingType":
                            filing.filing_type.value,
                        "filingDate":
                            filing.filing_date.isoformat(),
                        "sourceUrl":
                            str(filing.source_url),
                        "rawContentHash":
                            content_hash,
                    },
                )

                response.raise_for_status()

                results.append(response.json())

        return results
