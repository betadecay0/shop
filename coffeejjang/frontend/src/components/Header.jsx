import { Link, useLocation, useNavigate } from 'react-router-dom'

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
        <CartIcon />
      </div>
    </header>
  )
}

/**
 * 뒤로 갈 곳이 없을 때(주소로 바로 열기, 새로고침, 외부 링크로 들어옴) 보낼 상위 화면.
 * 예: 상품 상세 → 상품 목록, 임대 상담 → 무상임대 안내, 문의 글 → 문의 목록
 */
function parentPath(pathname) {
  if (/^\/products\/[^/]+/.test(pathname)) return '/products'
  if (pathname.startsWith('/rental/')) return '/rental'
  if (/^\/inquiries\/[^/]+/.test(pathname)) return '/inquiries'
  return '/'
}

function HomeIcon() {
  return (
    <Link to="/" className="ico home" aria-label="홈으로">
      <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2"
           strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
        <path d="M3 11l9-8 9 8" /><path d="M5 10v10h5v-6h4v6h5V10" />
      </svg>
    </Link>
  )
}

// 서브 헤더 (_header_sub.html): 뒤로가기 + 제목 + 홈
export function SubHeader({ title = '', showCart = false, back }) {
  const navigate = useNavigate()
  const location = useLocation()

  // 이 탭에서 사이트 안을 이동해 왔으면 브라우저 뒤로가기, 사이트 첫 화면이면 상위 화면으로.
  // history.state.idx: React Router 가 기록하는 '사이트 안 이동 횟수' (0 = 이 사이트의 첫 화면).
  // 상위 화면으로는 replace 로 가서 idx 가 0 으로 유지 → 계속 누르면 상위로 올라가다 홈에서 멈춘다.
  const goBack = () => {
    if ((window.history.state?.idx ?? 0) > 0) navigate(-1)
    else navigate(back ?? parentPath(location.pathname), { replace: true })
  }

  return (
    <header className="hd">
      <button type="button" className="ico back" onClick={goBack} aria-label="뒤로가기">‹</button>
      <b>{title}</b>
      <div className="actions">
        {showCart && <CartIcon />}
        <HomeIcon />
      </div>
    </header>
  )
}
