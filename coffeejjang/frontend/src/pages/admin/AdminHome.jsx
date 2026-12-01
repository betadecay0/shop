import { Link } from 'react-router-dom'
import { adminApi } from '../../api.js'
import useFetch from '../../useFetch.js'

// 관리자 홈: 한눈에 보는 숫자 + 최근 문의
export default function AdminHome() {
  const { data: s, error } = useFetch(adminApi.summary)

  if (error) return <p className="msg">{error}</p>
  if (!s) return null

  return (
    <main>
      <section className="blk">
        <h4>문의</h4>
        <div className="stats">
          <Link to="/admin/inquiries?status=RECEIVED" className={`stat ${s.waitingInquiries ? 'alert' : ''}`}>
            <b>{s.waitingInquiries}</b><span>답변대기</span>
          </Link>
          <Link to="/admin/inquiries?status=IN_PROGRESS" className="stat"><b>{s.inProgressInquiries}</b><span>처리중</span></Link>
          <Link to="/admin/inquiries" className="stat"><b>{s.todayInquiries}</b><span>오늘 접수</span></Link>
        </div>
      </section>

      <section className="blk">
        <h4>상품 · 임대머신</h4>
        <div className="stats">
          <Link to="/admin/products" className="stat"><b>{s.visibleProducts}</b><span>판매중 상품</span></Link>
          <Link to="/admin/products" className="stat"><b>{s.hiddenProducts}</b><span>숨긴 상품</span></Link>
          <Link to="/admin/machines" className="stat"><b>{s.visibleMachines}</b><span>임대 머신</span></Link>
        </div>
      </section>

      <section className="blk" style={{ border: 'none' }}>
        <h4>최근 문의 <Link to="/admin/inquiries">전체 ›</Link></h4>
        <ul className="board">
          {s.recentInquiries.length === 0 && <li className="empty">문의가 없습니다.</li>}
          {s.recentInquiries.map((q) => (
            <li key={q.id}>
              <Link to={`/admin/inquiries/${q.id}`}>
                <div className="t"><em>{q.typeLabel}</em> {q.title}</div>
                <div className="meta">
                  <span>{q.name} · {q.createdAt.slice(5, 16).replace('T', ' ')}</span>
                  <span className={`state ${q.status === 'DONE' ? 'done' : q.status === 'RECEIVED' ? 'wait' : ''}`}>{q.statusLabel}</span>
                </div>
              </Link>
            </li>
          ))}
        </ul>
      </section>
    </main>
  )
}
