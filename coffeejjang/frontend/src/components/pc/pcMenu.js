// PC 상단 메뉴: 기존 사이트(coffeejjang.co.kr/2020home) 메뉴 구성을 그대로 옮김.
// 아직 없는 화면은 /ready/... (준비 중) 으로 연결해 두고, 화면을 만들면 주소만 바꾼다.
export const PC_MENU = [
  { label: '회사소개', to: '/ready/company', children: [
    { label: '대표자인사말', to: '/ready/company' },
    { label: '오시는 길', to: '/company/location' },
  ] },
  { label: '임대/판매', to: '/rental', children: [
    { label: '에소프레소머신 무상임대', to: '/rental' },
    { label: '임대관련문의', to: '/rental/apply' },
    { label: '대량구매문의', to: '/inquiries/new' },
  ] },
  { label: '쇼핑몰', to: '/products', children: [
    { label: '원두커피머신', to: '/rental' },
    { label: '대용량추출기', to: '/products?category=extractor' },
    { label: '원두커피', to: '/products?category=coffee', children: [
      { label: '원두커피(콩,티백)', to: '/products?category=coffee-bean' },
      { label: '박스구매', to: '/products?category=coffee-box' },
    ] },
    { label: '국산차', to: '/products?category=tea', children: [
      { label: '대용량,일회용', to: '/products?category=tea-bulk' },
    ] },
    { label: '기타상품', to: '/products?category=etc' },
  ] },
  { label: '커피이야기', to: '/story', children: [
    { label: '산지별 커피이야기', to: '/story', children: [
      { label: '남아메리카', to: '/story/america' },
      { label: '아프리카', to: '/story/africa' },
      { label: '아시아', to: '/story/asia' },
    ] },
    { label: '원두커피 마시면 좋은점', to: '/ready/story-benefit' },
  ] },
  { label: '설치사례', to: '/cases', children: [
    { label: '커피머신,추출기 설치사례', to: '/cases' },
    { label: '커피머신,추출기 설치사진', to: '/cases/photos', children: [
      { label: '원두커피머신 설치사진', to: '/cases/photos' },
      { label: '추출기커피언 설치사진', to: '/cases/photos/extractor' },
    ] },
  ] },
  { label: '고객게시판', to: '/inquiries', children: [
    { label: '1:1 문의게시판', to: '/inquiries' },
    { label: '전체상품평', to: '/ready/reviews' },
    { label: 'AS 문의', to: '/inquiries/new' },
  ] },
]

/** 준비 중 화면 제목 */
export const READY_TITLES = {
  company: '대표자인사말', 'story-benefit': '원두커피 마시면 좋은점', reviews: '전체상품평', login: '로그인', join: '회원가입',
}
