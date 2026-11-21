from django import template

register = template.Library()


@register.filter
def won(value):
    """14000 -> '14,000원'"""
    try:
        return f"{int(value):,}원"
    except (TypeError, ValueError):
        return value
