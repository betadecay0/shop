import { useEffect, useState } from 'react'
import { Link, Outlet, useNavigate } from 'react-router-dom'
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

  return (
    <>
      <header className="hd admin-hd">
        <Link to="/admin"><b>커피짱 관리자</b></Link>
        <div className="actions">
          <span style={{ color: '#888', fontSize: 12 }}>{me.loginId}</span>
          <button type="button" className="link" onClick={logout}>로그아웃</button>
        </div>
      </header>
      <Outlet />
    </>
  )
}
