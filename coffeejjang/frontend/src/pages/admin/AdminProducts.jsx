import { useState } from 'react'
import { Link } from 'react-router-dom'
import { adminApi, won } from '../../api.js'
import useFetch from '../../useFetch.js'

// 관리자 상품 목록 (숨긴 상품 포함). 삭제 대신 숨김/노출 토글
export default function AdminProducts() {
  const [reload, setReload] = useState(0)
  const [filter, setFilter] = useState('all') // all | visible | hidden
  const { data, error } = useFetch(adminApi.products, [reload])

  const toggle = async (p) => {
    const msg = p.visible ? `"${p.name}" 을(를) 숨길까요? 손님 화면에서 안 보이게 됩니다.` : `"${p.name}" 을(를) 다시 판매할까요?`
    if (!confirm(msg)) return
    try {
      await adminApi.setProductVisible(p.id, !p.visible)
      setReload((n) => n + 1)
    } catch (e) {
      alert(e.message)
    }
  }

  const list = data?.filter((p) => filter === 'all' || (filter === 'visible' ? p.visible : !p.visible))

  return (
    <main>
      <div className="board-top">
        <div className="chips" style={{ padding: 0, border: 'none' }}>
          {[['all', '전체'], ['visible', '판매중'], ['hidden', '숨김']].map(([v, l]) => (
            <a key={v} className={filter === v ? 'on' : ''} onClick={() => setFilter(v)} style={{ cursor: 'pointer' }}>{l}</a>
          ))}
        </div>
        <Link to="/admin/products/new" className="btn fill">상품 등록</Link>
      </div>
      {error && <p className="msg">{error}</p>}
      <ul className="admin-list">
        {list?.map((p) => (
          <li key={p.id} className={p.visible ? '' : 'hidden-item'}>
            <Link to={`/admin/products/${p.id}`} className="thumb">
              {p.images[0] ? <img src={p.images[0].url} alt="" /> : <span>없음</span>}
            </Link>
            <Link to={`/admin/products/${p.id}`} className="body">
              <small>{p.categoryName}{p.code ? ` · ${p.code}` : ''}{p.best ? ' · BEST' : ''}</small>
              <b>{p.name}</b>
              <span>{won(p.price)}</span>
            </Link>
            <button type="button" className="btn" onClick={() => toggle(p)}>{p.visible ? '숨기기' : '판매'}</button>
          </li>
        ))}
      </ul>
    </main>
  )
}
