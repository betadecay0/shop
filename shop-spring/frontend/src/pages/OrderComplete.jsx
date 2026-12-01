import { Link, useParams } from 'react-router-dom'
import { api, won } from '../api.js'
import useFetch from '../useFetch.js'
import { SubHeader } from '../components/Header.jsx'
import TabBar from '../components/TabBar.jsx'

export default function OrderComplete() {
  const { id } = useParams()
  const { data: order, error } = useFetch(() => api.order(id), [id])

  return (
    <>
      <SubHeader title="주문 완료" />
      <main>
        {error && <p className="msg">{error}</p>}
        {order && (
          <>
            <section className="blk" style={{ textAlign: 'center', padding: '28px 14px' }}>
              <h4 style={{ justifyContent: 'center', fontSize: 17 }}>주문이 접수되었습니다</h4>
              주문번호 {order.id}
            </section>
            <section className="blk">
              <h4>주문상품 {order.items.length}건</h4>
              {order.items.map((i, idx) => (
                <div className="oi" key={idx}>
                  <div className="img"></div>
                  <div className="t">
                    {i.productName}
                    <small>{[i.option, `${i.quantity}개`].filter(Boolean).join(' · ')}</small>
                  </div>
                  <b>{won(i.amount)}</b>
                </div>
              ))}
            </section>
            <section className="blk" style={{ border: 'none' }}>
              <dl className="sum">
                <dt className="t">결제금액</dt><dd className="t">{won(order.totalAmount)}</dd>
              </dl>
              <Link to="/" className="btn" style={{ marginTop: 16 }}>홈으로</Link>
            </section>
          </>
        )}
      </main>
      <TabBar />
    </>
  )
}
