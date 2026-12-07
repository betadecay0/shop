import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { api, won } from '../api.js'
import { useCart } from '../cart.jsx'
import { SubHeader } from '../components/Header.jsx'

// 1차: 실제 PG 결제 전이라 무통장입금만 받는다
const PAY_METHODS = [
  { value: 'transfer', label: '무통장입금' },
]

const EMPTY = {
  ordererName: '', ordererPhone: '', ordererEmail: '',
  receiverName: '', receiverPhone: '', zipcode: '', address: '', addressDetail: '', memo: '',
  guestPassword: '',
}

export default function Checkout() {
  const navigate = useNavigate()
  const location = useLocation()
  const cart = useCart()

  // 상세에서 "바로구매"로 왔으면 그 상품만, 아니면 장바구니 전체
  const buyNow = location.state?.buyNow
  const items = buyNow ?? cart.items

  const [form, setForm] = useState(EMPTY)
  const [sameAsOrderer, setSameAsOrderer] = useState(true)
  const [payMethod, setPayMethod] = useState('transfer')
  const [agree, setAgree] = useState(false)
  const [error, setError] = useState(null)
  const [submitting, setSubmitting] = useState(false)

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  // 화면 표시용 금액. 실제 결제 금액은 서버가 DB 가격으로 다시 계산한다.
  const total = items.reduce((sum, i) => sum + i.product.price * i.quantity, 0)

  const submit = async (e) => {
    e.preventDefault()
    setError(null)
    setSubmitting(true)
    try {
      const order = await api.createOrder({
        ...form,
        receiverName: sameAsOrderer ? form.ordererName : form.receiverName,
        receiverPhone: sameAsOrderer ? form.ordererPhone : form.receiverPhone,
        ordererEmail: form.ordererEmail || null,
        items: items.map((i) => ({ productId: i.product.id, quantity: i.quantity, option: i.option })),
        payMethod,
      })
      if (!buyNow) cart.clear()
      navigate('/orders/complete', { replace: true, state: { order } })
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

        <section className="blk form">
          <h4>주문자</h4>
          <div className="f"><b>이름 *</b><input className="input" name="ordererName" required value={form.ordererName} onChange={change} /></div>
          <div className="f"><b>연락처 *</b><input className="input" name="ordererPhone" type="tel" required placeholder="010-0000-0000" value={form.ordererPhone} onChange={change} /></div>
          <div className="f"><b>이메일</b><input className="input" name="ordererEmail" type="email" value={form.ordererEmail} onChange={change} /></div>
        </section>

        <section className="blk form">
          <h4>배송지</h4>
          <label className="check"><input type="checkbox" checked={sameAsOrderer} onChange={(e) => setSameAsOrderer(e.target.checked)} /> 주문자와 동일</label>
          {!sameAsOrderer && (
            <>
              <div className="f"><b>받는 분 *</b><input className="input" name="receiverName" required value={form.receiverName} onChange={change} /></div>
              <div className="f"><b>연락처 *</b><input className="input" name="receiverPhone" type="tel" required value={form.receiverPhone} onChange={change} /></div>
            </>
          )}
          {/* TODO: 우편번호 검색(다음 주소 API) 연동 */}
          <div className="f"><b>우편번호 *</b><input className="input" name="zipcode" required value={form.zipcode} onChange={change} /></div>
          <div className="f"><b>주소 *</b><input className="input" name="address" required value={form.address} onChange={change} /></div>
          <div className="f"><b>상세주소</b><input className="input" name="addressDetail" value={form.addressDetail} onChange={change} /></div>
          <div className="f"><b>배송 요청사항</b>
            <select className="input" name="memo" value={form.memo} onChange={change}>
              <option value="">선택 안 함</option>
              <option>문 앞에 놓아주세요</option>
              <option>경비실에 맡겨주세요</option>
              <option>배송 전 연락주세요</option>
            </select>
          </div>
        </section>

        <section className="blk form">
          <h4>주문조회 비밀번호</h4>
          <div className="f">
            <b>비밀번호 * <small style={{ fontWeight: 400, color: '#999' }}>(비회원 주문조회에 사용, 4~20자)</small></b>
            <input className="input" name="guestPassword" type="password" required minLength={4} maxLength={20} value={form.guestPassword} onChange={change} />
          </div>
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
          <p style={{ color: '#888', fontSize: 12 }}>주문 후 안내되는 계좌로 입금해 주시면 확인 후 발송됩니다.</p>
        </section>

        <section className="blk" style={{ border: 'none' }}>
          <h4>결제금액</h4>
          <dl className="sum">
            <dt>상품금액</dt><dd>{won(total)}</dd>
            <dt>배송비</dt><dd>0원</dd>
            <dt className="t">최종 결제금액</dt><dd className="t">{won(total)}</dd>
          </dl>
          <label className="check" style={{ marginTop: 12 }}>
            <input type="checkbox" required checked={agree} onChange={(e) => setAgree(e.target.checked)} /> 주문 내용 확인 및 개인정보 수집·이용 동의
          </label>
          {error && <p className="msg" style={{ margin: '10px 0 0' }}>{error}</p>}
        </section>

        <div className="fixed-bottom paybar">
          <button type="submit" className="btn fill" style={{ width: '100%' }} disabled={submitting}>
            {submitting ? '처리 중…' : `${won(total)} 주문하기`}
          </button>
        </div>
      </form>
    </>
  )
}
