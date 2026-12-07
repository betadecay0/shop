import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { adminApi } from '../../api.js'
import FilePicker from '../../components/FilePicker.jsx'
import Attachments from '../../components/Attachments.jsx'

const STATUSES = [
  { value: 'RECEIVED', label: '답변대기' },
  { value: 'IN_PROGRESS', label: '처리중' },
  { value: 'DONE', label: '답변완료' },
]

// 관리자: 문의 상세 + 답변 댓글 + 상태 변경 + 내부 메모
export default function AdminInquiryDetail() {
  const { id } = useParams()
  const [data, setData] = useState(null)
  const [error, setError] = useState(null)
  const [memo, setMemo] = useState('')

  useEffect(() => {
    adminApi.inquiry(id)
      .then((d) => { setData(d); setMemo(d.adminMemo ?? '') })
      .catch((e) => setError(e.message))
  }, [id])

  if (error) return <p className="msg">{error}</p>
  if (!data) return null

  const q = data.inquiry
  const load = (fid) => adminApi.downloadAttachment(q.id, fid)

  const update = async (body) => {
    try {
      const d = await adminApi.update(q.id, body)
      setData(d)
    } catch (e) {
      alert(e.message)
    }
  }

  return (
    <main>
      <section className="blk">
        <div style={{ color: '#888', fontSize: 11 }}>{q.typeLabel} · {q.createdAt.slice(0, 16).replace('T', ' ')}</div>
        <h4 style={{ fontSize: 16, margin: '4px 0 8px' }}>{q.title}</h4>
        <dl className="kv" style={{ marginTop: 0 }}>
          <dt>작성자</dt><dd>{q.name}</dd>
          <dt>연락처</dt><dd><a href={`tel:${q.phone}`}>{q.phone}</a></dd>
          {q.email && <><dt>메일</dt><dd><a href={`mailto:${q.email}`}>{q.email}</a></dd></>}
          {q.company && <><dt>상호</dt><dd>{q.company}</dd></>}
          {q.machineName && <><dt>관심 머신</dt><dd>{q.machineName}</dd></>}
          {q.productName && <><dt>상품</dt><dd>{q.productName}</dd></>}
          {q.region && <><dt>설치 지역</dt><dd>{q.region}</dd></>}
          {q.dailyCups && <><dt>사용량</dt><dd>{q.dailyCups}</dd></>}
        </dl>
        <p className="content">{q.content}</p>
        <Attachments files={q.attachments} load={load} />
      </section>

      <section className="blk">
        <h4>상태</h4>
        <div className="seg">
          {STATUSES.map((s) => (
            <label key={s.value}>
              <input type="radio" name="status" checked={data.statusCode === s.value} onChange={() => update({ status: s.value })} />
              <span>{s.label}</span>
            </label>
          ))}
        </div>
        <h4 style={{ marginTop: 14 }}>내부 메모 <small style={{ fontWeight: 400, color: '#999' }}>(손님에게 안 보임)</small></h4>
        <textarea className="input" rows="2" value={memo} onChange={(e) => setMemo(e.target.value)} />
        <button type="button" className="btn" style={{ marginTop: 6, padding: '8px 0', fontSize: 12, width: '100%' }}
                onClick={() => update({ adminMemo: memo })}>메모 저장</button>
      </section>

      <section className="blk" style={{ border: 'none' }}>
        <h4>댓글 {q.comments.length}</h4>
        {q.comments.map((c) => (
          <div key={c.id} className={`cmt ${c.writerType === 'ADMIN' ? 'admin' : ''}`}>
            <div className="who">
              <b>{c.writerType === 'ADMIN' ? '관리자 답변' : c.writerName}</b>
              <small>{c.createdAt.slice(0, 16).replace('T', ' ')}</small>
            </div>
            <p className="content">{c.content}</p>
            <Attachments files={c.attachments} load={load} />
          </div>
        ))}
        <ReplyForm id={q.id} onAdded={setData} />
        <Link to="/admin/inquiries" className="btn" style={{ marginTop: 12 }}>목록</Link>
      </section>
    </main>
  )
}

function ReplyForm({ id, onAdded }) {
  const [content, setContent] = useState('')
  const [files, setFiles] = useState([])
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState(null)

  const submit = async (e) => {
    e.preventDefault()
    setError(null)
    setSubmitting(true)
    try {
      onAdded(await adminApi.reply(id, content, files))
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
      <textarea className="input" rows="4" required maxLength={5000} placeholder="답변을 입력하세요 (등록하면 답변완료로 바뀝니다)"
                value={content} onChange={(e) => setContent(e.target.value)} />
      <FilePicker files={files} onChange={setFiles} />
      {error && <p className="msg" style={{ margin: '8px 0 0' }}>{error}</p>}
      <button type="submit" className="btn fill" style={{ width: '100%', marginTop: 8 }} disabled={submitting}>
        {submitting ? '등록 중…' : '답변 등록'}
      </button>
    </form>
  )
}
