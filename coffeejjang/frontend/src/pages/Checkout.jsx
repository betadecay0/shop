import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { api, won } from '../api.js'
import { useCart } from '../cart.jsx'
import { SubHeader } from '../components/Header.jsx'

const PAY_METHODS = [
  { value: 'naverpay', label: '네이버페이' },
  { value: 'card', label: '신용·체크카드' },
  { value: 'transfer', label: '계좌이체 / 무통장입금' },
]

export default function Checkout() {
  const navigate = useNavigate()
  const location = useLocation()
  const cart = useCart()

  // 상세에서 "바로구매"로 왔으면 그 상품만, 아니면 장바구니 전체
  const buyNow = location.state?.buyNow
  const items = buyNow ?? cart.items

  const [memo, setMemo] = useState('')
  const [payMethod, setPayMethod] = useState('naverpay')
  const [agree, setAgree] = useState(false)
  const [error, setError] = useState(null)
  const [submitting, setSubmitting] = useState(false)

  // 화면 표시용 금액. 실제 결제 금액은 서버가 DB 가격으로 다시 계산한다.
  const total = items.reduce((sum, i) => sum + i.product.price * i.quantity, 0)

  const submit = async (e) => {
    e.preventDefault()
    setError(null)
    setSubmitting(true)
    try {
      const order = await api.createOrder({
        items: items.map((i) => ({ productId: i.product.id, quantity: i.quantity, option: i.option })),
        memo,
        payMethod,
      })
      if (!buyNow) cart.clear()
      navigate(`/orders/${order.id}`, { replace: true })
    } catch (err) {
      setError(err.message)
    } finally {
      setSubmitting(false)
    }
  }

  if (items.length === 0) {
    return (
      <>
        <SubHeader title="장바구니" />
        <div style={{ padding: 40, textAlign: 'center', color: '#999' }}>
          장바구니가 비어 있습니다.<br /><br />
          <Link to="/products" className="btn" style={{ display: 'inline-block', padding: '10px 20px' }}>상품 보러가기</Link>
        </div>
      </>
    )
  }

  return (
    <>
      <SubHeader title="주문/결제" />
      <form onSubmit={submit}>
        <section className="blk">
          <h4>배송지<a href="#">변경</a></h4>
          이름 · 연락처<br />주소
          <select className="input" style={{ marginTop: 8 }} value={memo} onChange={(e) => setMemo(e.target.value)}>
            <option value="">배송 요청사항 선택</option>
            <option>문 앞에 놓아주세요</option>
            <option>경비실에 맡겨주세요</option>
          </select>
        </section>

        <section className="blk">
          <h4>주문상품 {items.length}건</h4>
          {items.map((i, idx) => (
            <div className="oi" key={idx}>
              <div className="img"></div>
              <div className="t">
                {i.product.name}
                <small>{[i.option, `${i.quantity}개`].filter(Boolean).join(' · ')}</small>
              </div>
              <b>{won(i.product.price * i.quantity)}</b>
              {!buyNow && (
                <button type="button" className="ico" onClick={() => cart.remove(idx)} title="삭제">✕</button>
              )}
            </div>
          ))}
        </section>

        <section className="blk">
          <h4>결제수단</h4>
          <div className="pay">
            {PAY_METHODS.map((m) => (
              <label key={m.value}>
                <input type="radio" name="method" checked={payMethod === m.value}
                       onChange={() => setPayMethod(m.value)} /> {m.label}
              </label>
            ))}
          </div>
        </section>

        <section className="blk" style={{ border: 'none' }}>
          <h4>결제금액</h4>
          <dl className="sum">
            <dt>상품금액</dt><dd>{won(total)}</dd>
            <dt>배송비</dt><dd>0원</dd>
            <dt className="t">최종 결제금액</dt><dd className="t">{won(total)}</dd>
          </dl>
          <label style={{ display: 'block', marginTop: 12, color: '#666' }}>
            <input type="checkbox" required checked={agree} onChange={(e) => setAgree(e.target.checked)} /> 주문 내용 확인 및 결제 동의
          </label>
          {error && <p className="msg">{error}</p>}
        </section>

        <div className="fixed-bottom paybar">
          <button type="submit" className="btn fill" style={{ width: '100%' }} disabled={submitting}>
            {submitting ? '처리 중…' : `${won(total)} 결제하기`}
          </button>
        </div>
      </form>
    </>
  )
}
