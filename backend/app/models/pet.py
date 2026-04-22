from sqlalchemy import Column, Integer, String, Text, JSON, DateTime
from sqlalchemy.sql import func
from app.database import Base
import enum


class ElementType(str, enum.Enum):
    """宠物属性类型"""
    LIGHT = "light"          # 光
    DARK = "dark"           # 暗
    FIRE = "fire"           # 火
    WATER = "water"         # 水
    GRASS = "grass"         # 草
    ELECTRIC = "electric"   # 电
    ROCK = "rock"           # 岩石
    GROUND = "ground"       # 地面
    FLYING = "flying"       # 飞行
    POISON = "poison"       # 毒
    BUG = "bug"             # 虫
    NORMAL = "normal"       # 普通
    FIGHTING = "fighting"   # 格斗
    GHOST = "ghost"         # 幽灵
    DRAGON = "dragon"       # 龙
    STEEL = "steel"         # 钢
    ICE = "ice"             # 冰
    FAIRY = "fairy"         # 妖精
    PSYCHIC = "psychic"     # 超能


class Pet(Base):
    """宠物信息表"""
    __tablename__ = "pet_info"

    id = Column(Integer, primary_key=True, autoincrement=True, comment="宠物ID")
    pet_no = Column(String(20), unique=True, nullable=False, index=True, comment="宠物编号")
    name = Column(String(50), nullable=False, index=True, comment="宠物名称")

    # 基础属性
    category = Column(String(20), nullable=False, index=True, comment="主属性类别")
    element_type = Column(String(20), nullable=False, comment="主属性")
    second_element = Column(String(20), nullable=True, comment="副属性")
    evolution_stage = Column(Integer, default=1, comment="进化阶段")

    # 血脉/系别
    blood_line = Column(String(50), nullable=True, index=True, comment="血脉/系别")

    # 种族值
    hp = Column(Integer, default=0, comment="HP种族值")
    attack = Column(Integer, default=0, comment="攻击种族值")
    defense = Column(Integer, default=0, comment="防御种族值")
    sp_attack = Column(Integer, default=0, comment="特攻种族值")
    sp_defense = Column(Integer, default=0, comment="特防种族值")
    speed = Column(Integer, default=0, comment="速度种族值")

    # 描述信息
    description = Column(Text, comment="宠物描述")
    image_url = Column(String(255), comment="宠物图片URL")
    sprites = Column(JSON, comment="精灵动画/立绘JSON")

    # 技能列表
    skills = Column(JSON, default=list, comment="技能列表")

    # 获取方式
    obtain_method = Column(String(100), comment="获取方式")

    # 稀有度
    rarity = Column(String(20), default="common", comment="稀有度")

    # 培养推荐属性
    recommended_stats = Column(JSON, comment="推荐培养属性")

    # 捕捉信息
    capture_info = Column(JSON, default=dict, comment="捕捉信息")

    # 进化信息
    evolution_info = Column(JSON, default=dict, comment="进化信息")

    # 异色信息
    variant_info = Column(JSON, default=dict, comment="变种信息")

    # 时间戳
    created_at = Column(DateTime, server_default=func.now(), comment="创建时间")
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now(), comment="更新时间")

    def __repr__(self):
        return f"<Pet {self.pet_no}: {self.name}>"
