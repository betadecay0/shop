import { Link, useSearchParams } from 'react-router-dom'
import { adminApi } from '../../api.js'
import useFetch from '../../useFetch.js'

const FILTERS = [
  { value: '', label: '전체' },
  { value: 'RECEIVED', label: '답변대기' },
  { value: 'IN_PROGRESS', label: '처리중' },
  { value: 'DONE', label: '답변완료' },
]

// 관리자: 문의 목록 (이름·연락처 그대로 보임)
export default function AdminInquiries() {
  const [params] = useSearchParams()
  const page = Number(params.get('page') ?? 0)
  const status = params.get('status') ?? ''
  const { data, error } = useFetch(() => adminApi.inquiries(page, status), [page, status])

  return (
    <main>
      <div className="chips">
        {FILTERS.map((f) => (
          <Link key={f.value} to={f.value ? `?status=${f.value}` : '?'} className={status === f.value ? 'on' : ''}>{f.label}</Link>
        ))}
      </div>
      {error && <p className="msg">{error}</p>}
      <div className="sort"><span>총 {data?.totalElements ?? 0}건</span></div>

      <ul className="board">
        {data?.content.length === 0 && <li className="empty">문의가 없습니다.</li>}
        {data?.content.map((q) => (
          <li key={q.id}>
            <Link to={`/admin/inquiries/${q.id}`}>
              <div className="t">
                <em>{q.typeLabel}</em> {q.title}
                {q.hasAttachment && ' 📎'}
                {q.commentCount > 0 && <small> [{q.commentCount}]</small>}
              </div>
              <div className="meta">
                <span>{q.name}{q.company ? ` (${q.company})` : ''} · {q.phone} · {q.createdAt.slice(5, 16).replace('T', ' ')}</span>
                <span className={`state ${q.status === 'DONE' ? 'done' : q.status === 'RECEIVED' ? 'wait' : ''}`}>{q.statusLabel}</span>
              </div>
            </Link>
          </li>
        ))}
      </ul>

      {data && data.totalPages > 1 && (
        <div className="pager">
          {Array.from({ length: data.totalPages }, (_, i) => (
            <Link key={i} to={`?page=${i}${status ? `&status=${status}` : ''}`} className={i === page ? 'on' : ''}>{i + 1}</Link>
          ))}
        </div>
      )}
    </main>
  )
}
