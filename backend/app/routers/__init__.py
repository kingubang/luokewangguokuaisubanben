# Routers package
from app.routers.pet import router as pet_router
from app.routers.user import router as user_router
from app.routers.auth import router as auth_router
from app.routers.post import router as post_router
from app.routers.comment import router as comment_router
from app.routers.chat_message import router as chat_router
from app.routers.lineup import router as lineup_router
from app.routers.vip import router as vip_router
from app.routers.category import router as category_router
from app.routers.websocket import router as websocket_router

__all__ = [
    "pet_router",
    "user_router",
    "auth_router",
    "post_router",
    "comment_router",
    "chat_router",
    "lineup_router",
    "vip_router",
    "category_router",
    "websocket_router"
]
