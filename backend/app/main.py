from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from contextlib import asynccontextmanager
from app.config import get_settings
from app.database import create_tables
from app.routers import (
    pet_router,
    user_router,
    auth_router,
    post_router,
    comment_router,
    chat_router,
    lineup_router,
    vip_router,
    category_router,
    websocket_router,
)

settings = get_settings()


@asynccontextmanager
async def lifespan(app: FastAPI):
    """应用生命周期管理"""
    print(f"Starting {settings.APP_NAME} v{settings.APP_VERSION}...")
    print(f"Database: {settings.DATABASE_URL}")
    # 创建数据库表
    create_tables()
    yield
    print("Shutting down application...")


# 创建应用
app = FastAPI(
    title=settings.APP_NAME,
    version=settings.APP_VERSION,
    description="洛克世界频道 - 玩家论坛后端API",
    lifespan=lifespan
)

# CORS 配置
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 注册路由
app.include_router(pet_router)
app.include_router(user_router)
app.include_router(auth_router)
app.include_router(post_router)
app.include_router(comment_router)
app.include_router(chat_router)
app.include_router(lineup_router)
app.include_router(vip_router)
app.include_router(category_router)
app.include_router(websocket_router)


@app.get("/")
async def root():
    """根路径"""
    return {
        "name": settings.APP_NAME,
        "version": settings.APP_VERSION,
        "docs": "/docs"
    }


@app.get("/health")
async def health_check():
    """健康检查"""
    return {"status": "healthy"}
