import { useEffect, useState } from 'react'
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
        <Banner />

        {/* 기존 사이트 퀵메뉴 (아이콘도 기존 사이트 것): 무상임대 / 대용량추출기 / 재료구매 / 임대및 구매문의 */}
        <div className="quick">
          <Link to="/rental"><img src="/images/quick/rental.png" alt="" />무상임대</Link>
          <Link to="/products?category=extractor"><img src="/images/quick/extractor.png" alt="" />대용량추출기</Link>
          <Link to="/products?category=coffee"><img src="/images/quick/material.png" alt="" />재료구매</Link>
          <Link to="/inquiries/new"><img src="/images/quick/inquiry.png" alt="" />임대·구매문의</Link>
        </div>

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
