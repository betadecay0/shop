import { Link, useSearchParams } from 'react-router-dom'
import { api } from '../api.js'
import useFetch from '../useFetch.js'
import { SubHeader } from '../components/Header.jsx'
import TabBar from '../components/TabBar.jsx'
import ProductCard from '../components/ProductCard.jsx'
import { PcShopLayout, PcProductGrid } from '../components/pc/PcShop.jsx'
import useIsPc from '../useIsPc.js'

export default function ProductList() {
  // ?category=coffee 같은 쿼리스트링 읽기
  const [params] = useSearchParams()
  const current = params.get('category')

  const { data: categories } = useFetch(api.categories)
  const { data: products, error, loading } = useFetch(() => api.products(current), [current])

  // 지금 선택된 카테고리의 대분류 찾기 (소분류를 골랐으면 그 부모)
  const root = categories?.find((c) => c.code === current || c.children.some((k) => k.code === current))
  const title = root?.name ?? '쇼핑몰'
  const isPc = useIsPc()

  // PC(폭 1024px 이상): 기존 사이트처럼 왼쪽 카테고리 메뉴 + 4열 목록
  if (isPc) {
    const sub = root?.children.find((k) => k.code === current)
    return (
      <PcShopLayout categories={categories} current={current} title={sub?.name ?? title}>
        {error && <p className="msg">{error}</p>}
        <PcProductGrid root={root} current={current} products={products} loading={loading} />
      </PcShopLayout>
    )
  }

  return (
    <>
      <SubHeader title={title} showCart />
      <main>
        {/* 대분류 */}
        <div className="chips">
          <Link to="/products" className={!current ? 'on' : ''}>전체</Link>
          {categories?.map((c) => (
            <Link key={c.code} to={`?category=${c.code}`} className={root?.code === c.code ? 'on' : ''}>
              {c.name}
            </Link>
          ))}
        </div>

        {/* 소분류 (선택한 대분류에 소분류가 있을 때만) */}
        {root?.children.length > 0 && (
          <div className="chips sub">
            <Link to={`?category=${root.code}`} className={current === root.code ? 'on' : ''}>전체</Link>
            {root.children.map((k) => (
              <Link key={k.code} to={`?category=${k.code}`} className={current === k.code ? 'on' : ''}>
                {k.name}
              </Link>
            ))}
          </div>
        )}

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
