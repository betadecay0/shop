import { Link, useSearchParams } from 'react-router-dom'
import { api } from '../api.js'
import useFetch from '../useFetch.js'
import { SubHeader } from '../components/Header.jsx'
import TabBar from '../components/TabBar.jsx'
import ProductCard from '../components/ProductCard.jsx'

export default function ProductList() {
  // ?category=bean 같은 쿼리스트링 읽기
  const [params] = useSearchParams()
  const current = params.get('category') ?? 'all'

  const { data: categories } = useFetch(api.categories)
  const { data: products, error, loading } = useFetch(() => api.products(current), [current])

  const chips = [{ code: 'all', label: '전체' }, ...(categories ?? [])]

  return (
    <>
      <SubHeader title="원두 · 재료" showCart />
      <main>
        <div className="chips">
          {chips.map((c) => (
            <Link key={c.code} to={`?category=${c.code}`} className={c.code === current ? 'on' : ''}>
              {c.label}
            </Link>
          ))}
        </div>
        <div className="sort"><span>총 {products?.length ?? 0}개</span><span>정렬 ▾</span></div>
        <div className="list-body">
          {error && <p className="msg">{error}</p>}
          {!loading && products?.length === 0 && <p style={{ color: '#999' }}>상품이 없습니다.</p>}
          <div className="grid">
            {products?.map((p) => <ProductCard key={p.id} p={p} />)}
          </div>
        </div>
      </main>
      <TabBar />
    </>
  )
}
