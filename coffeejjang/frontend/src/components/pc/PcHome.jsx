import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { won } from '../../api.js'

// PC 홈: 기존 사이트(coffeejjang.co.kr/2020home) 메인 화면을 그대로 옮김.
// 풀폭 슬라이드(1920×660) → 퀵메뉴 4개(원래 아이콘) → Best PRODUCTS 4열 → PHOTO GALLERY → 상담 전화 띠

const SLIDES = ['/images/banner/main01.jpg', '/images/banner/main02.jpg']

const QUICK = [
  { to: '/rental', title: '무상임대', sub: '에스프레소머신 무상임대안내', icon: '/images/pc/main_icon01.png' },
  { to: '/products?category=extractor', title: '대용량추출기', sub: '원두커피, 국산차 추출기 문의', icon: '/images/pc/main_icon02.png' },
  { to: '/products?category=coffee', title: '재료구매', sub: '원두커피콩, 티백원두커피, 국산차등...', icon: '/images/pc/main_icon03.png' },
  { to: '/inquiries/new', title: '임대및 구매문의', sub: '장비임대 및 대량구매등 문의하기', icon: '/images/pc/main_icon04.png' },
]

// 설치사례 최근 8건 (기존 사이트 홈 갤러리). 설치사례 게시판을 만들면 API 로 바꾼다.
const GALLERY = [
  '어수정부대찌개 대전가오점..', '갈비씨 대전탄방점 설치사..', '영자제주몽흙돼지 대전봉명..', '워시테리아 대전관저점 설..',
  '대관령한우명가 계룡시 설..', '송담추어탕 천안 설치사례', 'DH종합주방할인마트 천안 ..', '비엠케이컨벤션웨딩홀 대전..',
].map((title, i) => ({ title, image: `/images/pc/gallery/g${i + 1}.jpg` }))

export default function PcHome({ data }) {
  // 기존 사이트처럼 머신(가격 0원 표시) 먼저, 그다음 상품
  const items = [
    ...(data?.machines ?? []).map((m) => ({
      key: `m${m.id}`, to: '/rental/apply', state: { machineId: m.id }, name: m.name, image: m.imageUrl, price: 0,
    })),
    ...(data?.bestProducts ?? []).map((p) => ({
      key: `p${p.id}`, to: `/products/${p.id}`, name: p.name, sub: p.subtitle, image: p.imageUrl, price: p.price,
    })),
  ]

  return (
    <div className="pc-home">
      <Slider />

      <div className="pc-inner pc-quick">
        {QUICK.map((q) => (
          <Link key={q.title} to={q.to}>
            <b>{q.title}</b>
            <span>{q.sub}</span>
            <img src={q.icon} alt="" />
          </Link>
        ))}
      </div>

      <h2 className="pc-sec-title">Best PRODUCTS</h2>
      <div className="pc-inner pc-best">
        {items.map((it) => (
          <Link key={it.key} to={it.to} state={it.state}>
            <span className="img">{it.image && <img src={it.image} alt={it.name} loading="lazy" />}</span>
            <span className="n">{it.name}</span>
            {it.sub && <span className="n">{it.sub}</span>}
            <span className="p">{won(it.price)}</span>
          </Link>
        ))}
      </div>

      <h2 className="pc-sec-title">PHOTO GALLERY<small>+</small></h2>
      <div className="pc-gallery">
        <div className="pc-inner">
          {GALLERY.map((g) => (
            <Link key={g.image} to="/ready/cases">
              <img src={g.image} alt="" loading="lazy" />
              <span>{g.title}</span>
            </Link>
          ))}
        </div>
      </div>

      <div className="pc-contact">
        <p>원두커피부터 국산차까지 매장임대 및 구매에<br />대해 궁금하시면 연락주십시오.</p>
        <small>CUSTOMER CENTER</small>
        <b>070.4335.0118</b>
        <Link to="/inquiries/new">다솜코리아 방문하기</Link>
      </div>
    </div>
  )
}

function Slider() {
  const [cur, setCur] = useState(0)
  useEffect(() => {
    const t = setInterval(() => setCur((c) => (c + 1) % SLIDES.length), 5000)
    return () => clearInterval(t)
  }, [])
  return (
    <div className="pc-slider">
      {SLIDES.map((src, i) => (
        <img key={src} src={src} alt={i === 0 ? '매일매일 신선한 프리미엄 커피 - 진한 에스프레소를 느껴보세요!' : ''} className={i === cur ? 'on' : ''} />
      ))}
    </div>
  )
}
