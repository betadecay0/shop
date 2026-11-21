# 임시 더미 데이터 (나중에 models.py + DB로 교체)

CATEGORIES = [
    ("all", "전체"),
    ("bean", "원두"),
    ("teabag", "티백커피"),
    ("tea", "국산차 추출용"),
    ("machine", "추출기"),
]

PRODUCTS = [
    {"id": 1, "name": "다소미코티A ESPRESSO A 500g", "price": 14000, "category": "bean", "best": True},
    {"id": 2, "name": "다소미플러스A PLUS A 500g", "price": 12000, "category": "bean", "best": True},
    {"id": 3, "name": "블루마운틴 추출용 Tbag", "price": 13200, "category": "teabag", "best": False},
    {"id": 4, "name": "수국차 추출용 5g×10티백", "price": 13000, "category": "tea", "best": True},
    {"id": 5, "name": "연잎차 추출용 4.5g×8티백", "price": 13000, "category": "tea", "best": False},
    {"id": 6, "name": "블루마운틴 티백원두커피 100Tbag", "price": 22000, "category": "teabag", "best": True},
    {"id": 7, "name": "헤이즐럿향 티백원두커피 100Tbag", "price": 22000, "category": "teabag", "best": False},
    {"id": 8, "name": "국산차 추출기", "price": 220000, "category": "machine", "best": False},
]

MACHINES = [
    {"id": 1, "name": "DSK-DM200", "desc": "간단 설명"},
    {"id": 2, "name": "VENUSTA-MASTER", "desc": "간단 설명"},
    {"id": 3, "name": "VENUSTA HQ", "desc": "간단 설명"},
]
