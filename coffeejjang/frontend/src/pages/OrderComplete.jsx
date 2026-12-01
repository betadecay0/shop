import { Link, useLocation } from 'react-router-dom'
import { SubHeader } from '../components/Header.jsx'
import TabBar from '../components/TabBar.jsx'
import OrderView from '../components/OrderView.jsx'

export default function OrderComplete() {
  // 주문 직후 Checkout 에서 넘겨준 주문 정보 (새로고침하면 사라짐 → 주문조회로 안내)
  const order = useLocation().state?.order

  return (
    <>
      <SubHeader title="주문 완료" />
      <main>
        {order ? (
          <>
            <section className="blk" style={{ textAlign: 'center', padding: '24px 14px' }}>
              <h4 style={{ justifyContent: 'center', fontSize: 17 }}>주문이 접수되었습니다</h4>
              <p style={{ color: '#666' }}>
                주문번호 <b>{order.orderNo}</b> 와 주문할 때 입력한 비밀번호로<br />언제든 주문조회를 할 수 있습니다.
              </p>
            </section>
            <OrderView order={order} />
          </>
        ) : (
          <p style={{ padding: 30, textAlign: 'center', color: '#888' }}>표시할 주문이 없습니다.</p>
        )}
        <div style={{ padding: '0 14px 20px' }}>
          <Link to="/orders/lookup" className="btn" style={{ marginBottom: 8 }}>주문조회</Link>
          <Link to="/" className="btn">홈으로</Link>
        </div>
      </main>
      <TabBar />
    </>
  )
}
