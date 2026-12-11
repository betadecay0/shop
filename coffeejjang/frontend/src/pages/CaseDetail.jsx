import { Link, useParams } from 'react-router-dom'
import { api } from '../api.js'
import useFetch from '../useFetch.js'
import { SubHeader } from '../components/Header.jsx'

// 설치사례 글 보기: 제목·작성일·사진 (기존 글은 본문 없이 사진만)
export default function CaseDetail() {
  const { id } = useParams()
  const { data: c, error } = useFetch(() => api.caseDetail(id), [id])

  return (
    <>
      <SubHeader title="설치사례" back="/cases" />
      <main className="case-view">
        {error && <p className="msg">{error}</p>}
        {c && (
          <>
            <div className="head">
              <h2>{c.title}</h2>
              <span>작성일 : {c.postedAt.slice(0, 16).replace('T', ' ')} · 관리자</span>
            </div>
            <div className="body">
              {c.images.map((src) => <img key={src} src={src} alt={c.title} />)}
              {c.content && <p>{c.content}</p>}
            </div>
            <div className="foot"><Link to="/cases" className="btn">목록</Link></div>
          </>
        )}
      </main>
    </>
  )
}
