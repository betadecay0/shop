import { useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import { api } from '../api.js'
import useFetch from '../useFetch.js'
import { SubHeader } from '../components/Header.jsx'
import FilePicker from '../components/FilePicker.jsx'

const TYPES = [
  { value: 'AS', label: 'A/S 문의' },
  { value: 'BULK', label: '대량구매 문의' },
  { value: 'RENTAL', label: '임대 문의' },
]
const EMPTY = { title: '', name: '', phone: '', email: '', company: '', content: '', password: '' }

// 문의 작성. 기존 사이트 항목(이름/메일/연락처/내용/동의) + 제목 + 글 비밀번호 + 첨부파일
// 상품 상세에서 ?productId= 로 들어오면 상품문의
export default function InquiryWrite() {
  const navigate = useNavigate()
  const [params] = useSearchParams()
  const productId = params.get('productId')
  const { data: product } = useFetch(() => (productId ? api.product(productId) : Promise.resolve(null)), [productId])

  const [type, setType] = useState(productId ? 'PRODUCT' : 'AS')
  const [form, setForm] = useState(EMPTY)
  const [files, setFiles] = useState([])
  const [privacyAgreed, setPrivacyAgreed] = useState(false)
  const [error, setError] = useState(null)
  const [submitting, setSubmitting] = useState(false)

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    setError(null)
    setSubmitting(true)
    try {
      const res = await api.createInquiry(
        { ...form, type, productId: productId ? Number(productId) : null, privacyAgreed },
        files,
      )
      // 방금 쓴 글은 비밀번호를 다시 묻지 않고 바로 보여준다
      navigate(`/inquiries/${res.id}`, { replace: true, state: { password: form.password } })
    } catch (err) {
      setError(err.message)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <>
      <SubHeader title="문의하기" />
      <form className="blk form" onSubmit={submit} style={{ border: 'none' }}>
        {productId ? (
          <div className="f"><b>상품문의</b><div className="input" style={{ background: '#f6f6f6' }}>{product?.name ?? '…'}</div></div>
        ) : (
          <div className="f"><b>문의 종류 *</b>
            <div className="seg">
              {TYPES.map((t) => (
                <label key={t.value}>
                  <input type="radio" name="type" checked={type === t.value} onChange={() => setType(t.value)} />
                  <span>{t.label}</span>
                </label>
              ))}
            </div>
          </div>
        )}
        <div className="f"><b>제목 *</b><input className="input" name="title" required maxLength={100} value={form.title} onChange={change} /></div>
        <div className="f"><b>이름 *</b><input className="input" name="name" required value={form.name} onChange={change} /></div>
        <div className="f"><b>연락처 *</b><input className="input" name="phone" type="tel" required placeholder="010-0000-0000" value={form.phone} onChange={change} /></div>
        <div className="f"><b>메일</b><input className="input" name="email" type="email" placeholder="mail@mail.co.kr" value={form.email} onChange={change} /></div>
        {(type === 'BULK' || type === 'RENTAL') && (
          <div className="f"><b>상호 / 기관명</b><input className="input" name="company" value={form.company} onChange={change} /></div>
        )}
        <div className="f"><b>내용 *</b><textarea className="input" name="content" rows="6" required maxLength={5000} value={form.content} onChange={change} /></div>
        <div className="f"><b>첨부파일</b><FilePicker files={files} onChange={setFiles} /></div>
        <div className="f">
          <b>글 비밀번호 * <small style={{ fontWeight: 400, color: '#999' }}>(답변 확인용, 4~20자)</small></b>
          <input className="input" name="password" type="password" required minLength={4} maxLength={20} value={form.password} onChange={change} />
        </div>
        <label className="check">
          <input type="checkbox" required checked={privacyAgreed} onChange={(e) => setPrivacyAgreed(e.target.checked)} />
          {' '}개인정보 수집·이용에 동의합니다 (문의 답변 목적)
        </label>
        {error && <p className="msg" style={{ margin: '0 0 10px' }}>{error}</p>}
        <button type="submit" className="btn fill" style={{ width: '100%' }} disabled={submitting}>
          {submitting ? '등록 중…' : '문의 등록'}
        </button>
        <p style={{ color: '#999', fontSize: 11, marginTop: 8 }}>🔒 모든 문의는 비밀글로, 작성자와 관리자만 볼 수 있습니다.</p>
      </form>
    </>
  )
}
