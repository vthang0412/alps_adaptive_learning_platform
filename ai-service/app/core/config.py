from pydantic import BaseSettings

class Settings(BaseSettings):
    ai_service_port: int = 8000
    class Config:
        env_prefix = "AI_SERVICE_"


settings = Settings()