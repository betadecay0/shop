import { Link } from 'react-router-dom'
import { won } from '../api.js'

// _product_card.html
export default function ProductCard({ p }) {
  return (
    <Link className="card" to={`/products/${p.id}`}>
      <div className="img">
        {p.best && <em className="tagbox">BEST</em>}
        <span>상품 이미지</span>
      </div>
      <div className="n">{p.name}</div>
      <div className="p">{won(p.price)}</div>
    </Link>
  )
}
