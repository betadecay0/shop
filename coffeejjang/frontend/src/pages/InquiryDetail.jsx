import { useEffect, useState } from 'react'
import { Link, useLocation, useParams } from 'react-router-dom'
import { api } from '../api.js'
import { SubHeader } from '../components/Header.jsx'
import FilePicker from '../components/FilePicker.jsx'
import Attachments from '../components/Attachments.jsx'

// 비밀글 상세: 글 비밀번호 확인 → 본문 + 첨부 + 댓글(손님 ↔ 관리자) + 댓글 쓰기
export default function InquiryDetail() {
  const { id } = useParams()
  const location = useLocation()

  const [password, setPassword] = useState(location.state?.password ?? '')
  const [inquiry, setInquiry] = useState(null)
  const [error, setError] = useState(null)

  const open = async (pw) => {
    setError(null)
    try {
      setInquiry(await api.viewInquiry(id, pw))
    } catch (e) {
      setError(e.message)
    }
  }

  // 방금 작성하고 넘어온 경우 비밀번호를 다시 묻지 않음
  useEffect(() => {
    if (location.state?.password) open(location.state.password)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id])

  if (!inquiry) {
    return (
      <>
        <SubHeader title="1:1 문의" />
        <form className="blk form" style={{ border: 'none', paddingTop: 30 }}
              onSubmit={(e) => { e.preventDefault(); open(password) }}>
          <p style={{ textAlign: 'center', marginBottom: 16 }}>🔒 비밀글입니다.<br />작성할 때 정한 글 비밀번호를 입력하세요.</p>
          <input className="input" type="password" required autoFocus value={password} onChange={(e) => setPassword(e.target.value)} />
          {error && <p className="msg" style={{ margin: '10px 0 0' }}>{error}</p>}
          <button type="submit" className="btn fill" style={{ width: '100%', marginTop: 10 }}>확인</button>
          <Link to="/inquiries" className="btn" style={{ marginTop: 8 }}>목록</Link>
        </form>
      </>
    )
  }

  const q = inquiry
  return (
    <>
      <SubHeader title="1:1 문의" />
      <main>
        <section className="blk">
          <div className="c" style={{ color: '#888', fontSize: 11 }}>{q.typeLabel} · {q.createdAt.slice(0, 16).replace('T', ' ')}</div>
          <h4 style={{ fontSize: 16, margin: '4px 0 8px' }}>{q.title} <span className="state">{q.status}</span></h4>
          <dl className="kv" style={{ marginTop: 0 }}>
            <dt>작성자</dt><dd>{q.name} · {q.phone}</dd>
            {q.company && <><dt>상호</dt><dd>{q.company}</dd></>}
            {q.machineName && <><dt>관심 머신</dt><dd>{q.machineName}</dd></>}
            {q.productName && <><dt>상품</dt><dd>{q.productName}</dd></>}
            {q.region && <><dt>설치 지역</dt><dd>{q.region}</dd></>}
            {q.dailyCups && <><dt>사용량</dt><dd>{q.dailyCups}</dd></>}
          </dl>
          <p className="content">{q.content}</p>
          <Attachments files={q.attachments} load={(fid) => api.downloadAttachment(q.id, fid, password)} />
        </section>

        <section className="blk" style={{ border: 'none' }}>
          <h4>댓글 {q.comments.length}</h4>
          {q.comments.length === 0 && <p style={{ color: '#999' }}>아직 답변이 없습니다. 확인 후 답변드리겠습니다.</p>}
          {q.comments.map((c) => (
            <div key={c.id} className={`cmt ${c.writerType === 'ADMIN' ? 'admin' : ''}`}>
              <div className="who">
                <b>{c.writerType === 'ADMIN' ? '다솜코리아 담당자' : c.writerName}</b>
                <small>{c.createdAt.slice(0, 16).replace('T', ' ')}</small>
              </div>
              <p className="content">{c.content}</p>
              <Attachments files={c.attachments} load={(fid) => api.downloadAttachment(q.id, fid, password)} />
            </div>
          ))}
          <CommentForm id={q.id} password={password} onAdded={setInquiry} />
          <Link to="/inquiries" className="btn" style={{ marginTop: 12 }}>목록</Link>
        </section>
      </main>
    </>
  )
}

function CommentForm({ id, password, onAdded }) {
  const [content, setContent] = useState('')
  const [files, setFiles] = useState([])
  const [error, setError] = useState(null)
  const [submitting, setSubmitting] = useState(false)

  const submit = async (e) => {
    e.preventDefault()
    setError(null)
    setSubmitting(true)
    try {
      onAdded(await api.addComment(id, password, content, files))
      setContent('')
      setFiles([])
    } catch (err) {
      setError(err.message)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <form className="cmt-form" onSubmit={submit}>
      <textarea className="input" rows="3" required maxLength={2000} placeholder="추가 문의나 답글을 남겨주세요"
                value={content} onChange={(e) => setContent(e.target.value)} />
      <FilePicker files={files} onChange={setFiles} />
      {error && <p className="msg" style={{ margin: '8px 0 0' }}>{error}</p>}
      <button type="submit" className="btn fill" style={{ width: '100%', marginTop: 8 }} disabled={submitting}>
        {submitting ? '등록 중…' : '댓글 등록'}
      </button>
    </form>
  )
}
