import { useState } from 'react'
import { Link } from 'react-router-dom'
import { SubHeader } from '../components/Header.jsx'

// 무상임대 안내 (기존 사이트의 안내 이미지 그대로)
// 이미지: frontend/public/images/rental-guide.jpg (가로 960px 정도, 1MB 이하 권장)
// 아래 [상담 신청하기]는 기존 신청 폼(Rental.jsx, /rental/apply)으로 연결
export default function RentalGuide() {
  const [missing, setMissing] = useState(false)

  return (
    <>
      <SubHeader title="원두커피머신 임대안내" />
      <main>
        {missing ? (
          <div className="img" style={{ height: 300, margin: 14 }}>
            <span>안내 이미지 준비 중<br />(public/images/rental-guide.jpg)</span>
          </div>
        ) : (
          <img src="/images/rental-guide.jpg" alt="원두커피머신 무상임대 안내: 머신별 사양과 임대 시 원두커피 가격"
               className="guide-img" onError={() => setMissing(true)} />
        )}
      </main>

      <div className="fixed-bottom two">
        <a href="tel:07043350118" className="btn">전화상담</a>
        <Link to="/rental/apply" className="btn fill">상담 신청하기</Link>
      </div>
    </>
  )
}
