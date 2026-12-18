from datetime import date

from app.adapters.sec_index import SecIndexAdapter


def test_index_url():
    assert SecIndexAdapter.index_url(
        date(2026, 12, 17)
    ).endswith(
        "/2026/QTR4/master.20261217.idx"
    )


def test_first_quarter():
    assert "/QTR1/" in SecIndexAdapter.index_url(
        date(2026, 1, 5)
    )


def test_discovery_filters_forms():

    content = """
1234567|Test Company|S-1|2026-12-17|file.txt
1234567|Test Company|S-1/A|2026-12-17|file2.txt
7654321|Another Company|10-K|2026-12-17|file3.txt
"""

    assert SecIndexAdapter.parse(content) == [
        "0001234567"
    ]


def test_empty_index():
    assert SecIndexAdapter.parse("") == []
