import { Link, useParams } from 'react-router-dom'
import { SubHeader } from '../components/Header.jsx'
import { READY_TITLES } from '../components/pc/pcMenu.js'

// 기존 사이트 메뉴 중 아직 만들지 않은 화면 (회사소개, 커피이야기, 설치사례 등)
export default function Ready() {
  const { key } = useParams()
  const title = READY_TITLES[key] ?? '준비 중'
  return (
    <>
      <SubHeader title={title} />
      <main style={{ padding: '80px 20px', textAlign: 'center', color: '#666', lineHeight: 1.8 }}>
        <p style={{ fontSize: 18, fontWeight: 700, color: '#333' }}>{title}</p>
        <p>페이지를 준비하고 있습니다.</p>
        <p>문의: 070-4335-0118</p>
        <Link to="/" style={{ display: 'inline-block', marginTop: 20, border: '1px solid #6f2401', color: '#6f2401', padding: '8px 24px' }}>홈으로</Link>
      </main>
    </>
  )
}
