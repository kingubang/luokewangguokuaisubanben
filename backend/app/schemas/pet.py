from pydantic import BaseModel, Field
from typing import Optional, List
from datetime import datetime


class PetBase(BaseModel):
    """宠物基础schema"""
    pet_no: str = Field(..., description="宠物编号")
    name: str = Field(..., description="宠物名称")
    element_type: str = Field(..., description="主属性")
    second_element: Optional[str] = Field(None, description="副属性")
    category: str = Field(..., description="属性类别")
    evolution_stage: int = Field(1, description="进化阶段")
    blood_line: Optional[str] = Field(None, description="血脉/系别")
    rarity: str = Field("common", description="稀有度")
    description: Optional[str] = Field(None, description="宠物描述")
    image_url: Optional[str] = Field(None, description="宠物图片URL")
    obtain_method: Optional[str] = Field(None, description="获取方式")


class PetCreate(PetBase):
    """创建宠物"""
    hp: int = Field(0, description="HP种族值")
    attack: int = Field(0, description="攻击种族值")
    defense: int = Field(0, description="防御种族值")
    sp_attack: int = Field(0, description="特攻种族值")
    sp_defense: int = Field(0, description="特防种族值")
    speed: int = Field(0, description="速度种族值")
    skills: List[dict] = Field(default_factory=list, description="技能列表")
    recommended_stats: Optional[dict] = Field(None, description="推荐培养属性")
    capture_info: Optional[dict] = Field(None, description="捕捉信息")
    evolution_info: Optional[dict] = Field(None, description="进化信息")
    variant_info: Optional[dict] = Field(None, description="变种信息")


class PetUpdate(BaseModel):
    """更新宠物"""
    name: Optional[str] = Field(None, description="宠物名称")
    element_type: Optional[str] = Field(None, description="主属性")
    second_element: Optional[str] = Field(None, description="副属性")
    category: Optional[str] = Field(None, description="属性类别")
    evolution_stage: Optional[int] = Field(None, description="进化阶段")
    blood_line: Optional[str] = Field(None, description="血脉/系别")
    rarity: Optional[str] = Field(None, description="稀有度")
    description: Optional[str] = Field(None, description="宠物描述")
    image_url: Optional[str] = Field(None, description="宠物图片URL")
    obtain_method: Optional[str] = Field(None, description="获取方式")
    hp: Optional[int] = Field(None, description="HP种族值")
    attack: Optional[int] = Field(None, description="攻击种族值")
    defense: Optional[int] = Field(None, description="防御种族值")
    sp_attack: Optional[int] = Field(None, description="特攻种族值")
    sp_defense: Optional[int] = Field(None, description="特防种族值")
    speed: Optional[int] = Field(None, description="速度种族值")
    skills: Optional[List[dict]] = Field(None, description="技能列表")
    recommended_stats: Optional[dict] = Field(None, description="推荐培养属性")
    capture_info: Optional[dict] = Field(None, description="捕捉信息")
    evolution_info: Optional[dict] = Field(None, description="进化信息")
    variant_info: Optional[dict] = Field(None, description="变种信息")


class PetResponse(PetBase):
    """宠物响应"""
    id: int
    hp: int
    attack: int
    defense: int
    sp_attack: int
    sp_defense: int
    speed: int
    skills: List[dict] = Field(default_factory=list)
    sprites: Optional[dict] = Field(None)
    recommended_stats: Optional[dict] = Field(None)
    capture_info: Optional[dict] = Field(None)
    evolution_info: Optional[dict] = Field(None)
    variant_info: Optional[dict] = Field(None)
    created_at: Optional[datetime] = None
    updated_at: Optional[datetime] = None
    # Android兼容字段
    quality: Optional[str] = Field(None, description="品质(兼容Android)")

    class Config:
        from_attributes = True
        populate_by_name = True
    
    @classmethod
    def model_validate(cls, obj, **kwargs):
        """重写model_validate，自动映射quality字段"""
        instance = super().model_validate(obj, **kwargs)
        # 自动从rarity映射到quality
        if instance.quality is None and hasattr(obj, 'rarity'):
            instance.quality = obj.rarity
        return instance


class PetListResponse(BaseModel):
    """宠物列表响应 - 兼容Android ApiResponse"""
    code: int = Field(200, description="状态码")
    message: str = Field("success", description="消息")
    total: int = Field(0, description="总数")
    page: int = Field(1, description="当前页")
    page_size: int = Field(20, description="每页数量")
    data: dict = Field(default_factory=dict, description="数据")

    class Config:
        from_attributes = True


class PetCompareQuery(BaseModel):
    """宠物对比请求"""
    pet_ids: List[int] = Field(..., min_length=2, max_length=6, description="宠物ID列表")


class PetCompareResponse(BaseModel):
    """宠物对比响应"""
    pets: List[PetResponse]


class ElementAdvantageResponse(BaseModel):
    """属性克制响应"""
    pet_id: int
    element_type: str
    advantages: List[str]  # 克制的属性
    disadvantages: List[str]  # 被克制的属性


class LineupRecommendationResponse(BaseModel):
    """阵容推荐响应"""
    id: int
    name: str
    description: Optional[str] = None
    pets: List[dict] = Field(default_factory=list)
    synergy_effect: Optional[str] = None
    likes: int = 0
    usage_count: int = 0

    class Config:
        from_attributes = True
