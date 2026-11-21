from django.contrib import admin
from django.urls import include, path

# urlpatterns = [
#     path('admin/', admin.site.urls),
# ]

# def hello(request) :
#     return HttpResponse("쇼핑몰 준비 완료! ^_^")

urlpatterns = [
    path("admin/", admin.site.urls),
    path("", include("store.urls")),
]