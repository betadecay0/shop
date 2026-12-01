import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { adminApi } from '../../api.js'

export default function AdminLogin() {
  const navigate = useNavigate()
  const [loginId, setLoginId] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState(null)

  const submit = async (e) => {
    e.preventDefault()
    setError(null)
    try {
      await adminApi.login(loginId, password)
      navigate('/admin', { replace: true })
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <form className="blk form" style={{ border: 'none', paddingTop: 60 }} onSubmit={submit}>
      <h4 style={{ justifyContent: 'center', fontSize: 18, marginBottom: 20 }}>커피짱 관리자</h4>
      <div className="f"><b>아이디</b><input className="input" autoComplete="username" required value={loginId} onChange={(e) => setLoginId(e.target.value)} /></div>
      <div className="f"><b>비밀번호</b><input className="input" type="password" autoComplete="current-password" required value={password} onChange={(e) => setPassword(e.target.value)} /></div>
      {error && <p className="msg" style={{ margin: '0 0 10px' }}>{error}</p>}
      <button type="submit" className="btn fill" style={{ width: '100%' }}>로그인</button>
    </form>
  )
}
