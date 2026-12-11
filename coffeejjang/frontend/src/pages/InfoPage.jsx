import { SubHeader } from '../components/Header.jsx'

// 기존 사이트의 이미지 한 장짜리 안내 화면들 (커피이야기, 설치사진). 이미지: public/images/pages
const PAGES = {
  story: { title: '산지별 커피이야기', image: 'story-1.jpg' },
  'story/america': { title: '남아메리카', image: 'story-america-1.jpg' },
  'story/africa': { title: '아프리카', image: 'story-africa-1.jpg' },
  'story/asia': { title: '아시아', image: 'story-asia-1.jpg' },
  'cases/photos': { title: '원두커피머신 설치사진', image: 'cases-photo-machine-1.jpg' },
  'cases/photos/extractor': { title: '추출기커피언 설치사진', image: 'cases-photo-extractor-1.jpg' },
}

export default function InfoPage({ page }) {
  const p = PAGES[page]
  return (
    <>
      <SubHeader title={p.title} />
      <main>
        <img src={`/images/pages/${p.image}`} alt={p.title} className="guide-img" />
      </main>
    </>
  )
}

/** 오시는 길: 기존 사이트와 같은 구글 지도 + 주소 */
export function Location() {
  return (
    <>
      <SubHeader title="오시는 길" />
      <main className="location">
        <iframe
          title="(주)다솜코리아 위치 지도"
          src="https://www.google.com/maps/embed?pb=!1m18!1m12!1m3!1d3213.9498234225584!2d127.43621801563883!3d36.33776590129202!2m3!1f0!2f0!3f0!3m2!1i1024!2i768!4f13.1!3m3!1m2!1s0x356548efa96fa641%3A0x6cdbf5faf681be40!2z64yA7KCE6rSR7Jet7IucIOuPmeq1rCDqsIDslpHrj5kgMzA5LTE0OQ!5e0!3m2!1sko!2skr!4v1592542547594!5m2!1sko!2skr"
          loading="lazy" referrerPolicy="no-referrer-when-downgrade" allowFullScreen
        />
        <dl className="kv">
          <dt>주소</dt><dd>대전광역시 동구 가양동 309-149</dd>
          <dt>전화</dt><dd><a href="tel:07043350118">070-4335-0118</a></dd>
          <dt>팩스</dt><dd>042-625-9339</dd>
        </dl>
      </main>
    </>
  )
}
