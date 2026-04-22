from pydantic import BaseModel, Field
from typing import Optional
from datetime import datetime
from decimal import Decimal


class VipOrderCreate(BaseModel):
    """创建VIP订单"""
    vip_level: str = Field(..., description="VIP等级 monthly/yearly")
    duration_days: int = Field(30, description="时长（天）")
    payment_method: Optional[str] = Field(None, description="支付方式")


class VipOrderResponse(BaseModel):
    """VIP订单响应"""
    id: int
    order_no: str
    user_id: int
    vip_level: str
    amount: Decimal
    currency: str = "CNY"
    payment_method: Optional[str] = None
    transaction_id: Optional[str] = None
    duration_days: int
    start_time: Optional[datetime] = None
    end_time: Optional[datetime] = None
    status: str = "pending"
    created_at: Optional[datetime] = None
    paid_at: Optional[datetime] = None

    class Config:
        from_attributes = True


class VipStatusResponse(BaseModel):
    """VIP状态响应"""
    is_vip: bool
    vip_level: str = "none"
    expire_time: Optional[datetime] = None
    days_remaining: int = 0
