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

const post = (url, data) => request(url, { method: 'POST', body: JSON.stringify(data) })

// 첨부파일이 있는 요청: data(JSON) + files 를 multipart 로 보낸다
async function postMultipart(url, data, files = []) {
  const form = new FormData()
  form.append('data', new Blob([JSON.stringify(data)], { type: 'application/json' }))
  files.forEach((f) => form.append('files', f))
  const res = await fetch(url, { method: 'POST', body: form })
  const body = await res.json().catch(() => null)
  if (!res.ok) throw new Error(body?.message ?? `요청 실패 (${res.status})`)
  return body
}

// 첨부파일 받기 (비밀번호 필요) → Blob
async function downloadBlob(url, password) {
  const res = await fetch(url, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ password }),
  })
  if (!res.ok) {
    const body = await res.json().catch(() => null)
    throw new Error(body?.message ?? '파일을 받을 수 없습니다')
  }
  return res.blob()
}

export const api = {
  home: () => request('/api/home'),
  categories: () => request('/api/categories'),
  products: (category) =>
    request(category ? `/api/products?category=${encodeURIComponent(category)}` : '/api/products'),
  product: (id) => request(`/api/products/${id}`),
  machines: () => request('/api/machines'),
  createOrder: (data) => post('/api/orders', data),
  lookupOrder: (orderNo, password) => post('/api/orders/lookup', { orderNo, password }),
  // 1:1 문의 게시판 (전부 비밀글)
  inquiries: (page = 0) => request(`/api/inquiries?page=${page}`),
  createInquiry: (data, files) => postMultipart('/api/inquiries', data, files),
  viewInquiry: (id, password) => post(`/api/inquiries/${id}/view`, { password }),
  addComment: (id, password, content, files) =>
    postMultipart(`/api/inquiries/${id}/comments`, { password, content }, files),
  downloadAttachment: (id, attachmentId, password) =>
    downloadBlob(`/api/inquiries/${id}/attachments/${attachmentId}`, password),
}

// 14000 -> "14,000원"
export const won = (n) => `${Number(n).toLocaleString('ko-KR')}원`
