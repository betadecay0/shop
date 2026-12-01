import { Link, useSearchParams } from 'react-router-dom'
import { api } from '../api.js'
import useFetch from '../useFetch.js'
import { SubHeader } from '../components/Header.jsx'
import TabBar from '../components/TabBar.jsx'

// 1:1 문의 게시판 목록. 전부 비밀글이라 제목·가린 작성자·상태만 보인다.
export default function InquiryList() {
  const [params] = useSearchParams()
  const page = Number(params.get('page') ?? 0)
  const { data, error } = useFetch(() => api.inquiries(page), [page])

  return (
    <>
      <SubHeader title="1:1 문의" />
      <main>
        <div className="board-top">
          <span>임대 · 대량구매 · A/S · 상품 문의</span>
          <Link to="/inquiries/new" className="btn fill">문의하기</Link>
        </div>
        {error && <p className="msg">{error}</p>}

        <ul className="board">
          {data?.content.length === 0 && <li className="empty">등록된 문의가 없습니다.</li>}
          {data?.content.map((q) => (
            <li key={q.id}>
              <Link to={`/inquiries/${q.id}`}>
                <div className="t">
                  <em>{q.typeLabel}</em> 🔒 {q.title}
                  {q.hasAttachment && ' 📎'}
                  {q.commentCount > 0 && <small> [{q.commentCount}]</small>}
                </div>
                <div className="meta">
                  <span>{q.writer} · {q.createdAt.slice(0, 10)}</span>
                  <span className={`state ${q.status === '답변완료' ? 'done' : ''}`}>{q.status}</span>
                </div>
              </Link>
            </li>
          ))}
        </ul>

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
