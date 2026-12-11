import { Link } from 'react-router-dom'
import { won } from '../../api.js'

// PC 쇼핑몰 화면: 기존 사이트(product_list.php) 모양 그대로.
// 왼쪽 액자 모양 카테고리 메뉴(220px) + 오른쪽 내용(950px)

const SKIN = '/images/pc/skin'

/** 쇼핑몰 공통 틀: 왼쪽 메뉴 + 오른쪽 내용 */
export function PcShopLayout({ categories, current, title, children }) {
  return (
    <div className="pc-inner pc-shop">
      <PcShopSide categories={categories} current={current} />
      <div className="pc-shop-body">
        <h2 className="pc-shop-title">ㆍ{title}</h2>
        {children}
      </div>
    </div>
  )
}

function PcShopSide({ categories, current }) {
  const isOn = (c) => c.code === current || c.children.some((k) => k.code === current)
  return (
    <aside className="pc-side">
      <img src={`${SKIN}/left_menu_table1.gif`} alt="" className="edge" />
      <div className="frame">
        <img src={`${SKIN}/left_menu_table_img1.gif`} alt="" />
        <div className="box">
          <Link to="/products" className="ttl">쇼핑몰</Link>
          <ul>
            {/* 기존 사이트 첫 메뉴. 머신은 무상임대라 임대 안내로 연결 */}
            <li><Link to="/rental">ㆍ원두커피머신</Link></li>
            {categories?.map((c) => (
              <li key={c.code} className={isOn(c) ? 'on' : ''}>
                <Link to={`/products?category=${c.code}`}>ㆍ{c.name}</Link>
                {isOn(c) && c.children.length > 0 && (
                  <ul className="sub">
                    {c.children.map((k) => (
                      <li key={k.code} className={k.code === current ? 'on' : ''}>
                        <Link to={`/products?category=${k.code}`}>{k.name}</Link>
                      </li>
                    ))}
                  </ul>
                )}
              </li>
            ))}
          </ul>
        </div>
        <img src={`${SKIN}/left_menu_table_img2.gif`} alt="" />
      </div>
      <img src={`${SKIN}/left_menu_table5.gif`} alt="" className="edge" />
    </aside>
  )
}

/** 상품 목록 (4열, 200×200 사진 칸) */
export function PcProductGrid({ root, current, products, loading }) {
  return (
    <>
      {root?.children.length > 0 && (
        <div className="pc-subtabs">
          {root.children.map((k) => (
            <Link key={k.code} to={`/products?category=${k.code}`} className={k.code === current ? 'on' : ''}>{k.name}</Link>
          ))}
        </div>
      )}
      <p className="pc-count">총 <b>{products?.length ?? 0}개</b>의 제품이 진열되어 있습니다.</p>
      {!loading && products?.length === 0 && <p className="pc-empty">상품이 없습니다.</p>}
      <div className="pc-grid">
        {products?.map((p) => (
          <Link key={p.id} to={`/products/${p.id}`}>
            <span className="img">{p.imageUrl && <img src={p.imageUrl} alt={p.name} loading="lazy" />}</span>
            <span className="n">{p.name}</span>
            {p.subtitle && <span className="n">{p.subtitle}</span>}
            <span className="p">{won(p.price)}</span>
          </Link>
        ))}
      </div>
    </>
  )
}

/** 상품 상세: 사진 왼쪽 + 정보 표 오른쪽, 아래 제품상세보기 */
export function PcProductDetail({ product }) {
  const buy = product.legacyUrl
    ? { href: product.legacyUrl, target: '_blank', rel: 'noopener noreferrer' }
    : null
  return (
    <div className="pc-detail">
      <div className="top">
        <div className="pic">{product.images[0] && <img src={product.images[0]} alt={product.name} />}</div>
        <div className="info">
          <div className="name">{product.name}{product.subtitle && <><br />{product.subtitle}</>}</div>
          {product.code && <div className="row"><img src={`${SKIN}/product_skin_icon1.gif`} alt="" />{product.code}</div>}
          {product.summary && <div className="row">{product.summary}</div>}
          <div className="row"><img src={`${SKIN}/product_skin_icon1.gif`} alt="" /><b>판매가격 :</b><span className="pr">{won(product.price)}</span></div>
          <div className="row"><img src={`${SKIN}/product_skin_icon1.gif`} alt="" /><b>주문수량 :</b><input type="number" defaultValue={1} min={1} aria-label="주문수량" /> 개</div>
          <div className="btns">
            {buy ? <a {...buy} className="cart">장바구니담기</a> : <span className="cart off">준비 중</span>}
            {buy ? <a {...buy} className="buy">바로구매하기</a> : <span className="buy off">준비 중</span>}
          </div>
        </div>
      </div>

      <h3 className="pc-dh"><img src={`${SKIN}/icon_arrow8.gif`} alt="" />제품상세보기</h3>
      <div className="pc-dbody">
        {product.detailImages?.map((src) => <img key={src} src={src} alt="" loading="lazy" />)}
        {product.detailHtml && <div className="txt" dangerouslySetInnerHTML={{ __html: product.detailHtml }} />}
      </div>

      <h3 className="pc-dh"><img src={`${SKIN}/icon_arrow8.gif`} alt="" />상품문의</h3>
      <p className="pc-dnote">
        상품에 대해 궁금한 점은 <Link to={`/inquiries/new?productId=${product.id}`}>1:1 문의</Link>를 남겨주세요. (비밀글로 등록됩니다)
      </p>
    </div>
  )
}
