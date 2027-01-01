// 백엔드(Spring Boot) REST API 호출 모음

// ----- CSRF -----
// 서버는 로그인을 세션 쿠키로 하기 때문에, 다른 사이트가 몰래 요청을 보내는 것(CSRF)을 막아야 한다.
// 서버가 내려준 XSRF-TOKEN 쿠키 값을 POST/PATCH 요청마다 X-XSRF-TOKEN 헤더로 같이 보낸다.
function readCookie(name) {
  return document.cookie.split('; ').find((c) => c.startsWith(name + '='))?.split('=')[1]
}

async function csrfHeader() {
  if (!readCookie('XSRF-TOKEN')) await fetch('/api/csrf') // 쿠키가 아직 없으면 한 번 받아온다
  return { 'X-XSRF-TOKEN': decodeURIComponent(readCookie('XSRF-TOKEN') ?? '') }
}

async function parse(res, fallback) {
  const body = res.status === 204 ? null : await res.json().catch(() => null)
  if (!res.ok) {
    // 서버의 GlobalExceptionHandler 가 {"message": "..."} 로 내려줌
    const err = new Error(body?.message ?? fallback ?? `요청 실패 (${res.status})`)
    err.status = res.status
    throw err
  }
  return body
}

async function request(url, options = {}) {
  const method = options.method ?? 'GET'
  const headers = { 'Content-Type': 'application/json', ...(method === 'GET' ? {} : await csrfHeader()) }
  return parse(await fetch(url, { ...options, headers }))
}

const post = (url, data) => request(url, { method: 'POST', body: data === undefined ? undefined : JSON.stringify(data) })
const patch = (url, data) => request(url, { method: 'PATCH', body: data === undefined ? undefined : JSON.stringify(data) })
const put = (url, data) => request(url, { method: 'PUT', body: JSON.stringify(data) })
const del = (url) => request(url, { method: 'DELETE' })

// 첨부파일이 있는 요청: data(JSON) + files 를 multipart 로 보낸다
async function postMultipart(url, data, files = [], fileField = 'files') {
  const form = new FormData()
  if (data !== undefined) form.append('data', new Blob([JSON.stringify(data)], { type: 'application/json' }))
  files.forEach((f) => form.append(fileField, f))
  return parse(await fetch(url, { method: 'POST', body: form, headers: await csrfHeader() }))
}

// 첨부파일 받기 → Blob. 손님은 비밀번호를 POST 로, 관리자는 로그인 세션으로 GET
async function fetchBlob(url, password) {
  const res = password === undefined
    ? await fetch(url)
    : await fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', ...(await csrfHeader()) },
      body: JSON.stringify({ password }),
    })
  if (!res.ok) await parse(res, '파일을 받을 수 없습니다')
  return res.blob()
}

export const api = {
  home: () => request('/api/home'),
  // 홈 메인 배너 → [{ id, imageUrl, linkUrl, altText }]
  banners: () => request('/api/banners'),
  categories: () => request('/api/categories'),
  products: (category) =>
    request(category ? `/api/products?category=${encodeURIComponent(category)}` : '/api/products'),
  product: (id) => request(`/api/products/${id}`),
  machines: () => request('/api/machines'),
  // 설치사례 게시판 (기존 사이트에서 옮겨온 글, 20건씩)
  cases: (page = 0) => request(`/api/cases?page=${page}`),
  caseDetail: (id) => request(`/api/cases/${id}`),
  createOrder: (data) => post('/api/orders', data),
  lookupOrder: (orderNo, password) => post('/api/orders/lookup', { orderNo, password }),
  // 1:1 문의 게시판 (전부 비밀글)
  inquiries: (page = 0) => request(`/api/inquiries?page=${page}`),
  createInquiry: (data, files) => postMultipart('/api/inquiries', data, files),
  viewInquiry: (id, password) => post(`/api/inquiries/${id}/view`, { password }),
  addComment: (id, password, content, files) =>
    postMultipart(`/api/inquiries/${id}/comments`, { password, content }, files),
  downloadAttachment: (id, attachmentId, password) =>
    fetchBlob(`/api/inquiries/${id}/attachments/${attachmentId}`, password),
}

// 관리자 API (로그인 세션 필요)
export const adminApi = {
  login: (loginId, password) => post('/api/admin/login', { loginId, password }),
  logout: () => post('/api/admin/logout'),
  me: () => request('/api/admin/me'),
  inquiries: (page = 0, status = '') =>
    request(`/api/admin/inquiries?page=${page}${status ? `&status=${status}` : ''}`),
  inquiry: (id) => request(`/api/admin/inquiries/${id}`),
  reply: (id, content, files) => postMultipart(`/api/admin/inquiries/${id}/comments`, { content }, files),
  update: (id, data) => patch(`/api/admin/inquiries/${id}`, data),
  downloadAttachment: (id, attachmentId) => fetchBlob(`/api/admin/inquiries/${id}/attachments/${attachmentId}`),

  summary: () => request('/api/admin/summary'),

  // 상품 (숨긴 상품 포함, 삭제 대신 숨김)
  products: () => request('/api/admin/products'),
  product: (id) => request(`/api/admin/products/${id}`),
  createProduct: (data, images) => postMultipart('/api/admin/products', data, images, 'images'),
  updateProduct: (id, data) => put(`/api/admin/products/${id}`, data),
  setProductVisible: (id, visible) => patch(`/api/admin/products/${id}/visible`, { visible }),
  addProductImages: (id, images) => postMultipart(`/api/admin/products/${id}/images`, undefined, images, 'images'),
  removeProductImage: (id, imageId) => del(`/api/admin/products/${id}/images/${imageId}`),
  mainProductImage: (id, imageId) => patch(`/api/admin/products/${id}/images/${imageId}/main`),

  // 홈 메인 배너 (숨긴 배너 포함)
  banners: () => request('/api/admin/banners'),
  createBanner: (data, image) => postMultipart('/api/admin/banners', data, [image], 'image'),
  updateBanner: (id, data) => put(`/api/admin/banners/${id}`, data),

  // 임대 머신 (이미지 1장)
  machines: () => request('/api/admin/machines'),
  machine: (id) => request(`/api/admin/machines/${id}`),
  createMachine: (data, image) => postMultipart('/api/admin/machines', data, image ? [image] : [], 'image'),
  updateMachine: (id, data) => put(`/api/admin/machines/${id}`, data),
  setMachineVisible: (id, visible) => patch(`/api/admin/machines/${id}/visible`, { visible }),
  replaceMachineImage: (id, image) => postMultipart(`/api/admin/machines/${id}/image`, undefined, [image], 'image'),
  addMachineDetailImages: (id, images) => postMultipart(`/api/admin/machines/${id}/detail-images`, undefined, images, 'images'),
  removeMachineDetailImage: (id, index) => del(`/api/admin/machines/${id}/detail-images/${index}`),
}

// 14000 -> "14,000원"
export const won = (n) => `${Number(n).toLocaleString('ko-KR')}원`
