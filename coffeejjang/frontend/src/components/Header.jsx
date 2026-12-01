import { Link, useNavigate } from 'react-router-dom'

// 1차: 결제는 기존 사이트에서 하므로 장바구니 아이콘 대신 문의 바로가기
function CartIcon() {
  return <Link to="/inquiries" className="ico">문의</Link>
}

// 메인 헤더 (base.html 의 기본 header)
export function MainHeader() {
  return (
    <header className="hd">
      <Link to="/" className="logo">
        <img src="/logo.png" alt="(주)다솜코리아 - 원두커피, 머신, 커피재료 전문유통기업" />
      </Link>
      <div className="actions">
        <span className="ico">검색</span>
        <CartIcon />
      </div>
    </header>
  )
}

// 서브 헤더 (_header_sub.html): 뒤로가기 + 제목
export function SubHeader({ title = '', showCart = false }) {
  const navigate = useNavigate()
  return (
    <header className="hd">
      <a className="ico" onClick={() => navigate(-1)} style={{ cursor: 'pointer' }}>‹</a>
      <b>{title}</b>
      <div className="actions">{showCart ? <CartIcon /> : <span style={{ width: 22 }} />}</div>
    </header>
  )
}
