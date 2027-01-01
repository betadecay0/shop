import { Link } from 'react-router-dom'

// 배너를 눌렀을 때: 사이트 안 주소(/rental)는 화면 전환, 바깥 주소는 새 창, 링크가 없으면 이동하지 않음
export default function BannerLink({ banner, children }) {
  const url = banner?.linkUrl
  if (!url) return children
  if (url.startsWith('/')) return <Link to={url}>{children}</Link>
  return <a href={url} target="_blank" rel="noreferrer">{children}</a>
}
