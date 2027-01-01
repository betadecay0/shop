# 커피짱 리뉴얼 — 기능 정리 & DB 설계 (초안)

기존 사이트 http://coffeejjang.co.kr (2020home) 를 둘러보고 정리한 내용.
(2026-12-01 기준, 기존 사이트 화면 기준이라 클라이언트 확인 필요한 부분은 ❓ 표시)

---

## 1. 기존 사이트 메뉴 구조

| 대메뉴 | 하위 메뉴 | 종류 |
|---|---|---|
| 회사소개 | 대표자 인사말, 오시는 길 | 정적 페이지 |
| 임대/판매 | 에스프레소머신 무상임대 (안내) | 정적 페이지 |
| | 임대관련문의, 대량구매문의 | **문의 폼** |
| 쇼핑몰 | 원두커피머신 | 상품 (가격 0원 = 상담 상품) |
| | 대용량추출기 | 상품 |
| | 원두커피 > 원두커피(콩,티백), 박스구매 | 상품 (2단 카테고리) |
| | 국산차 > 대용량·일회용 | 상품 |
| | 기타상품 | 상품 |
| 커피이야기 | 산지별(남아메리카/아프리카/아시아), 원두커피 좋은점 | 정적 페이지 |
| 설치사례 | 커피머신·추출기 설치사례 | **게시판 (사진+글)** |
| | 설치사진 (원두커피머신 / 추출기) | 정적 페이지 (사진) |
| 고객게시판 | 전체상품평 | **리뷰** |
| | A/S 문의 | **문의 폼** |
| 상단 | 로그인, 회원가입, 장바구니, 주문확인(비회원 포함), 비밀번호 찾기, 통합검색 | 회원/주문 |

### 확인된 세부 사항
- **상품 상세**: 상품명, 부제(예: `100 Tbag`), 상품코드(예: `tbag02`), 짧은 설명, 판매가, 주문수량, 장바구니/바로구매, 상세설명(HTML), 배송안내, 상품문의, 상품평(구매자만 작성)
- **머신은 가격 0원** → 바로 구매가 아니라 "상담/임대 문의" 상품
- **문의 폼 (임대/대량구매/AS 공통)**: 개인정보수집 동의, 이름, 메일, 연락처, 내용
- **회원가입**: 이용약관 + 개인정보취급방침 동의 후 가입
- **주문확인**: 비회원도 주문 조회 가능 ❓ (비회원 주문 허용 여부 확인)
- **푸터**: 사업자 정보, 에스크로 가맹 확인 (→ 결제 PG 사용 중)

---

## 2. 만들 기능 목록

### 손님 화면
| 기능 | 지금 상태 | 할 일 |
|---|---|---|
| 홈 (베스트상품, 설치사례 미리보기) | ✅ 있음 (설치사례 없음) | 설치사례 영역 추가 |
| 상품 목록 (2단 카테고리) | ✅ 1단만 | 2단 카테고리 |
| 상품 상세 (이미지, 상세설명, 배송안내) | ✅ 기본만 | 이미지, 상세 HTML, 문의/리뷰 탭 |
| 상담 상품 (0원 머신) → 문의로 연결 | ❌ | 구매 버튼 대신 "임대/구매 상담" |
| 장바구니 | ✅ (브라우저 저장) | 유지 |
| 주문/결제 | ✅ (가짜 결제) | 배송지 입력, **PG 결제 연동** |
| 주문 조회 (회원/비회원) | ❌ | 추가 |
| 회원가입/로그인/비번찾기 | ❌ | 추가 |
| 문의 (임대/대량구매/AS/상품문의) | ✅ 임대만 | 하나의 문의 기능으로 통합 |
| 상품평 (구매자만) | ❌ | 추가 |
| 설치사례 게시판 | ❌ | 추가 |
| 회사소개/오시는길/무상임대안내/커피이야기 | ❌ | 정적 페이지 (프론트에 바로 작성) |

### 관리자 화면
| 기능 | 내용 |
|---|---|
| 상품 관리 | 등록/수정/삭제, 이미지 업로드, 노출 여부, 베스트 지정, 순서 |
| 카테고리 관리 | 추가/수정/순서 ❓ (자주 안 바뀌면 고정으로) |
| 주문 관리 | 목록/상세, 상태 변경 (결제완료→배송준비→배송중→완료/취소), 송장번호 |
| 문의 관리 | 임대/대량구매/AS/상품문의 목록, 처리상태, 답변 메모 |
| 설치사례 관리 | 글+사진 등록/수정/삭제 |
| 리뷰 관리 | 목록, 숨김/삭제 |
| 회원 관리 | 목록 조회 ❓ |

---

## 3. DB 설계 (1차 확정)

> 역할 분담: **설계 결정은 내가**, 자료 조사·그림·코드 변환·검토는 Claude가.

### 설계 결정 기록 (면접용)
| # | 결정 | 이유 | 고민했던 다른 방법 |
|---|---|---|---|
| ① | 커피머신은 **별도 테이블**(`machine`) | 머신은 임대만 하고 판매하지 않음 → 가격·장바구니·주문이 필요 없음. 판매하는 대용량추출기는 상품(`product`)으로 관리 | 기존 사이트처럼 0원 상품으로 상품 테이블에 섞기 |
| ② | 문의는 **테이블 하나 + 종류 컬럼**(`inquiry.type`) | 임대/대량구매/AS/상품문의의 입력 항목이 같아서 분리할 이유가 없음. 관리자도 한 화면에서 처리 | 종류별 테이블 4개 |
| ③ | 카테고리는 **테이블 하나 + 부모 카테고리 참조**(`category.parent_id`, 자기참조) | 대분류/소분류를 한 테이블로 표현. 소분류 없는 대분류(기타상품)도 자연스럽고 3단이 생겨도 구조 변경 없음 | 대분류·소분류 테이블 분리 |
| ④ | **비회원 주문 허용** (`orders.member_id` NULL 허용 + 조회용 비밀번호) | 기존 사이트에서 비회원 주문확인을 쓰고 있음 | 회원만 주문 |
| ⑤ | 주문상품에 **상품명·가격 스냅샷 저장** (`order_item.product_name`, `unit_price`) | 가격이 바뀌거나 상품이 삭제돼도 주문 내역·환불 금액·매출 정산이 정확해야 함 | 상품 테이블만 참조 |
| ⑥ | 결제는 1차에서 **기존 사이트 상품 페이지로 이동** | 클라이언트 요청. 결제 금액은 결제하는 쪽 서버가 자기 DB로 계산해야 함 (화면에서 가격을 넘기면 위변조 가능) | 우리 사이트에서 기존 사이트로 가격을 넘기기 (보안상 불가) |
| ⑦ | 상담은 실시간 채팅 대신 **1:1 문의 게시판 (글 + 댓글)** | 실시간 응답할 인력이 없음. 게시판은 답변이 늦어도 기록이 남음 | WebSocket 채팅, 네이버 톡톡 |
| ⑧ | 문의글(`inquiry`) 1 : N 댓글(`inquiry_comment`), 댓글이 `inquiry_id` FK로 부모 참조 | 손님·관리자가 여러 번 주고받을 수 있게 | 답변 1개 컬럼 |
| ⑨ | 첨부파일(`inquiry_attachment`)에 `inquiry_id` 필수 + `comment_id` 선택 | 본문/댓글 양쪽에 파일을 붙일 수 있음. 문의 상세에서 댓글 테이블을 거치지 않고 글 단위로 한 번에 조회하려고 **의도적 반정규화**. 정합성은 코드에서 댓글의 부모 글 id를 자동으로 넣어 보장 | inquiry_id/comment_id 중 하나만 채우기(완전 정규화), 테이블 2개로 분리 |
| ⑩ | 문의는 **전부 비밀글**, 비회원은 **글 비밀번호(BCrypt)**로 조회 | 연락처·상호 등 개인정보 포함. 기존 사이트 입력 항목 + 비밀번호만 추가 | 공개글, 작성자 선택 |
| ⑪ | 관리자 로그인은 **세션 방식** (Spring Security) | 프론트·백엔드가 nginx 뒤 같은 주소라 쿠키 세션이 가장 단순. 로그아웃·만료를 서버가 바로 통제. 쿠키 인증이라 CSRF 토큰(XSRF-TOKEN) 적용 | JWT (서버 여러 대/앱일 때 유리, 만료·재발급 처리 필요) |
| ⑫ | 첫 관리자 계정은 **.env(ADMIN_ID / ADMIN_PASSWORD)로 서버 시작 시 생성** | 비밀번호가 코드·Git 에 남지 않음. 이미 있으면 건드리지 않음 | 회원가입 후 DB에서 role 직접 변경 |
| ⑬ | 상품코드(`product.code`)는 **유일값(unique)이 아님**, 기존 사이트 URL(`legacy_url`) 저장 | 기존 사이트 데이터에 같은 코드를 쓰는 상품이 있음(tbag02, box03 등). 상품 식별은 id 로 하고, 코드는 표시용. 결제는 legacy_url 로 기존 사이트 이동(⑥) | 코드 unique + 중복 시 접미사 붙이기 |
| ⑭ | 관리자가 올리는 상품·머신 이미지는 **서버 디스크**(uploads/catalog, Docker 볼륨), `/api/files/catalog/**` 로 공개 | 무료, 지금 구조 그대로. 파일명 UUID 라 캐시 길게. 비공개인 문의 첨부와 폴더·접근 방식 분리 | S3/R2 같은 클라우드 저장소 (서버 이전이 쉬우나 가입·키·비용) |
| ⑮ | 상품·머신 **삭제 대신 숨김**(`visible=false`, soft delete) | 문의·주문이 상품을 참조하고 있어도 안전, 실수해도 되살릴 수 있음 | 완전 삭제 (연결된 데이터 처리 필요) |
| ⑯ | CI/CD: GitHub Actions. push·PR 마다 백엔드 테스트·빌드 + 프론트 빌드, main 통과 시 **SSH 로 서버에서 git pull → docker compose up --build** | 서버 1대·소규모라 설정이 가장 단순. 테스트는 H2 프로필이라 CI 에 DB 불필요. 배포 전용 SSH 키, 배포 동시 실행 방지, 배포 후 헬스체크 | Actions 에서 이미지 빌드 → GHCR → 서버는 pull 만 (서버 부담↓, 설정↑) |
| ⑰ | 백엔드는 **Spring Boot 유지** (2027-01-01, Node.js·Django 전환 검토 후) | NestJS 로 설치사례 API 를 옮겨 보니 구조가 Spring 과 거의 같아 다시 만드는 이득이 작음. 기존 강점인 Java 를 깊게 파고, 새로 배우는 시간은 React 화면에 씀 | NestJS 전환 (`feature/node-backend` 에 시험 코드 보관), Django (관리자 화면 기본 제공) |
| ⑱ | **단순 조회·등록은 Service 없이 Controller 에서 바로 처리**, 여러 테이블을 바꾸거나 규칙이 있으면 Service 로 분리 | 전달만 하는 층을 줄여 코드가 짧고 읽기 쉬움. 배너·설치사례·머신은 Controller, 주문·문의는 Service | 모든 기능에 Service 를 두기 |

### ERD (1차 범위)

```mermaid
erDiagram
    MEMBER ||--o{ ORDERS : "주문 (비회원이면 NULL)"
    MEMBER ||--o{ INQUIRY : "문의 (비회원이면 NULL)"
    CATEGORY ||--o{ CATEGORY : "하위 카테고리"
    CATEGORY ||--o{ PRODUCT : "분류"
    PRODUCT ||--o{ PRODUCT_IMAGE : "이미지"
    PRODUCT ||--o{ ORDER_ITEM : "주문됨"
    PRODUCT ||--o{ INQUIRY : "상품문의"
    MACHINE ||--o{ INQUIRY : "임대문의"
    INQUIRY ||--o{ INQUIRY_COMMENT : "댓글"
    INQUIRY ||--o{ INQUIRY_ATTACHMENT : "첨부 (본문+댓글 전체)"
    INQUIRY_COMMENT ||--o{ INQUIRY_ATTACHMENT : "댓글 첨부"
    ORDERS ||--|{ ORDER_ITEM : "포함"

    MEMBER {
        bigint id PK
        varchar login_id UK
        varchar password "BCrypt 해시"
        varchar name
        varchar phone
        varchar email
        varchar role "USER / ADMIN"
        datetime created_at
    }
    CATEGORY {
        bigint id PK
        bigint parent_id FK "NULL = 대분류"
        varchar code UK "URL용 예: coffee-bean"
        varchar name
        int sort_order
        boolean visible
    }
    PRODUCT {
        bigint id PK
        bigint category_id FK
        varchar code "기존 상품코드 (중복 있음)"
        varchar name
        varchar subtitle "예: 100 Tbag"
        varchar summary
        int price
        text detail_html
        boolean visible
        boolean best
        int sort_order
        varchar legacy_url "기존 사이트 상품 주소 (구매 이동)"
        datetime created_at
        datetime updated_at
    }
    PRODUCT_IMAGE {
        bigint id PK
        bigint product_id FK
        varchar url
        int sort_order "0 = 대표"
    }
    MACHINE {
        bigint id PK
        varchar name
        varchar summary
        varchar image_url
        text detail_html
        boolean visible
        int sort_order
    }
    ORDERS {
        bigint id PK
        varchar order_no UK
        bigint member_id FK "NULL = 비회원"
        varchar guest_password "BCrypt 해시"
        varchar orderer_name
        varchar orderer_phone
        varchar orderer_email
        varchar receiver_name
        varchar receiver_phone
        varchar zipcode
        varchar address
        varchar address_detail
        varchar memo
        varchar pay_method
        int items_amount
        int shipping_fee
        int total_amount
        varchar status "ORDERED/PAID/PREPARING/SHIPPING/DONE/CANCELLED"
        varchar tracking_no
        datetime created_at
    }
    ORDER_ITEM {
        bigint id PK
        bigint order_id FK
        bigint product_id FK "상품 삭제 시 NULL"
        varchar product_name "스냅샷"
        int unit_price "스냅샷"
        int quantity
        varchar option_text
        int amount
    }
    INQUIRY {
        bigint id PK
        varchar type "RENTAL/BULK/AS/PRODUCT"
        bigint member_id FK
        bigint machine_id FK "임대문의일 때"
        bigint product_id FK "상품문의일 때"
        varchar title
        varchar password "비회원 글 비밀번호 (BCrypt)"
        varchar name
        varchar phone
        varchar email
        varchar company "상호/기관명"
        varchar region
        varchar daily_cups
        text content
        boolean privacy_agreed
        varchar status "RECEIVED/IN_PROGRESS/DONE"
        text admin_memo "관리자 내부 메모"
        datetime created_at
    }
    INQUIRY_COMMENT {
        bigint id PK
        bigint inquiry_id FK
        varchar writer_type "GUEST / ADMIN"
        varchar writer_name
        text content
        datetime created_at
    }
    INQUIRY_ATTACHMENT {
        bigint id PK
        bigint inquiry_id FK "필수 (반정규화)"
        bigint comment_id FK "본문 첨부면 NULL"
        varchar original_name
        varchar stored_name "서버 저장 파일명 (UUID)"
        varchar content_type
        bigint size
        datetime created_at
    }
```

### 2차 이후 추가 예정
- `PAYMENT` (PG 결제 이력), `REVIEW` (구매자 리뷰 → `order_item` 참조), `POST`/`POST_IMAGE` (설치사례)
- 회원 배송지(주소) 저장

## 4. 클라이언트에게 확인할 것 ❓

### 데이터 수집 중 발견 (2026-12-01)
- 기존 사이트 상품코드 중복: `tbag02`, `tbag01`, `box03`, `box04`, `machine02` 가 서로 다른 상품에 쓰임
- 박스구매 상품 설명에 "실제 판매가는 195,000원" 인데 판매가는 175,000원 (box05·box06 등) → 어느 쪽이 맞는지
- 원두커피머신 DSK-C10-FA, DSK-F04 는 "단종" 표기 → 숨김 처리함

1. 비회원 주문 허용? (기존 사이트에 "주문확인"이 있어서 허용 중으로 보임)
2. 결제 수단: 카드 / 계좌이체 / 무통장입금(가상계좌) 중 무엇? 기존 PG사 계약 유지?
3. 배송비 정책: 무료? 금액 이상 무료? 박스구매는?
4. 상품 옵션: 원두 분쇄(홀빈/에스프레소/드립) 선택이 필요한가? (기존 사이트엔 없음)
5. 재고 관리 필요?
6. 기존 회원/주문 데이터 이전 필요? (필요하면 기존 DB 덤프 받아야 함)
7. 정적 페이지(회사소개, 커피이야기 등) 내용 수정 주기 → 자주 바뀌면 관리자에서 수정 가능하게
8. 도메인 coffeejjang.co.kr 그대로 사용? (DNS 변경 권한 누구에게?)

---

## 5. 개발 순서 (제안)
1. DB 설계 확정 (3번 STEP 1~4 + 클라이언트 확인)
2. 설계에 맞춰 엔티티/테이블 재구성 (Claude가 코드 변환)
3. 회원가입/로그인 (Spring Security) + 관리자 권한
4. 관리자: 상품·이미지 관리 → 주문 관리 → 문의 관리 → 설치사례
5. 손님: 상품 상세 보강, 주문(배송지), 주문조회, 리뷰, 설치사례, 정적 페이지
6. PG 결제 연동
7. 디자인 적용
8. 서버 배포 (Vultr) + 도메인 + HTTPS + 백업
