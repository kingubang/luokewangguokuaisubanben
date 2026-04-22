from fastapi import APIRouter, WebSocket, WebSocketDisconnect, Depends, Query
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select
from typing import Dict, List
from datetime import datetime
import json
import asyncio
from app.database import get_db, AsyncSessionLocal
from app.models.chat_message import ChatMessage, MessageType

router = APIRouter(tags=["WebSocket"])


class ConnectionManager:
    """WebSocket连接管理器"""
    
    def __init__(self):
        self.active_connections: Dict[str, List[WebSocket]] = {}
        self.user_info: Dict[WebSocket, dict] = {}
        self.lock = asyncio.Lock()
    
    async def connect(self, websocket: WebSocket, channel: str, user_info: dict):
        await websocket.accept()
        async with self.lock:
            if channel not in self.active_connections:
                self.active_connections[channel] = []
            self.active_connections[channel].append(websocket)
            self.user_info[websocket] = user_info
    
    def disconnect(self, websocket: WebSocket, channel: str):
        if channel in self.active_connections:
            if websocket in self.active_connections[channel]:
                self.active_connections[channel].remove(websocket)
            if not self.active_connections[channel]:
                del self.active_connections[channel]
        if websocket in self.user_info:
            del self.user_info[websocket]
    
    async def broadcast(self, channel: str, message: dict, exclude: WebSocket = None):
        if channel not in self.active_connections:
            return
        disconnected = []
        for connection in self.active_connections[channel]:
            if connection == exclude:
                continue
            try:
                await connection.send_json(message)
            except Exception:
                disconnected.append(connection)
        for conn in disconnected:
            self.disconnect(conn, channel)
    
    async def send_personal(self, websocket: WebSocket, message: dict):
        try:
            await websocket.send_json(message)
        except Exception:
            self.disconnect_all(websocket)
    
    def disconnect_all(self, websocket: WebSocket):
        for channel in list(self.active_connections.keys()):
            self.disconnect(websocket, channel)
    
    def get_channel_count(self, channel: str) -> int:
        return len(self.active_connections.get(channel, []))


manager = ConnectionManager()


@router.websocket("/ws/chat/{channel}")
async def websocket_chat(
    websocket: WebSocket,
    channel: str = "world",
    token: str = Query(None)
):
    """世界频道WebSocket连接"""
    user_id = None
    nickname = "匿名用户"
    
    if token:
        try:
            user_id = int(token)
        except ValueError:
            pass
    
    user_info = {"user_id": user_id, "nickname": nickname}
    await manager.connect(websocket, channel, user_info)
    
    await manager.send_personal(websocket, {
        "type": "system",
        "content": f"欢迎来到{channel}频道！",
        "timestamp": datetime.now().isoformat()
    })
    
    await manager.broadcast(channel, {
        "type": "user_joined",
        "user_id": user_id,
        "nickname": nickname,
        "online_count": manager.get_channel_count(channel),
        "timestamp": datetime.now().isoformat()
    }, exclude=websocket)
    
    try:
        while True:
            data = await websocket.receive_text()
            try:
                message_data = json.loads(data)
            except json.JSONDecodeError:
                await manager.send_personal(websocket, {
                    "type": "error",
                    "content": "消息格式错误"
                })
                continue
            
            message_type = message_data.get("type", "text")
            content = message_data.get("content", "")
            
            if not content or len(content) > 500:
                continue
            
            async with AsyncSessionLocal() as db:
                try:
                    chat_message = ChatMessage(
                        user_id=user_id or 0,
                        content=content,
                        message_type=MessageType(message_type),
                        channel=channel,
                        is_reviewed=1
                    )
                    db.add(chat_message)
                    await db.commit()
                    await db.refresh(chat_message)
                except Exception:
                    continue
            
            await manager.broadcast(channel, {
                "type": "message",
                "id": chat_message.id,
                "user_id": user_id,
                "nickname": nickname,
                "content": content,
                "message_type": message_type,
                "timestamp": datetime.now().isoformat()
            })
    
    except WebSocketDisconnect:
        manager.disconnect(websocket, channel)
        await manager.broadcast(channel, {
            "type": "user_left",
            "user_id": user_id,
            "nickname": nickname,
            "online_count": manager.get_channel_count(channel),
            "timestamp": datetime.now().isoformat()
        })


@router.get("/ws/online-count/{channel}")
async def get_online_count(channel: str = "world"):
    """获取频道在线人数"""
    return {"channel": channel, "count": manager.get_channel_count(channel)}
