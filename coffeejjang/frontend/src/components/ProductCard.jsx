import { Link } from 'react-router-dom'
import { won } from '../api.js'

export default function ProductCard({ p }) {
  return (
    <Link className="card" to={`/products/${p.id}`}>
      <div className="img">
        {p.best && <em className="tagbox">BEST</em>}
        {p.imageUrl ? <img src={p.imageUrl} alt={p.name} /> : <span>상품 이미지</span>}
      </div>
      <div className="n">{p.name}</div>
      {p.subtitle && <div className="m">{p.subtitle}</div>}
      <div className="p">{won(p.price)}</div>
    </Link>
  )
}
