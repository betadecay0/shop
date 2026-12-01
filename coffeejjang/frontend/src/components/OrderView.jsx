import { won } from '../api.js'

const PAY_LABEL = { transfer: '무통장입금', card: '신용·체크카드', naverpay: '네이버페이' }

// 주문 상세 (주문완료 / 주문조회 화면 공통)
export default function OrderView({ order }) {
  return (
    <>
      <section className="blk">
        <h4>주문번호 {order.orderNo}</h4>
        <span className="badge">{order.statusLabel}</span>
      </section>

      <section className="blk">
        <h4>주문상품 {order.items.length}건</h4>
        {order.items.map((i, idx) => (
          <div className="oi" key={idx}>
            <div className="img"></div>
            <div className="t">
              {i.productName}
              <small>{[i.option, `${won(i.unitPrice)} × ${i.quantity}개`].filter(Boolean).join(' · ')}</small>
            </div>
            <b>{won(i.amount)}</b>
          </div>
        ))}
      </section>

      <section className="blk">
        <h4>배송지</h4>
        <dl className="kv" style={{ border: 'none', marginTop: 0, paddingTop: 0 }}>
          <dt>받는 분</dt><dd>{order.receiverName} · {order.receiverPhone}</dd>
          <dt>주소</dt><dd>({order.zipcode}) {order.address} {order.addressDetail}</dd>
          {order.memo && <><dt>요청사항</dt><dd>{order.memo}</dd></>}
          {order.trackingNo && <><dt>송장번호</dt><dd>{order.trackingNo}</dd></>}
        </dl>
      </section>

      <section className="blk" style={{ border: 'none' }}>
        <h4>결제</h4>
        <dl className="sum">
          <dt>결제수단</dt><dd>{PAY_LABEL[order.payMethod] ?? order.payMethod}</dd>
          <dt>상품금액</dt><dd>{won(order.itemsAmount)}</dd>
          <dt>배송비</dt><dd>{won(order.shippingFee)}</dd>
          <dt className="t">결제금액</dt><dd className="t">{won(order.totalAmount)}</dd>
        </dl>
      </section>
    </>
  )
}
