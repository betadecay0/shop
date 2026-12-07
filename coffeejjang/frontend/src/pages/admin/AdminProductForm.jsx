import { useEffect, useRef, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { adminApi, api } from '../../api.js'
import useFetch from '../../useFetch.js'

const EMPTY = {
  categoryCode: '', code: '', name: '', subtitle: '', summary: '', price: 0,
  detailText: '', legacyUrl: '', best: false, sortOrder: 0,
}

// 관리자 상품 등록(/admin/products/new) · 수정(/admin/products/:id)
// 등록: 정보 + 이미지 한 번에 / 수정: 정보 저장과 이미지 추가·삭제·대표 지정은 따로 즉시 반영
export default function AdminProductForm() {
  const { id } = useParams()
  const isNew = !id
  const navigate = useNavigate()
  const { data: categories } = useFetch(api.categories)

  const [form, setForm] = useState(EMPTY)
  const [product, setProduct] = useState(null) // 수정일 때 서버 데이터 (이미지 포함)
  const [newImages, setNewImages] = useState([]) // 등록일 때 고른 이미지
  const [error, setError] = useState(null)
  const [saving, setSaving] = useState(false)
  const fileInput = useRef(null)

  useEffect(() => {
    if (isNew) return
    adminApi.product(id).then((p) => {
      setProduct(p)
      setForm({
        categoryCode: p.categoryCode, code: p.code ?? '', name: p.name, subtitle: p.subtitle ?? '',
        summary: p.summary ?? '', price: p.price, detailText: p.detailText ?? '', legacyUrl: p.legacyUrl ?? '',
        best: p.best, sortOrder: p.sortOrder,
      })
    }).catch((e) => setError(e.message))
  }, [id, isNew])

  const change = (e) => {
    const { name, value, type, checked } = e.target
    setForm({ ...form, [name]: type === 'checkbox' ? checked : type === 'number' ? Number(value) : value })
  }

  const save = async (e) => {
    e.preventDefault()
    setError(null)
    setSaving(true)
    try {
      if (isNew) {
        const created = await adminApi.createProduct(form, newImages)
        navigate(`/admin/products/${created.id}`, { replace: true })
      } else {
        setProduct(await adminApi.updateProduct(id, form))
        alert('저장했습니다')
      }
    } catch (err) {
      setError(err.message)
    } finally {
      setSaving(false)
    }
  }

  // 이미지: 등록 화면에서는 모아뒀다가 한 번에, 수정 화면에서는 바로 업로드
  const pickImages = async (e) => {
    const files = [...e.target.files]
    e.target.value = ''
    if (!files.length) return
    if (isNew) return setNewImages([...newImages, ...files])
    try {
      setProduct(await adminApi.addProductImages(id, files))
    } catch (err) {
      alert(err.message)
    }
  }
  const imageAction = async (fn) => {
    try { setProduct(await fn()) } catch (err) { alert(err.message) }
  }

  // 대분류 > 소분류 를 한 목록으로 (상품은 어느 단계에나 붙일 수 있음)
  const categoryOptions = (categories ?? []).flatMap((c) => [
    { code: c.code, label: c.name },
    ...c.children.map((k) => ({ code: k.code, label: `${c.name} > ${k.name}` })),
  ])

  return (
    <main>
      <form className="blk form" onSubmit={save} style={{ border: 'none' }}>
        <h4 style={{ fontSize: 16 }}>
          {isNew ? '상품 등록' : '상품 수정'}
          {product && !product.visible && <span className="state wait">숨김</span>}
        </h4>

        <div className="f"><b>이미지 <small style={{ fontWeight: 400, color: '#999' }}>(첫 번째가 대표 · jpg/png/gif/webp · 10MB)</small></b>
          <div className="img-grid">
            {isNew
              ? newImages.map((f, i) => (
                <div key={i} className="img-cell">
                  <img src={URL.createObjectURL(f)} alt="" />
                  {i === 0 && <em className="tagbox">대표</em>}
                  <button type="button" onClick={() => setNewImages(newImages.filter((_, k) => k !== i))}>✕</button>
                </div>
              ))
              : product?.images.map((img, i) => (
                <div key={img.id} className="img-cell">
                  <img src={img.url} alt="" />
                  {i === 0
                    ? <em className="tagbox">대표</em>
                    : <button type="button" className="main" onClick={() => imageAction(() => adminApi.mainProductImage(id, img.id))}>대표로</button>}
                  <button type="button" onClick={() => confirm('이미지를 삭제할까요?') && imageAction(() => adminApi.removeProductImage(id, img.id))}>✕</button>
                </div>
              ))}
            <button type="button" className="img-cell add" onClick={() => fileInput.current.click()}>+ 추가</button>
          </div>
          <input ref={fileInput} type="file" multiple accept=".jpg,.jpeg,.png,.gif,.webp" hidden onChange={pickImages} />
        </div>

        <div className="f"><b>카테고리 *</b>
          <select className="input" name="categoryCode" required value={form.categoryCode} onChange={change}>
            <option value="">선택</option>
            {categoryOptions.map((c) => <option key={c.code} value={c.code}>{c.label}</option>)}
          </select>
        </div>
        <div className="f"><b>상품명 *</b><input className="input" name="name" required maxLength={100} value={form.name} onChange={change} /></div>
        <div className="f"><b>부제</b><input className="input" name="subtitle" maxLength={100} placeholder="예: 100 Tbag" value={form.subtitle} onChange={change} /></div>
        <div className="f"><b>판매가 (원) *</b><input className="input" name="price" type="number" min="0" required value={form.price} onChange={change} /></div>
        <div className="f"><b>상품코드</b><input className="input" name="code" maxLength={50} placeholder="기존 사이트 코드 (선택)" value={form.code} onChange={change} /></div>
        <div className="f"><b>한 줄 설명</b><input className="input" name="summary" maxLength={255} value={form.summary} onChange={change} /></div>
        <div className="f"><b>상세 설명 <small style={{ fontWeight: 400, color: '#999' }}>(줄바꿈 그대로 표시)</small></b>
          <textarea className="input" name="detailText" rows="6" maxLength={5000} value={form.detailText} onChange={change} />
        </div>
        <div className="f"><b>구매 링크 <small style={{ fontWeight: 400, color: '#999' }}>(기존 쇼핑몰 상품 주소)</small></b>
          <input className="input" name="legacyUrl" type="url" placeholder="http://coffeejjang.co.kr/..." value={form.legacyUrl} onChange={change} />
        </div>
        <div className="f" style={{ display: 'flex', gap: 16, alignItems: 'center' }}>
          <label className="check" style={{ margin: 0 }}><input type="checkbox" name="best" checked={form.best} onChange={change} /> 베스트 상품</label>
          <label style={{ display: 'flex', gap: 6, alignItems: 'center' }}>정렬 순서
            <input className="input" name="sortOrder" type="number" style={{ width: 80, padding: 6 }} value={form.sortOrder} onChange={change} />
          </label>
        </div>

        {error && <p className="msg" style={{ margin: '0 0 10px' }}>{error}</p>}
        <button type="submit" className="btn fill" style={{ width: '100%' }} disabled={saving}>
          {saving ? '저장 중…' : isNew ? '등록' : '저장'}
        </button>
        {!isNew && product && (
          <button type="button" className="btn" style={{ width: '100%', marginTop: 8 }}
                  onClick={async () => {
                    if (!confirm(product.visible ? '숨길까요? 손님 화면에서 안 보이게 됩니다.' : '다시 판매할까요?')) return
                    imageAction(() => adminApi.setProductVisible(id, !product.visible))
                  }}>
            {product.visible ? '숨기기 (삭제 대신)' : '다시 판매하기'}
          </button>
        )}
        <button type="button" className="btn" style={{ width: '100%', marginTop: 8 }} onClick={() => navigate('/admin/products')}>목록</button>
      </form>
    </main>
  )
}
