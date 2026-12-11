import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api.js'
import useFetch from '../useFetch.js'
import { MainHeader } from '../components/Header.jsx'
import TabBar from '../components/TabBar.jsx'
import ProductCard from '../components/ProductCard.jsx'
import PcHome from '../components/pc/PcHome.jsx'
import useIsPc from '../useIsPc.js'

export default function Home() {
  const { data, error } = useFetch(api.home)
  const isPc = useIsPc()

  // PC(폭 1024px 이상): 기존 사이트 메인 화면 그대로
  if (isPc) return <PcHome data={data} />

  return (
    <>
      <MainHeader />
      <main>
        <Banner />

        {/* 퀵메뉴: 무상임대 / 대용량추출기 / 재료구매 / 임대·구매문의 (베이지 원 + 갈색 선 아이콘) */}
        <nav className="quick" aria-label="바로가기">
          {QUICK.map(({ to, label, sub, icon }) => (
            <Link key={label} to={to}>
              <span className="qi">{icon}</span>
              <b>{label}</b>
              {sub && <small>{sub}</small>}
            </Link>
          ))}
        </nav>

        {error && <p className="msg">{error}</p>}

        <section className="sec">
          <div className="sec-h"><b>베스트 상품</b><Link to="/products">전체보기 ›</Link></div>
          <div className="grid">
            {data?.bestProducts.map((p) => <ProductCard key={p.id} p={p} />)}
          </div>
        </section>

        <section className="sec">
          <div className="sec-h"><b>무상임대 커피머신</b><Link to="/rental/apply">상담신청 ›</Link></div>
          <div className="grid">
            {data?.machines.map((m) => (
              <Link key={m.id} className="card" to="/rental/apply" state={{ machineId: m.id }}>
                <div className="img">
                  <em className="tagbox">무상임대</em>
                  {m.imageUrl ? <img src={m.imageUrl} alt={m.name} /> : <span>머신 이미지</span>}
                </div>
                <div className="n">{m.name}</div>
                <div className="m">임대 상담</div>
              </Link>
            ))}
          </div>
        </section>

        <Link className="call" to="/inquiries">
          <div>1:1 문의 게시판<br /><small style={{ color: '#999' }}>임대 · 대량구매 · A/S 문의 (비밀글)</small></div>
          <span className="ico">문의</span>
        </Link>
        <a className="call" href="tel:07043350118">
          <div>고객센터 070-4335-0118<br /><small style={{ color: '#999' }}>운영시간</small></div>
          <span className="ico">전화</span>
        </a>
        <footer className="foot">
          (주)다솜코리아 · 대표 이태희 · 사업자번호 305-86-02061<br />
          통신판매신고 2011-대전동구-069 · 대전광역시 동구 가양동 309-149<br />
          이용약관 · 개인정보처리방침
        </footer>
      </main>
      <TabBar />
    </>
  )
}

/* 퀵메뉴 아이콘: 24×24 선 아이콘 (이미지 대신 SVG → 화면을 키워도 선명) */
const Svg = ({ children }) => (
  <svg viewBox="0 0 24 24" width="28" height="28" fill="none" stroke="currentColor" strokeWidth="1.6"
       strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">{children}</svg>
)

const QUICK = [
  { to: '/rental', label: '무상임대', sub: '(커피머신)', icon: (
    <Svg><rect x="5" y="3" width="14" height="18" rx="2" /><path d="M5 8h14" /><path d="M10 11h4" /><path d="M12 11v1.5" />
      <path d="M9.5 15h5v1.5a2.5 2.5 0 0 1-5 0z" /></Svg>) },
  { to: '/products?category=extractor', label: '대용량추출기', icon: (
    <Svg><path d="M8 3h8l1 3H7z" /><rect x="6" y="6" width="12" height="12" rx="2" /><path d="M18 10h1.5a1 1 0 0 1 1 1v2" />
      <path d="M10 18v2M14 18v2M8 21h8" /><path d="M9 10h6" /></Svg>) },
  { to: '/products?category=coffee', label: '재료구매', sub: '(원두·티백)', icon: (
    <Svg><path d="M10 3h4v3l2 3v10a2 2 0 0 1-2 2h-4a2 2 0 0 1-2-2V9l2-3z" /><path d="M8 13h8" /><path d="M10 3h4" /></Svg>) },
  { to: '/inquiries/new', label: '임대·구매문의', icon: (
    <Svg><path d="M3 20l1.3-3.9A8 7.5 0 1 1 7.7 19z" /><path d="M8 11.5v.01M12 11.5v.01M16 11.5v.01" /></Svg>) },
]

/** 메인 배너: 기존 사이트 슬라이드 이미지 2장을 4초마다 넘긴다. 누르면 무상임대 안내로. */
const BANNERS = ['/images/banner/main01.jpg', '/images/banner/main02.jpg']

function Banner() {
  const [index, setIndex] = useState(0)

  useEffect(() => {
    const timer = setInterval(() => setIndex(i => (i + 1) % BANNERS.length), 4000)
    return () => clearInterval(timer)
  }, [])

  return (
    <div className="banner">
      <Link to="/rental" aria-label="무상임대 안내">
        {BANNERS.map((src, i) => (
          <img key={src} src={src} alt={i === 0 ? '진한 에스프레소를 느껴보세요' : ''} className={i === index ? 'on' : ''} />
        ))}
      </Link>
      <div className="dots">
        {BANNERS.map((src, i) => (
          <button key={src} type="button" className={i === index ? 'on' : ''} onClick={() => setIndex(i)} aria-label={`배너 ${i + 1}`} />
        ))}
      </div>
    </div>
  )
}
