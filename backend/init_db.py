"""初始化数据库脚本"""
import sys
sys.path.insert(0, ".")

from app.database import sync_engine, Base
from app.models import *  # 导入所有模型


def init_database():
    """创建所有表并插入初始数据"""
    print("Creating database tables...")
    Base.metadata.create_all(bind=sync_engine)
    print("Database tables created successfully!")


if __name__ == "__main__":
    init_database()
