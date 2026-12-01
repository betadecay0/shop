import { Link } from 'react-router-dom'
import { api } from '../api.js'
import useFetch from '../useFetch.js'
import { MainHeader } from '../components/Header.jsx'
import TabBar from '../components/TabBar.jsx'
import ProductCard from '../components/ProductCard.jsx'

export default function Home() {
  const { data, error } = useFetch(api.home)

  return (
    <>
      <MainHeader />
      <main>
        <div className="img banner"><span>메인 배너 (슬라이드)<br />카피 + [임대 상담 신청] 버튼</span></div>

        <div className="quick">
          <Link to="/rental"><i></i>무상임대</Link>
          <Link to="/products?category=machine"><i></i>머신 구매</Link>
          <Link to="/products"><i></i>원두·재료</Link>
          <a href="tel:0000000000"><i></i>전화상담</a>
        </div>

        {error && <p className="msg">{error}</p>}

        <section className="sec">
          <div className="sec-h"><b>베스트 원두 · 재료</b><Link to="/products">전체보기 ›</Link></div>
          <div className="grid">
            {data?.bestProducts.map((p) => <ProductCard key={p.id} p={p} />)}
          </div>
        </section>

        <section className="sec">
          <div className="sec-h"><b>임대 가능 커피머신</b><Link to="/rental">더보기 ›</Link></div>
          <div className="grid">
            {data?.machines.map((m) => (
              <Link key={m.id} className="card" to="/rental" state={{ machineId: m.id }}>
                <div className="img"><em className="tagbox">무상임대</em><span>머신 이미지</span></div>
                <div className="n">{m.name}</div>
                <div className="m">임대 · 구매 상담</div>
              </Link>
            ))}
          </div>
        </section>

        <a className="call" href="tel:0000000000">
          <div>고객센터 전화상담<br /><small style={{ color: '#999' }}>운영시간</small></div>
          <span className="ico">전화</span>
        </a>
        <footer className="foot">회사 정보 · 사업자번호 · 통신판매업 신고번호<br />이용약관 · 개인정보처리방침</footer>
      </main>
      <TabBar />
    </>
  )
}
