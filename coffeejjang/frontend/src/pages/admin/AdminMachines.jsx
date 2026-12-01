import { useRef, useState } from 'react'
import { adminApi } from '../../api.js'
import useFetch from '../../useFetch.js'

const EMPTY = { name: '', summary: '', sortOrder: 0 }

// 관리자 임대머신: 목록 + 펼쳐서 바로 수정 (필드가 적어서 한 화면)
export default function AdminMachines() {
  const [reload, setReload] = useState(0)
  const { data, error } = useFetch(adminApi.machines, [reload])
  const [openId, setOpenId] = useState(null) // 'new' 또는 머신 id
  const refresh = () => setReload((n) => n + 1)

  return (
    <main>
      <div className="board-top">
        <span>무상임대 머신 {data?.length ?? 0}대 (숨김 포함)</span>
        <button type="button" className="btn fill" onClick={() => setOpenId(openId === 'new' ? null : 'new')}>머신 등록</button>
      </div>
      {error && <p className="msg">{error}</p>}
      {openId === 'new' && <MachineForm onDone={() => { setOpenId(null); refresh() }} />}
      <ul className="admin-list">
        {data?.map((m) => (
          <li key={m.id} className={m.visible ? '' : 'hidden-item'} style={{ flexWrap: 'wrap' }}>
            <div className="thumb">{m.imageUrl ? <img src={m.imageUrl} alt="" /> : <span>없음</span>}</div>
            <div className="body">
              <small>{m.visible ? '노출' : '숨김'} · 순서 {m.sortOrder}</small>
              <b>{m.name}</b>
            </div>
            <button type="button" className="btn" onClick={() => setOpenId(openId === m.id ? null : m.id)}>
              {openId === m.id ? '닫기' : '수정'}
            </button>
            {openId === m.id && <MachineForm machine={m} onDone={() => { setOpenId(null); refresh() }} />}
          </li>
        ))}
      </ul>
    </main>
  )
}

function MachineForm({ machine, onDone }) {
  const isNew = !machine
  const [form, setForm] = useState(isNew ? EMPTY : { name: machine.name, summary: machine.summary ?? '', sortOrder: machine.sortOrder })
  const [image, setImage] = useState(null)
  const [error, setError] = useState(null)
  const fileInput = useRef(null)

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.type === 'number' ? Number(e.target.value) : e.target.value })

  const run = async (fn) => {
    setError(null)
    try { await fn(); onDone() } catch (err) { setError(err.message) }
  }

  const save = (e) => {
    e.preventDefault()
    run(async () => {
      if (isNew) {
        await adminApi.createMachine(form, image)
      } else {
        await adminApi.updateMachine(machine.id, form)
        if (image) await adminApi.replaceMachineImage(machine.id, image)
      }
    })
  }

  const preview = image ? URL.createObjectURL(image) : machine?.imageUrl
  return (
    <form className="blk form machine-form" onSubmit={save}>
      <div className="f"><b>이미지 {isNew ? '' : '(바꿀 때만 선택)'}</b>
        <div className="img-grid">
          {preview && <div className="img-cell"><img src={preview} alt="" /></div>}
          <button type="button" className="img-cell add" onClick={() => fileInput.current.click()}>{preview ? '변경' : '+ 선택'}</button>
        </div>
        <input ref={fileInput} type="file" accept=".jpg,.jpeg,.png,.gif,.webp" hidden onChange={(e) => setImage(e.target.files[0] ?? null)} />
      </div>
      <div className="f"><b>모델명 *</b><input className="input" name="name" required maxLength={100} value={form.name} onChange={change} /></div>
      <div className="f"><b>설명</b><textarea className="input" name="summary" rows="3" maxLength={255} value={form.summary} onChange={change} /></div>
      <div className="f"><b>정렬 순서</b><input className="input" name="sortOrder" type="number" value={form.sortOrder} onChange={change} /></div>
      {error && <p className="msg" style={{ margin: '0 0 10px' }}>{error}</p>}
      <button type="submit" className="btn fill" style={{ width: '100%' }}>{isNew ? '등록' : '저장'}</button>
      {!isNew && (
        <button type="button" className="btn" style={{ width: '100%', marginTop: 8 }}
                onClick={() => confirm(machine.visible ? '숨길까요? (단종 등)' : '다시 노출할까요?')
                  && run(() => adminApi.setMachineVisible(machine.id, !machine.visible))}>
          {machine.visible ? '숨기기 (단종 등)' : '다시 노출'}
        </button>
      )}
    </form>
  )
}
