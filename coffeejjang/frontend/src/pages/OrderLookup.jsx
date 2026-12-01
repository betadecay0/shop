import { useState } from 'react'
import { api } from '../api.js'
import { SubHeader } from '../components/Header.jsx'
import TabBar from '../components/TabBar.jsx'
import OrderView from '../components/OrderView.jsx'

// 비회원 주문조회: 주문번호 + 주문할 때 정한 비밀번호
export default function OrderLookup() {
  const [orderNo, setOrderNo] = useState('')
  const [password, setPassword] = useState('')
  const [order, setOrder] = useState(null)
  const [error, setError] = useState(null)

  const submit = async (e) => {
    e.preventDefault()
    setError(null)
    setOrder(null)
    try {
      setOrder(await api.lookupOrder(orderNo, password))
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <>
      <SubHeader title="주문조회" />
      <main>
        <form className="blk form" onSubmit={submit}>
          <div className="f"><b>주문번호</b><input className="input" required value={orderNo} onChange={(e) => setOrderNo(e.target.value)} placeholder="예: 20261201153012-4821" /></div>
          <div className="f"><b>주문조회 비밀번호</b><input className="input" type="password" required value={password} onChange={(e) => setPassword(e.target.value)} /></div>
          {error && <p className="msg">{error}</p>}
          <button type="submit" className="btn fill" style={{ width: '100%' }}>조회하기</button>
        </form>
        {order && <OrderView order={order} />}
      </main>
      <TabBar />
    </>
  )
}
