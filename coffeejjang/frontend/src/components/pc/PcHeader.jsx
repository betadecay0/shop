import { Link } from 'react-router-dom'
import { PC_MENU } from './pcMenu.js'

// PC 헤더: 기존 사이트 그대로 (갈색 띠, 로고, 작은 상단 링크, 가로 메뉴 + 마우스 올리면 하위 메뉴, CART/ORDER)
export default function PcHeader() {
  return (
    <header className="pc-only pc-header">
      <div className="pc-topbar" />
      <div className="pc-inner pc-head">
        <Link to="/" className="pc-logo"><img src="/images/pc/toplogo.jpg" alt="(주)다솜코리아 - 원두커피, 머신, 커피재료 전문유통기업" /></Link>
        <ul className="pc-util">
          <li><Link to="/">홈으로</Link></li>
          <li><Link to="/inquiries/new">문의메일</Link></li>
          <li><Link to="/ready/login">로그인</Link></li>
          <li><Link to="/ready/join">회원가입</Link></li>
          <li><Link to="/inquiries">장바구니</Link></li>
          <li><Link to="/inquiries">주문확인</Link></li>
        </ul>
        <nav className="pc-menu" aria-label="주 메뉴">
          <ul>
            {PC_MENU.map((m) => (
              <li key={m.label}>
                <Link to={m.to}>{m.label}</Link>
                <SubMenu items={m.children} />
              </li>
            ))}
          </ul>
        </nav>
        <div className="pc-cart">
          <Link to="/inquiries" className="cart">CART</Link>
          <Link to="/inquiries" className="order">ORDER</Link>
        </div>
      </div>
    </header>
  )
}

function SubMenu({ items }) {
  if (!items?.length) return null
  return (
    <ul>
      {items.map((c) => (
        <li key={c.label}>
          <Link to={c.to}>{c.label}</Link>
          <SubMenu items={c.children} />
        </li>
      ))}
    </ul>
  )
}
