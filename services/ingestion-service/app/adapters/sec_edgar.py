import asyncio
import re

import httpx

from tenacity import (
    retry,
    retry_if_exception_type,
    stop_after_attempt,
    wait_exponential,
)

from app.adapters.base import FilingSourceAdapter
from app.core.config import Settings
from app.models.filing import FilingType, NormalizedFiling


class RetryableSourceError(Exception):
    pass


class SecEdgarAdapter(FilingSourceAdapter):

    def __init__(self, settings: Settings):
        self.settings = settings
        self._lock = asyncio.Lock()

    @staticmethod
    def normalize_cik(identifier: str) -> str:
        value = identifier.strip()

        if not re.fullmatch(r"[0-9]{1,10}", value):
            raise ValueError("Invalid SEC CIK")

        if int(value) == 0:
            raise ValueError("Invalid SEC CIK")

        return value.zfill(10)

    @retry(
        stop=stop_after_attempt(3),
        wait=wait_exponential(
            multiplier=2,
            min=2,
            max=30,
        ),
        retry=retry_if_exception_type(
            (httpx.TransportError, RetryableSourceError)
        ),
        reraise=True,
    )
    async def fetch_submissions(self, cik: str) -> dict:

        if not self.settings.sec_user_agent.strip():
            raise ValueError("SEC_USER_AGENT is required")

        url = (
            f"{self.settings.sec_base_url}"
            f"/submissions/CIK{cik}.json"
        )

        async with self._lock:
            await asyncio.sleep(
                max(
                    0.25,
                    self.settings.sec_request_interval,
                )
            )

            async with httpx.AsyncClient(
                timeout=self.settings.request_timeout,
                headers={
                    "User-Agent": self.settings.sec_user_agent,
                    "Accept": "application/json",
                },
            ) as client:

                response = await client.get(url)

                if response.status_code >= 500:
                    raise RetryableSourceError(
                        "SEC temporarily unavailable"
                    )

                # Do not automatically retry access blocks
                # or rate-limit responses.
                response.raise_for_status()

                return response.json()

    @staticmethod
    def normalize(
        cik: str,
        payload: dict,
    ) -> list[NormalizedFiling]:

        company_name = payload["name"]

        recent = payload["filings"]["recent"]

        columns = [
            recent["form"],
            recent["accessionNumber"],
            recent["filingDate"],
            recent["primaryDocument"],
        ]

        if len({len(column) for column in columns}) != 1:
            raise ValueError("Inconsistent SEC filing columns")

        accepted_forms = {
            item.value for item in FilingType
        }

        results = []

        for form, accession, filed, document in zip(*columns):

            if form not in accepted_forms:
                continue

            if not re.fullmatch(
                r"\d{10}-\d{2}-\d{6}",
                accession,
            ):
                raise ValueError("Invalid accession number")

            if not re.fullmatch(
                r"[A-Za-z0-9_.-]+",
                document,
            ) or document in {".", ".."}:
                raise ValueError("Invalid document name")

            accession_path = accession.replace("-", "")

            source_url = (
                "https://www.sec.gov/Archives/edgar/data/"
                f"{int(cik)}/{accession_path}/{document}"
            )

            results.append(
                NormalizedFiling(
                    external_record_id=accession,
                    company_name=company_name,
                    cik=cik,
                    filing_type=form,
                    filing_date=filed,
                    source_url=source_url,
                )
            )

        return results

    async def fetch_company_filings(
        self,
        identifier: str,
    ) -> list[NormalizedFiling]:

        cik = self.normalize_cik(identifier)

        payload = await self.fetch_submissions(cik)

        return self.normalize(cik, payload)
