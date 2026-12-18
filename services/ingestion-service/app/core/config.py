from functools import lru_cache

from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    app_name: str = "IPOFrame Ingestion Service"
    environment: str = "development"

    sec_user_agent: str = ""
    sec_base_url: str = "https://data.sec.gov"

    request_timeout: float = 30.0
    sec_request_interval: float = 0.25

    raw_data_directory: str = "data/raw"

    ipo_core_url: str = "http://127.0.0.1:8080"
    ipo_ingestion_token: str = ""

    model_config = SettingsConfigDict(
        env_file=".env",
        extra="ignore",
    )


@lru_cache
def get_settings() -> Settings:
    return Settings()
