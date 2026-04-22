"""宠物数据种子脚本"""
import sys
sys.path.insert(0, ".")

from sqlalchemy.orm import Session
from app.database import sync_engine, AsyncSessionLocal
from app.models.pet import Pet, ElementType
import asyncio


# 示例宠物数据
SAMPLE_PETS = [
    {
        "pet_no": "001",
        "name": "火花",
        "element_type": "fire",
        "second_element": None,
        "category": "fire",
        "blood_line": "火系血脉",
        "rarity": "common",
        "hp": 65,
        "attack": 60,
        "defense": 45,
        "sp_attack": 70,
        "sp_defense": 50,
        "speed": 55,
        "description": "洛克王国的初始火系宠物，性格活泼可爱。",
        "obtain_method": "完成新手任务获得",
        "skills": [
            {"name": "火花", "type": "fire", "power": 40},
            {"name": "嚎叫", "type": "normal", "power": 0}
        ],
        "recommended_stats": {"attack": 0.6, "sp_attack": 0.4}
    },
    {
        "pet_no": "002",
        "name": "水灵",
        "element_type": "water",
        "second_element": None,
        "category": "water",
        "blood_line": "水系血脉",
        "rarity": "common",
        "hp": 70,
        "attack": 50,
        "defense": 55,
        "sp_attack": 65,
        "sp_defense": 55,
        "speed": 50,
        "description": "洛克王国的初始水系宠物，温和友善。",
        "obtain_method": "完成新手任务获得",
        "skills": [
            {"name": "水溅跃", "type": "water", "power": 40},
            {"name": "变圆", "type": "normal", "power": 0}
        ],
        "recommended_stats": {"hp": 0.4, "sp_attack": 0.6}
    },
    {
        "pet_no": "003",
        "name": "喵喵",
        "element_type": "normal",
        "second_element": None,
        "category": "normal",
        "blood_line": "普通血脉",
        "rarity": "common",
        "hp": 60,
        "attack": 55,
        "defense": 50,
        "sp_attack": 45,
        "sp_defense": 50,
        "speed": 65,
        "description": "可爱的草系宠物，喜欢在草地上玩耍。",
        "obtain_method": "在宠物园捕捉",
        "skills": [
            {"name": "撞击", "type": "normal", "power": 40},
            {"name": "藤鞭", "type": "grass", "power": 45}
        ],
        "recommended_stats": {"speed": 0.7, "attack": 0.3}
    },
    {
        "pet_no": "004",
        "name": "雷之星",
        "element_type": "electric",
        "second_element": None,
        "category": "electric",
        "blood_line": "电系血脉",
        "rarity": "rare",
        "hp": 55,
        "attack": 40,
        "defense": 45,
        "sp_attack": 80,
        "sp_defense": 60,
        "speed": 75,
        "description": "神秘的电系宠物，传说能召唤雷电。",
        "obtain_method": "雷暴天气概率出现",
        "skills": [
            {"name": "电击", "type": "electric", "power": 40},
            {"name": "电磁波", "type": "electric", "power": 0}
        ],
        "recommended_stats": {"sp_attack": 0.7, "speed": 0.3}
    },
    {
        "pet_no": "005",
        "name": "冰晶凤凰",
        "element_type": "ice",
        "second_element": "flying",
        "category": "ice",
        "blood_line": "上古血脉",
        "rarity": "legendary",
        "hp": 90,
        "attack": 70,
        "defense": 80,
        "sp_attack": 95,
        "sp_defense": 85,
        "speed": 80,
        "description": "传说中的冰系神兽，能冻结一切。",
        "obtain_method": "限定活动获取",
        "skills": [
            {"name": "冰晶风暴", "type": "ice", "power": 120},
            {"name": "羽栖", "type": "flying", "power": 0},
            {"name": "急冻光线", "type": "ice", "power": 65}
        ],
        "recommended_stats": {"sp_attack": 0.6, "defense": 0.4}
    }
]


async def seed_pets():
    """插入示例宠物数据"""
    async with AsyncSessionLocal() as session:
        for pet_data in SAMPLE_PETS:
            # 检查是否已存在
            from sqlalchemy import select
            result = await session.execute(
                select(Pet).where(Pet.pet_no == pet_data["pet_no"])
            )
            existing = result.scalar_one_or_none()
            
            if not existing:
                pet = Pet(**pet_data)
                session.add(pet)
                print(f"Added pet: {pet_data['name']}")
        
        await session.commit()
        print("All pets seeded successfully!")


if __name__ == "__main__":
    asyncio.run(seed_pets())
