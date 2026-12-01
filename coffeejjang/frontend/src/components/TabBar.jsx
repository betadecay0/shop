import { NavLink } from 'react-router-dom'

// 하단 탭바. NavLink 는 현재 URL 과 같으면 자동으로 class "on" 을 붙여준다.
// 1차: 결제는 기존 사이트에서 하므로 장바구니/주문조회 대신 문의·전화
const on = ({ isActive }) => (isActive ? 'on' : '')

export default function TabBar() {
  return (
    <nav className="fixed-bottom tabbar">
      <NavLink to="/" end className={on}><i></i>홈</NavLink>
      <NavLink to="/products" className={on}><i></i>쇼핑몰</NavLink>
      <NavLink to="/rental" className={({ isActive }) => `center ${isActive ? 'on' : ''}`}><i></i>임대상담</NavLink>
      <NavLink to="/inquiries" className={on}><i></i>1:1문의</NavLink>
      <a href="tel:07043350118"><i></i>전화</a>
    </nav>
  )
}
