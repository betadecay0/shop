import { Link, useSearchParams } from 'react-router-dom'
import { api } from '../api.js'
import useFetch from '../useFetch.js'
import { SubHeader } from '../components/Header.jsx'
import TabBar from '../components/TabBar.jsx'

// 설치사례 게시판 (기존 사이트에서 옮겨온 매장 설치 사진 글). 모바일 2열, PC 4열(pc.css)
export default function CaseList() {
  const [params] = useSearchParams()
  const page = Number(params.get('page') ?? 0)
  const { data, error } = useFetch(() => api.cases(page), [page])

  return (
    <>
      <SubHeader title="설치사례" />
      <main>
        {error && <p className="msg">{error}</p>}
        <div className="case-grid">
          {data?.content.map((c) => (
            <Link key={c.id} to={`/cases/${c.id}`}>
              <span className="img">{c.thumbnail && <img src={c.thumbnail} alt="" loading="lazy" />}</span>
              <span className="t">{c.title}</span>
              <span className="d">{c.postedAt.slice(0, 10)}</span>
            </Link>
          ))}
        </div>

        {data && data.totalPages > 1 && (
          <div className="pager">
            {Array.from({ length: data.totalPages }, (_, i) => (
              <Link key={i} to={`?page=${i}`} className={i === page ? 'on' : ''}>{i + 1}</Link>
            ))}
          </div>
        )}
      </main>
      <TabBar />
    </>
  )
}
