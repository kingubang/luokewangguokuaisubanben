from sqlalchemy import Column, Integer, String, DateTime, Enum, ForeignKey, Numeric
from sqlalchemy.sql import func
from app.database import Base
import enum


class VipLevel(str, enum.Enum):
    """VIP等级"""
    NONE = "none"       # 无
    MONTHLY = "monthly" # 月费VIP
    YEARLY = "yearly"   # 年费VIP


class VipOrder(Base):
    """VIP订单表"""
    __tablename__ = "vip_orders"

    id = Column(Integer, primary_key=True, autoincrement=True, comment="订单ID")
    order_no = Column(String(64), unique=True, nullable=False, index=True, comment="订单号")

    # 用户
    user_id = Column(Integer, ForeignKey("user_info.id"), nullable=False, index=True, comment="用户ID")

    # VIP等级
    vip_level = Column(Enum(VipLevel), default=VipLevel.NONE, comment="VIP等级")

    # 订单金额
    amount = Column(Numeric(10, 2), default=0, comment="金额")
    currency = Column(String(10), default="CNY", comment="货币")

    # 支付信息
    payment_method = Column(String(50), nullable=True, comment="支付方式")
    transaction_id = Column(String(128), nullable=True, comment="支付流水号")

    # 有效期
    duration_days = Column(Integer, default=30, comment="时长（天）")
    start_time = Column(DateTime, nullable=True, comment="开始时间")
    end_time = Column(DateTime, nullable=True, comment="结束时间")

    # 状态
    status = Column(String(20), default="pending", comment="订单状态 pending/paid/cancelled/refunded")

    # 时间戳
    created_at = Column(DateTime, server_default=func.now(), comment="创建时间")
    paid_at = Column(DateTime, nullable=True, comment="支付时间")

    def __repr__(self):
        return f"<VipOrder {self.order_no}>"
