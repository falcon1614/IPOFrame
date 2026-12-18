from datetime import date

import httpx

from app.core.config import Settings
from app.adapters.sec_edgar import SecEdgarAdapter


class SecIndexAdapter:

    FORMS = {
        "S-1", "S-1/A", "F-1", "F-1/A"
    }

    def __init__(self, settings: Settings):
        self.settings = settings

    @staticmethod
    def index_url(day: date) -> str:

        quarter = (day.month - 1) // 3 + 1

        return (
            "https://www.sec.gov/Archives/edgar/"
            f"daily-index/{day.year}/QTR{quarter}/"
            f"master.{day:%Y%m%d}.idx"
        )

    @classmethod
    def parse(cls, content: str) -> list[str]:

        identifiers = set()

        for line in content.splitlines():

            fields = line.split("|")

            if len(fields) != 5:
                continue

            cik, _, form, _, _ = fields

            if form not in cls.FORMS:
                continue

            identifiers.add(
                SecEdgarAdapter.normalize_cik(cik)
            )

        return sorted(identifiers)

    async def discover(self, day: date) -> list[str]:

        if not self.settings.sec_user_agent.strip():
            raise ValueError("SEC_USER_AGENT is required")

        async with httpx.AsyncClient(
            timeout=self.settings.request_timeout,
            headers={
                "User-Agent": self.settings.sec_user_agent
            },
        ) as client:

            response = await client.get(
                self.index_url(day)
            )

            response.raise_for_status()

            return self.parse(response.text)
