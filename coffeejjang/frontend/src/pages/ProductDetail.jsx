import { useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { api, won } from '../api.js'
import useFetch from '../useFetch.js'
import { useCart } from '../cart.jsx'
import { SubHeader } from '../components/Header.jsx'

const GRINDS = ['홀빈', '에스프레소용', '드립용']

export default function ProductDetail() {
  const { id } = useParams()
  const navigate = useNavigate()
  const cart = useCart()
  const { data: product, error } = useFetch(() => api.product(id), [id])

  // 화면에서 바뀌는 값은 useState 로 관리
  const [grind, setGrind] = useState(GRINDS[0])
  const [qty, setQty] = useState(1)

  if (error) return <><SubHeader /><p className="msg">{error}</p></>
  if (!product) return <SubHeader />

  const isBean = product.category === 'bean'
  const option = isBean ? grind : null
  const quantity = Math.max(1, Number(qty) || 1)

  const addToCart = () => {
    cart.add(product, quantity, option)
    if (confirm('장바구니에 담았습니다. 장바구니로 이동할까요?')) navigate('/checkout')
  }

  // 바로구매: 장바구니를 거치지 않고 이 상품만 결제 화면으로 넘긴다
  const buyNow = () => {
    navigate('/checkout', { state: { buyNow: [{ product, quantity, option }] } })
  }

  return (
    <>
      <SubHeader showCart />
      <main>
        <div className="img dimg"><span>상품 이미지 (스와이프)</span></div>

        <div className="info">
          <div className="c">{product.categoryLabel}</div>
          <h2>{product.name}</h2>
          <div className="pr">{won(product.price)}</div>
          <dl className="kv"><dt>배송</dt><dd>배송비 · 출고 기준 안내</dd></dl>
        </div>

        {isBean && (
          <div className="opt">
            <b>분쇄 선택</b>
            <div className="seg">
              {GRINDS.map((g) => (
                <label key={g}>
                  <input type="radio" name="grind" checked={grind === g} onChange={() => setGrind(g)} />
                  <span>{g}</span>
                </label>
              ))}
            </div>
          </div>
        )}

        <div className="opt">
          <div className="qty">
            <span>수량</span>
            <input type="number" min="1" value={qty} onChange={(e) => setQty(e.target.value)} />
          </div>
        </div>

        <div className="dtabs"><div className="on">상세정보</div><div>리뷰</div><div>배송·교환</div></div>
        <div style={{ padding: 14 }}><div className="img" style={{ height: 200 }}><span>상세 이미지 영역</span></div></div>
      </main>

      <div className="fixed-bottom buybar">
        <button type="button" className="btn sq">♡</button>
        <button type="button" className="btn" onClick={addToCart}>장바구니</button>
        <button type="button" className="btn fill" onClick={buyNow}>바로구매</button>
      </div>
    </>
  )
}
