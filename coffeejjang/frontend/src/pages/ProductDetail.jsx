import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api, won } from '../api.js'
import useFetch from '../useFetch.js'
import { useCart } from '../cart.jsx'
import { SubHeader } from '../components/Header.jsx'

export default function ProductDetail() {
  const { id } = useParams()
  const navigate = useNavigate()
  const cart = useCart()
  const { data: product, error } = useFetch(() => api.product(id), [id])
  const [qty, setQty] = useState(1)

  if (error) return <><SubHeader /><p className="msg">{error}</p></>
  if (!product) return <SubHeader />

  const quantity = Math.max(1, Number(qty) || 1)

  const addToCart = () => {
    cart.add(product, quantity, null)
    if (confirm('장바구니에 담았습니다. 장바구니로 이동할까요?')) navigate('/checkout')
  }

  // 바로구매: 장바구니를 거치지 않고 이 상품만 결제 화면으로 넘긴다
  const buyNow = () => {
    navigate('/checkout', { state: { buyNow: [{ product, quantity, option: null }] } })
  }

  return (
    <>
      <SubHeader showCart />
      <main>
        <div className="img dimg">
          {product.images.length > 0
            ? <img src={product.images[0]} alt={product.name} />
            : <span>상품 이미지</span>}
        </div>

        <div className="info">
          <div className="c">{product.categoryName}</div>
          <h2>{product.name}</h2>
          {product.subtitle && <div className="c" style={{ fontSize: 13 }}>{product.subtitle}</div>}
          <div className="pr">{won(product.price)}</div>
          {product.summary && <p style={{ marginTop: 6, color: '#555' }}>{product.summary}</p>}
          <dl className="kv"><dt>상품코드</dt><dd>{product.code}</dd><dt>배송</dt><dd>배송비 · 출고 기준 안내</dd></dl>
        </div>

        <div className="opt">
          <div className="qty">
            <span>수량</span>
            <input type="number" min="1" value={qty} onChange={(e) => setQty(e.target.value)} />
          </div>
        </div>

        <div className="dtabs">
          <div className="on">상세정보</div>
          <Link to={`/inquiries/new?productId=${product.id}`}>상품문의</Link>
          <div>배송·교환</div>
        </div>
        <div style={{ padding: 14 }}>
          {product.detailHtml
            // 관리자가 등록한 상세설명 HTML (관리자만 입력 가능)
            ? <div dangerouslySetInnerHTML={{ __html: product.detailHtml }} />
            : <div className="img" style={{ height: 200 }}><span>상세 이미지 영역</span></div>}
        </div>
      </main>

      <div className="fixed-bottom buybar">
        <button type="button" className="btn sq">♡</button>
        <button type="button" className="btn" onClick={addToCart}>장바구니</button>
        <button type="button" className="btn fill" onClick={buyNow}>바로구매</button>
      </div>
    </>
  )
}
