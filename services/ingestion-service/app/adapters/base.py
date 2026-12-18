from abc import ABC, abstractmethod

from app.models.filing import NormalizedFiling


class FilingSourceAdapter(ABC):

    @abstractmethod
    async def fetch_company_filings(
        self,
        identifier: str,
    ) -> list[NormalizedFiling]:
        raise NotImplementedError
