import { Link, useLocation } from 'react-router-dom'
import { PC_MENU } from './pcMenu.js'

// 기존 사이트 왼쪽 액자 모양 메뉴 (모든 하위 화면 공통).
// items: [{ label, to, on, children: [{ label, to, on }] }] — on 인 항목은 갈색 띠, 그 아래 회색 하위 메뉴

const SKIN = '/images/pc/skin'

export function PcSide({ title, titleTo, items }) {
  return (
    <aside className="pc-side">
      <img src={`${SKIN}/left_menu_table1.gif`} alt="" className="edge" />
      <div className="frame">
        <img src={`${SKIN}/left_menu_table_img1.gif`} alt="" />
        <div className="box">
          <Link to={titleTo} className="ttl">{title}</Link>
          <ul>
            {items.map((it) => (
              <li key={it.label} className={it.on ? 'on' : ''}>
                <Link to={it.to}>ㆍ{it.label}</Link>
                {it.on && it.children?.length > 0 && (
                  <ul className="sub">
                    {it.children.map((k) => (
                      <li key={k.label} className={k.on ? 'on' : ''}><Link to={k.to}>{k.label}</Link></li>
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

/** 왼쪽 메뉴 + 오른쪽 내용(제목 ㆍ…) 틀 */
export function PcSideLayout({ side, title, children }) {
  return (
    <div className="pc-inner pc-shop">
      <PcSide {...side} />
      <div className="pc-shop-body">
        <h2 className="pc-shop-title">ㆍ{title}</h2>
        {children}
      </div>
    </div>
  )
}

const pathOf = (to) => to.split('?')[0]

// 메뉴 주소가 지금 주소와 얼마나 맞는지: 완전히 같으면 최고점, 경로 앞부분이 같으면 경로 길이만큼, 아니면 -1
function score(to, pathname, here) {
  if (to === here) return 10000
  const p = pathOf(to)
  return pathname === p || pathname.startsWith(p + '/') ? p.length : -1
}

/** 지금 주소가 상단 메뉴 중 어느 구역(임대/판매, 고객게시판 …)이고 그 안의 어느 항목인지. 홈·쇼핑몰은 따로 그림 */
export function findSection(pathname, search) {
  const here = pathname + search
  let best = null // { s, menu, item }
  for (const menu of PC_MENU) {
    if (menu.label === '쇼핑몰') continue
    // 구역 대표 주소가 맞으면 같은 점수끼리는 그 구역 우선 (/inquiries/new → 고객게시판)
    const bonus = score(menu.to, pathname, here) >= 0 ? 0.5 : 0
    for (const item of menu.children.flatMap((c) => [c, ...(c.children ?? [])])) {
      const s = score(item.to, pathname, here)
      // 같은 점수면 뒤(더 안쪽) 항목: 상위 메뉴와 첫 하위 메뉴가 같은 주소일 때 하위가 표시되게
      if (s >= 0 && (!best || s + bonus >= best.s)) best = { s: s + bonus, menu, item }
    }
  }
  if (!best) return null

  const { menu, item } = best
  const items = menu.children.map((c) => {
    const children = c.children?.map((k) => ({ ...k, on: k === item }))
    return { ...c, on: c === item || children?.some((k) => k.on), children }
  })
  return { side: { title: menu.label, titleTo: menu.to, items }, title: item.label }
}

/** App 에서 사용: 하위 화면이면 왼쪽 메뉴를 붙이고, 아니면 그대로 */
export function PcSection({ children }) {
  const { pathname, search } = useLocation()
  const sec = findSection(pathname, search)
  if (!sec) return children
  return <PcSideLayout side={sec.side} title={sec.title}><div className="pc-sec-body">{children}</div></PcSideLayout>
}
