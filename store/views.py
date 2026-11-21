from django.http import Http404
from django.shortcuts import render

from .data import CATEGORIES, MACHINES, PRODUCTS


def home(request):
    best = [p for p in PRODUCTS if p["best"]][:4]
    return render(request, "store/home.html", {
        "best_products": best,
        "machines": MACHINES[:2],
        "tab": "home",
    })


def product_list(request):
    category = request.GET.get("category", "all")
    if category == "all":
        products = PRODUCTS
    else:
        products = [p for p in PRODUCTS if p["category"] == category]
    return render(request, "store/product_list.html", {
        "products": products,
        "categories": CATEGORIES,
        "current": category,
        "tab": "category",
    })


def product_detail(request, pk):
    product = next((p for p in PRODUCTS if p["id"] == pk), None)
    if product is None:
        raise Http404("상품이 없습니다")
    return render(request, "store/product_detail.html", {"product": product})


def checkout(request):
    items = [
        {"product": PRODUCTS[0], "option": "홀빈 · 2개", "amount": 28000},
        {"product": PRODUCTS[5], "option": "1개", "amount": 22000},
    ]
    total = sum(i["amount"] for i in items)
    return render(request, "store/checkout.html", {"items": items, "total": total})


def rental(request):
    return render(request, "store/rental.html", {
        "machines": MACHINES,
        "cups": ["~30잔", "30~80잔", "80~150잔", "150잔+"],
        "tab": "rental",
    })
