import { Link } from 'react-router-dom'

// PC 푸터: 기존 사이트 그대로 (진갈색 링크 띠 + 더 진한 갈색 회사 정보)
export default function PcFooter() {
  return (
    <footer className="pc-only pc-footer">
      <div className="pc-foot-bar">
        <div className="pc-inner">
          <span className="family">패밀리 사이트</span>
          <Link to="/">홈으로</Link>
          <Link to="/ready/privacy" className="em">개인정보취급방침</Link>
          <Link to="/ready/no-email">이메일무단수집거부</Link>
          <button type="button" className="top" onClick={() => window.scrollTo({ top: 0, behavior: 'smooth' })}>TOP</button>
        </div>
      </div>
      <div className="pc-foot-info">
        <img src="/images/pc/bottom_logo.png" alt="(주)다솜코리아" />
        <p>
          · 상호 : <b>(주)다솜코리아</b> · 사업장주소 : 대전광역시 동구 가양동 309-149 · 대표자 : 이태희
          · 개인정보책임자 : 이상길 · 사업자번호 : 305-86-02061 · 통신판매신고 : 2011-대전동구-069
        </p>
        <p>· 전화 : 070-4335-0118 · FAX : 042-625-9339</p>
        <p className="copy">Copyright © {new Date().getFullYear()} DASOM KOREA. All rights reserved.</p>
      </div>
    </footer>
  )
}
