import { useEffect, useState } from 'react'
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom'
import { adminApi } from '../../api.js'

// 관리자 화면 공통 틀. 로그인 안 했으면 로그인 화면으로 보낸다.
export default function AdminLayout() {
  const navigate = useNavigate()
  const [me, setMe] = useState(null)

  useEffect(() => {
    adminApi.me()
      .then(setMe)
      .catch(() => navigate('/admin/login', { replace: true }))
  }, [navigate])

  const logout = async () => {
    await adminApi.logout().catch(() => {})
    navigate('/admin/login', { replace: true })
  }

  if (!me) return <p style={{ padding: 30, color: '#999' }}>확인 중…</p>

  const on = ({ isActive }) => (isActive ? 'on' : '')
  return (
    <>
      <header className="hd admin-hd">
        <Link to="/admin"><b>커피짱 관리자</b></Link>
        <div className="actions">
          <Link to="/" style={{ color: '#ddd', fontSize: 12 }}>사이트</Link>
          <button type="button" className="link" onClick={logout}>로그아웃</button>
        </div>
      </header>
      <nav className="admin-nav">
        <NavLink to="/admin" end className={on}>홈</NavLink>
        <NavLink to="/admin/inquiries" className={on}>문의</NavLink>
        <NavLink to="/admin/products" className={on}>상품</NavLink>
        <NavLink to="/admin/machines" className={on}>임대머신</NavLink>
        <NavLink to="/admin/banners" className={on}>배너</NavLink>
      </nav>
      <Outlet />
    </>
  )
}
