import httpx
import pytest
import respx

from app.adapters.sec_edgar import SecEdgarAdapter
from app.core.config import Settings
from app.services.raw_storage import RawStorage
from app.services.ingestion import IngestionService


PAYLOAD = {
    "name": "Illustrative Test Company",
    "filings": {
        "recent": {
            "form": ["S-1", "10-K", "S-1/A"],
            "accessionNumber": [
                "0001234567-26-000001",
                "0001234567-26-000002",
                "0001234567-26-000003",
            ],
            "filingDate": [
                "2026-12-01",
                "2026-12-02",
                "2026-12-03",
            ],
            "primaryDocument": [
                "registration.htm",
                "annual.htm",
                "amendment.htm",
            ],
        }
    },
}


def test_normalize_cik():
    assert SecEdgarAdapter.normalize_cik(
        "1234567"
    ) == "0001234567"


@pytest.mark.parametrize(
    "value",
    ["abc", "", "-1", "12345678901", "0"],
)
def test_invalid_cik(value):
    with pytest.raises(ValueError):
        SecEdgarAdapter.normalize_cik(value)


def test_normalize_filings():
    results = SecEdgarAdapter.normalize(
        "0001234567",
        PAYLOAD,
    )

    assert len(results) == 2

    assert results[0].filing_type == "S-1"

    assert results[1].filing_type == "S-1/A"


def test_filing_is_not_confirmed_ipo():
    results = SecEdgarAdapter.normalize(
        "0001234567",
        PAYLOAD,
    )

    assert all(
        not item.ipo_confirmed for item in results
    )


def test_official_source_url():
    result = SecEdgarAdapter.normalize(
        "0001234567",
        PAYLOAD,
    )[0]

    assert str(result.source_url) == (
        "https://www.sec.gov/Archives/edgar/data/"
        "1234567/000123456726000001/registration.htm"
    )


def test_storage_deduplication(tmp_path):

    storage = RawStorage(str(tmp_path))

    first = storage.save(PAYLOAD)
    second = storage.save(PAYLOAD)

    assert first["created"] is True
    assert second["created"] is False

    assert (
        first["content_hash"]
        == second["content_hash"]
    )

    assert len(list(tmp_path.glob("*.json"))) == 1


def test_storage_different_payloads(tmp_path):

    storage = RawStorage(str(tmp_path))

    first = storage.save({"value": 1})
    second = storage.save({"value": 2})

    assert (
        first["content_hash"]
        != second["content_hash"]
    )


@pytest.mark.asyncio
@respx.mock
async def test_complete_ingestion(tmp_path):

    settings = Settings(
        sec_user_agent="IPOFrame automated test",
        sec_request_interval=0.25,
    )

    route = respx.get(
        "https://data.sec.gov/submissions/"
        "CIK0001234567.json"
    ).mock(
        return_value=httpx.Response(
            200,
            json=PAYLOAD,
        )
    )

    service = IngestionService(
        SecEdgarAdapter(settings),
        RawStorage(str(tmp_path)),
    )

    result = await service.ingest_sec_company(
        "1234567"
    )

    assert route.called

    assert result["records_found"] == 2

    assert result["new_raw_object"] is True


@pytest.mark.asyncio
@respx.mock
async def test_rate_limit_not_retried():

    settings = Settings(
        sec_user_agent="IPOFrame automated test"
    )

    route = respx.get(
        "https://data.sec.gov/submissions/"
        "CIK0001234567.json"
    ).mock(
        return_value=httpx.Response(429)
    )

    adapter = SecEdgarAdapter(settings)

    with pytest.raises(httpx.HTTPStatusError):
        await adapter.fetch_company_filings(
            "1234567"
        )

    assert route.call_count == 1
