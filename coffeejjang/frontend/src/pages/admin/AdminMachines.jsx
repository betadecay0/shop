import { useRef, useState } from 'react'
import { adminApi } from '../../api.js'
import useFetch from '../../useFetch.js'

const EMPTY = { name: '', summary: '', detailText: '', sortOrder: 0 }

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
            {openId === m.id && <MachineForm machine={m} onDone={() => { setOpenId(null); refresh() }} onChanged={refresh} />}
          </li>
        ))}
      </ul>
    </main>
  )
}

function MachineForm({ machine, onDone, onChanged }) {
  const isNew = !machine
  const [form, setForm] = useState(isNew ? EMPTY : { name: machine.name, summary: machine.summary ?? '', detailText: machine.detailText ?? '', sortOrder: machine.sortOrder })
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
      <div className="f"><b>한 줄 요약</b><textarea className="input" name="summary" rows="2" maxLength={255} value={form.summary} onChange={change} /></div>
      <div className="f"><b>특징 (한 줄에 하나씩)</b>
        <small style={{ color: '#888' }}>임대 상담 화면에서 머신을 고르면 위에 목록으로 나와요</small>
        <textarea className="input" name="detailText" rows="8" maxLength={5000} value={form.detailText} onChange={change}
                  placeholder={'크리스탈 3D 입체패턴의 고급형 디자인\n10가지 선택 버튼의 다양한 커피 메뉴'} />
      </div>
      <div className="f"><b>정렬 순서</b><input className="input" name="sortOrder" type="number" value={form.sortOrder} onChange={change} /></div>
      {isNew
        ? <p style={{ color: '#888', fontSize: 12 }}>상세보기 사진은 등록한 뒤 [수정]에서 추가할 수 있어요</p>
        : <DetailImages machine={machine} onChanged={onChanged} />}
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

// 상세보기 사진: 바로 추가/삭제된다 (저장 버튼과 별개). 임대 상담 화면의 [상세보기]를 누르면 이 순서대로 나온다.
function DetailImages({ machine, onChanged }) {
  const [images, setImages] = useState(machine.detailImages ?? [])
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)
  const fileInput = useRef(null)

  const run = async (fn) => {
    setBusy(true); setError(null)
    try { setImages((await fn()).detailImages); onChanged() } catch (err) { setError(err.message) } finally { setBusy(false) }
  }

  const add = (e) => {
    const files = [...e.target.files]
    e.target.value = ''
    if (files.length) run(() => adminApi.addMachineDetailImages(machine.id, files))
  }

  return (
    <div className="f"><b>상세보기 사진 ({images.length}장, 바로 반영)</b>
      <div className="img-grid">
        {images.map((src, i) => (
          <div className="img-cell top" key={src + i} title={`${i + 1}번째`}>
            <img src={src} alt="" />
            <button type="button" disabled={busy}
                    onClick={() => confirm(`${i + 1}번째 사진을 지울까요?`) && run(() => adminApi.removeMachineDetailImage(machine.id, i))}>✕</button>
          </div>
        ))}
        <button type="button" className="img-cell add" disabled={busy} onClick={() => fileInput.current.click()}>
          {busy ? '처리 중…' : '+ 추가'}
        </button>
      </div>
      <input ref={fileInput} type="file" accept=".jpg,.jpeg,.png,.gif,.webp" multiple hidden onChange={add} />
      {error && <p className="msg" style={{ margin: '6px 0 0' }}>{error}</p>}
    </div>
  )
}
