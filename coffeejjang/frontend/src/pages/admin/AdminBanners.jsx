import { useRef, useState } from 'react'
import { adminApi } from '../../api.js'
import useFetch from '../../useFetch.js'

// 자주 쓰는 연결 화면 (직접 입력도 가능)
const LINKS = [
  ['/rental', '무상임대 안내'], ['/rental/apply', '임대 상담 신청'], ['/products', '쇼핑몰'],
  ['/cases', '설치사례'], ['/inquiries/new', '문의하기'],
]

// 관리자 홈 배너: 목록 + 펼쳐서 바로 수정. 삭제 대신 숨김
export default function AdminBanners() {
  const [reload, setReload] = useState(0)
  const { data, error } = useFetch(adminApi.banners, [reload])
  const [openId, setOpenId] = useState(null) // 'new' 또는 배너 id
  const done = () => { setOpenId(null); setReload((n) => n + 1) }
  const nextOrder = Math.max(0, ...(data ?? []).map((b) => b.sortOrder)) + 1

  return (
    <main>
      <div className="board-top">
        <span>홈 배너 {data?.length ?? 0}장 (숨김 포함)</span>
        <button type="button" className="btn fill" onClick={() => setOpenId(openId === 'new' ? null : 'new')}>배너 등록</button>
      </div>
      {error && <p className="msg">{error}</p>}
      {openId === 'new' && <BannerForm nextOrder={nextOrder} onDone={done} />}
      <ul className="admin-list">
        {data?.map((b) => (
          <li key={b.id} className={b.visible ? '' : 'hidden-item'} style={{ flexWrap: 'wrap' }}>
            <div className="thumb wide"><img src={b.imageUrl} alt="" /></div>
            <div className="body">
              <small>{b.visible ? '노출' : '숨김'} · 순서 {b.sortOrder}</small>
              <b>{b.altText}</b>
              <small>{b.linkUrl ?? '링크 없음'}</small>
            </div>
            <button type="button" className="btn" onClick={() => setOpenId(openId === b.id ? null : b.id)}>
              {openId === b.id ? '닫기' : '수정'}
            </button>
            {openId === b.id && <BannerForm banner={b} onDone={done} />}
          </li>
        ))}
      </ul>
    </main>
  )
}

function BannerForm({ banner, nextOrder, onDone }) {
  const isNew = !banner
  const [form, setForm] = useState({
    altText: banner?.altText ?? '', linkUrl: banner?.linkUrl ?? '',
    sortOrder: banner?.sortOrder ?? nextOrder, visible: banner?.visible ?? true,
  })
  const [image, setImage] = useState(null)
  const [error, setError] = useState(null)
  const [busy, setBusy] = useState(false)
  const fileInput = useRef(null)

  const change = (e) => {
    const { name, type, value, checked } = e.target
    setForm({ ...form, [name]: type === 'checkbox' ? checked : value })
  }

  const save = async (e) => {
    e.preventDefault()
    if (isNew && !image) return setError('배너 사진을 선택하세요')
    const data = { ...form, linkUrl: form.linkUrl.trim() || null, sortOrder: Number(form.sortOrder) }
    setBusy(true)
    setError(null)
    try {
      await (isNew ? adminApi.createBanner(data, image) : adminApi.updateBanner(banner.id, data))
      onDone()
    } catch (err) {
      setError(err.message)
      setBusy(false)
    }
  }

  const preview = image ? URL.createObjectURL(image) : banner?.imageUrl
  return (
    <form className="blk form machine-form" onSubmit={save}>
      <div className="f"><b>사진 {isNew && '*'}</b>
        {preview && <img className="banner-preview" src={preview} alt="" />}
        {isNew ? (
          <>
            <button type="button" className="btn" onClick={() => fileInput.current.click()}>{image ? '다른 사진 선택' : '사진 선택'}</button>
            <small style={{ color: '#888', display: 'block', marginTop: 4 }}>가로 1920 × 세로 660 크기가 가장 잘 맞아요. 휴대폰에서는 양옆이 잘리니 글자는 가운데에 두세요</small>
            <input ref={fileInput} type="file" accept=".jpg,.jpeg,.png,.gif,.webp" hidden onChange={(e) => setImage(e.target.files[0] ?? image)} />
          </>
        ) : <small style={{ color: '#888' }}>사진을 바꾸려면 새 배너를 등록하고 이 배너는 숨기세요</small>}
      </div>
      <div className="f"><b>사진 설명 *</b><input className="input" name="altText" required maxLength={100} value={form.altText} onChange={change} placeholder="예: 여름 원두 할인 행사" /></div>
      <div className="f"><b>눌렀을 때 이동할 주소</b>
        <input className="input" name="linkUrl" list="banner-links" maxLength={255} value={form.linkUrl} onChange={change} placeholder="비워 두면 이동하지 않아요" />
        <datalist id="banner-links">{LINKS.map(([url, label]) => <option key={url} value={url}>{label}</option>)}</datalist>
      </div>
      <div className="f"><b>순서 (작은 숫자가 먼저)</b><input className="input" name="sortOrder" type="number" required value={form.sortOrder} onChange={change} /></div>
      <label className="f" style={{ display: 'block' }}><input name="visible" type="checkbox" checked={form.visible} onChange={change} /> 홈 화면에 보이기</label>
      {error && <p className="msg" style={{ margin: '0 0 10px' }}>{error}</p>}
      <button type="submit" className="btn fill" style={{ width: '100%' }} disabled={busy}>{busy ? '저장 중…' : isNew ? '등록' : '저장'}</button>
    </form>
  )
}
