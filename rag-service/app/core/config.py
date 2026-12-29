from pydantic import BaseSettings

class Settings(BaseSettings):
    rag_service_port: int = 8001
    class Config:
        env_prefix = "RAG_SERVICE_"


settings = Settings()