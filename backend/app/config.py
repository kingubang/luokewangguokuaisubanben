from pydantic_settings import BaseSettings
from functools import lru_cache


class Settings(BaseSettings):
    """应用配置"""
    # 应用
    APP_NAME: str = "洛克世界频道"
    APP_VERSION: str = "1.0.0"
    DEBUG: bool = True

    # 数据库 - 使用SQLite作为开发数据库
    DATABASE_URL: str = "sqlite+aiosqlite:///./lok_world.db"
    SYNC_DATABASE_URL: str = "sqlite:///./lok_world.db"

    # JWT
    SECRET_KEY: str = "dev-secret-key-change-in-production"
    ALGORITHM: str = "HS256"
    ACCESS_TOKEN_EXPIRE_MINUTES: int = 60 * 24  # 24小时

    # 第三方登录配置
    WECHAT_APP_ID: str = "your-wechat-app-id"
    WECHAT_APP_SECRET: str = "your-wechat-app-secret"
    QQ_APP_ID: str = "your-qq-app-id"
    QQ_APP_KEY: str = "your-qq-app-key"
    
    # 基础URL（用于回调）
    BASE_URL: str = "http://localhost:8000"

    class Config:
        env_file = ".env"


@lru_cache()
def get_settings() -> Settings:
    return Settings()
