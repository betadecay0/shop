import { Link, useParams } from 'react-router-dom'
import { api, won } from '../api.js'
import useFetch from '../useFetch.js'
import { SubHeader } from '../components/Header.jsx'
import { PcShopLayout, PcProductDetail } from '../components/pc/PcShop.jsx'
import useIsPc from '../useIsPc.js'

// 상품 상세.
// 1차: 결제는 기존 사이트에서 한다 (설계 결정 ⑥) → [구매하기]는 기존 사이트의 같은 상품 페이지로 이동.
// 가격·결제는 기존 사이트가 자기 DB 로 계산하므로 우리 쪽에서 금액을 넘기지 않는다.
// (자체 장바구니/주문 기능은 코드에 남겨두고, PG 연동 때 다시 연결)
export default function ProductDetail() {
  const { id } = useParams()
  const { data: product, error } = useFetch(() => api.product(id), [id])
  const isPc = useIsPc()
  const { data: categories } = useFetch(api.categories)

  // PC(폭 1024px 이상): 기존 사이트처럼 왼쪽 카테고리 메뉴 + 사진·정보 2단
  if (isPc) {
    return (
      <PcShopLayout categories={categories} current={product?.categoryCode} title={product?.categoryName ?? '쇼핑몰'}>
        {error && <p className="msg">{error}</p>}
        {product && <PcProductDetail product={product} />}
      </PcShopLayout>
    )
  }

  if (error) return <><SubHeader /><p className="msg">{error}</p></>
  if (!product) return <SubHeader />

  return (
    <>
      <SubHeader />
      <main>
        <div className="img dimg">
          {product.images.length > 0
            ? <img src={product.images[0]} alt={product.name} style={{ objectFit: 'contain', background: '#fff' }} />
            : <span>상품 이미지</span>}
        </div>

        <div className="info">
          <div className="c">{product.categoryName}</div>
          <h2>{product.name}</h2>
          {product.subtitle && <div className="c" style={{ fontSize: 13 }}>{product.subtitle}</div>}
          <div className="pr">{won(product.price)}</div>
          {product.summary && <p style={{ marginTop: 6, color: '#555' }}>{product.summary}</p>}
          <dl className="kv">
            {product.code && <><dt>상품코드</dt><dd>{product.code}</dd></>}
            <dt>배송</dt><dd>배송비 · 출고 기준 안내</dd>
          </dl>
        </div>

        <div className="dtabs">
          <div className="on">상세정보</div>
          <Link to={`/inquiries/new?productId=${product.id}`}>상품문의</Link>
        </div>
        {/* 제품상세보기 이미지 (기존 사이트와 같은 순서: 이미지 → 설명 문구) */}
        {product.detailImages?.map(src => (
          <img key={src} src={src} alt="" loading="lazy" style={{ display: 'block', width: '100%', height: 'auto' }} />
        ))}
        <div className="detail" style={{ padding: 14 }}>
          {product.detailHtml
            // 상세설명 HTML (초기 데이터는 서버에서 이스케이프, 이후 관리자만 입력 가능)
            ? <div dangerouslySetInnerHTML={{ __html: product.detailHtml }} />
            : !product.detailImages?.length && <div className="img" style={{ height: 200 }}><span>상세 이미지 영역</span></div>}
        </div>
      </main>

      <div className="fixed-bottom buybar">
        <Link to={`/inquiries/new?productId=${product.id}`} className="btn">상품문의</Link>
        {product.legacyUrl
          ? <a href={product.legacyUrl} target="_blank" rel="noopener noreferrer" className="btn fill">구매하기</a>
          : <button type="button" className="btn fill" disabled>준비 중</button>}
      </div>
    </>
  )
}
