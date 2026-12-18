from datetime import date, datetime, timezone
from enum import StrEnum

from pydantic import BaseModel, Field, HttpUrl


class FilingType(StrEnum):
    S1 = "S-1"
    S1_AMENDMENT = "S-1/A"
    F1 = "F-1"
    F1_AMENDMENT = "F-1/A"


class NormalizedFiling(BaseModel):
    source_code: str = "US_SEC_EDGAR"

    external_record_id: str

    company_name: str = Field(
        min_length=1,
        max_length=500,
    )

    cik: str = Field(pattern=r"^\d{10}$")

    filing_type: FilingType

    filing_date: date

    source_jurisdiction: str = "US"

    source_url: HttpUrl

    fetched_at: datetime = Field(
        default_factory=lambda: datetime.now(timezone.utc)
    )

    record_type: str = "REGISTRATION_FILING"

    ipo_confirmed: bool = False
