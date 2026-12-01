// 백엔드(Spring Boot) REST API 호출 모음

async function request(url, options = {}) {
  const res = await fetch(url, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  })
  const body = await res.json().catch(() => null)
  if (!res.ok) {
    // 서버의 GlobalExceptionHandler 가 {"message": "..."} 로 내려줌
    throw new Error(body?.message ?? `요청 실패 (${res.status})`)
  }
  return body
}

export const api = {
  home: () => request('/api/home'),
  categories: () => request('/api/categories'),
  products: (category = 'all') => request(`/api/products?category=${encodeURIComponent(category)}`),
  product: (id) => request(`/api/products/${id}`),
  machines: () => request('/api/machines'),
  createOrder: (data) => request('/api/orders', { method: 'POST', body: JSON.stringify(data) }),
  order: (id) => request(`/api/orders/${id}`),
  createRental: (data) => request('/api/rentals', { method: 'POST', body: JSON.stringify(data) }),
}

// 14000 -> "14,000원"  (Django의 |won 필터)
export const won = (n) => `${Number(n).toLocaleString('ko-KR')}원`
