# 커피짱 (coffeejjang) — Spring Boot + React

커피 원두·재료 쇼핑몰과 커피머신 무상임대 상담을 하나로 묶은 웹 서비스입니다.
외주로 만든 Django 버전(`../store`)을 **Spring Boot REST API + React SPA** 구조로 다시 만들었습니다.

## 구조

```
coffeejjang/
├── backend/   Spring Boot 4 (Java 17, Gradle) — REST API, JPA, MySQL, Spring Security
└── frontend/  React 19 + Vite — 화면(SPA), React Router
```

```
[브라우저] ──> React (5173) ──/api 프록시──> Spring Boot (8081) ──> MySQL (Docker, 3308)
```

### backend 패키지 (도메인별)

기능(도메인) 단위로 묶어서, 한 기능을 고칠 때 한 패키지 안에서 끝나도록 했습니다.

```
com.coffeejjang
├── product/   상품·카테고리(2단)  Product, ProductImage, Category, ProductService, ProductController, dto/
├── machine/   임대 머신          Machine, MachineRepository, MachineController, dto/
├── order/     주문 (비회원 포함)   PurchaseOrder, OrderItem, OrderStatus, OrderService, OrderController, dto/
├── inquiry/   1:1 문의 게시판 (비밀글+댓글+첨부)  Inquiry, InquiryComment, InquiryAttachment, InquiryFileStorage, InquiryService, InquiryController, dto/
├── member/    회원·로그인 사용자 조회  Member, Role, MemberUserDetailsService
├── admin/     관리자 로그인 (세션)  AdminAuthController
├── home/      홈 화면 (상품+머신 조합)  HomeController, HomeDto
└── global/    공통
    ├── config/     보안(SecurityConfig), 초기 데이터(DataInitializer + seed/catalog.json), 관리자 계정 생성
    └── exception/  전역 예외 처리 → {"message": "..."} JSON
```

DB 설계와 설계 결정 이유는 [docs/기능정리_DB설계.md](docs/기능정리_DB설계.md) 참고.

- 조회만 하는 도메인(product, machine)은 Controller → Repository 로 바로 연결
- 저장 로직이 있는 도메인(order, inquiry)과 지연 로딩이 필요한 조회(product)는 Service 에서 `@Transactional` 처리
- `dto/` 는 요청/응답 객체 (record) + Bean Validation

### frontend 폴더

| 파일 | 역할 |
|---|---|
| `src/App.jsx` | URL ↔ 화면 연결 (라우팅) |
| `src/api.js` | 백엔드 API 호출 함수 모음, 금액 포맷(`won`) |
| `src/cart.jsx` | 장바구니 상태 (Context + localStorage) |
| `src/useFetch.js` | API 로딩/에러 공통 훅 |
| `src/components/` | 헤더, 하단 탭바, 상품 카드 |
| `src/pages/` | 홈, 상품목록, 상품상세, 주문/결제, 주문완료, 임대상담 |
| `src/wireframe.css` | 와이어프레임 스타일 (디자인 확정 후 교체) |

## API

| Method | URL | 설명 |
|---|---|---|
| GET | `/api/home` | 베스트 상품 + 임대 머신 |
| GET | `/api/categories` | 카테고리 트리 (대분류 → 소분류) |
| GET | `/api/products?category=coffee` | 상품 목록. 대분류를 주면 소분류 상품까지 포함 (생략 시 전체) |
| GET | `/api/products/{id}` | 상품 상세 |
| GET | `/api/machines` | 임대 머신 목록 |
| POST | `/api/orders` | 주문 생성 (비회원, 주문조회 비밀번호 포함) → 201 |
| POST | `/api/orders/lookup` | 비회원 주문조회 (주문번호 + 비밀번호). 비밀번호를 URL에 남기지 않으려고 POST |
| GET | `/api/inquiries?page=0` | 1:1 문의 목록 (비밀글: 제목·가린 작성자·상태만) |
| POST | `/api/inquiries` | 문의 작성 (multipart: `data` JSON + `files` 최대 5개, `type`: RENTAL / BULK / AS / PRODUCT) → 201 |
| POST | `/api/inquiries/{id}/view` | 글 비밀번호로 열람 (본문·첨부·댓글) |
| POST | `/api/inquiries/{id}/comments` | 손님 댓글 (multipart, 첨부 가능) |
| POST | `/api/inquiries/{id}/attachments/{attachmentId}` | 첨부파일 다운로드 (비밀번호 필요) |
| GET | `/api/csrf` | CSRF 쿠키(XSRF-TOKEN) 발급. POST/PATCH 는 `X-XSRF-TOKEN` 헤더 필요 |
| POST | `/api/admin/login` · `/api/admin/logout`, GET `/api/admin/me` | 관리자 로그인 (세션) |
| GET | `/api/admin/inquiries?status=RECEIVED` | 관리자 문의 목록 (이름·연락처 표시) |
| GET · PATCH | `/api/admin/inquiries/{id}` | 관리자 상세 / 상태·내부메모 변경 |
| POST | `/api/admin/inquiries/{id}/comments` | 관리자 답변 (첨부 가능, 답변완료로 변경) |
| GET | `/api/admin/summary` | 관리자 홈 요약 (답변대기·오늘 접수·상품/머신 수, 최근 문의) |
| GET · POST | `/api/admin/products` | 상품 전체(숨김 포함) / 등록 (multipart: `data` + `images`) |
| GET · PUT | `/api/admin/products/{id}` | 상품 조회 / 수정 (상세설명은 텍스트 → 서버가 이스케이프 HTML) |
| PATCH | `/api/admin/products/{id}/visible` | 숨김/노출 (삭제 대신) |
| POST · DELETE · PATCH | `/api/admin/products/{id}/images[/{imageId}[/main]]` | 이미지 추가 / 삭제 / 대표 지정 |
| GET · POST · PUT · PATCH | `/api/admin/machines[/{id}[/visible \| /image]]` | 임대머신 목록·등록·수정·숨김·이미지 교체 |
| GET | `/api/files/catalog/**` | 관리자가 올린 상품·머신 이미지 (공개) |

주문 요청 예시. 가격은 받지 않고 **서버가 DB 가격으로 계산**하고, 주문 시점의 상품명·가격을 **스냅샷**으로 저장합니다.

```json
POST /api/orders
{
  "items": [{ "productId": 4, "quantity": 2 }],
  "ordererName": "홍길동", "ordererPhone": "010-1234-5678",
  "receiverName": "홍길동", "receiverPhone": "010-1234-5678",
  "zipcode": "34600", "address": "대전광역시 동구 ...",
  "payMethod": "transfer", "guestPassword": "1234"
}
```

## 실행

**0. DB 먼저 띄우기** (로컬 개발도 Docker 의 MySQL 사용)

```powershell
Copy-Item .env.example .env   # 처음 한 번, 비밀번호 채우기
docker compose up -d mysql
```

- MySQL 은 `127.0.0.1:3308` 로만 열립니다 (3306·3307 은 이 PC의 다른 MySQL 이 사용 중).
- 백엔드는 실행할 때 프로젝트 루트의 `.env` 를 자동으로 읽습니다 (`spring.config.import`).

**1. backend** (Java 17)

```powershell
cd backend
.\gradlew.bat bootRun
```

- http://localhost:8081/api/home
- 관리자: http://localhost:5173/admin (계정은 `.env` 의 `ADMIN_ID` / `ADMIN_PASSWORD`, 첫 실행 때 자동 생성)
- 테스트(`gradlew test`)는 DB 없이 메모리 DB(H2, `test` 프로필)로 돌아갑니다.
- 8080은 이 PC의 Oracle이 쓰고 있어서 8081을 사용합니다.
- `JAVA_HOME` 오류가 나면 JDK 폴더를 가리키게 고쳐야 합니다 (예: `C:\Users\USER\.jdks\corretto-17.0.10`).

**2. frontend** (Node 22)

```powershell
cd frontend
npm install
npm run dev
```

- http://localhost:5173
- `/api` 요청은 Vite 프록시가 8081로 넘겨줍니다 (`vite.config.js`).

## Docker로 실행

Docker Desktop만 켜져 있으면 Java/Node/MySQL 설치 없이 한 번에 뜹니다.

처음 한 번만: `.env.example` 을 복사해서 `.env` 를 만들고 비밀번호를 채웁니다. (`.env` 는 Git에 올라가지 않음)

```powershell
Copy-Item .env.example .env
```

```powershell
docker compose up -d --build   # 빌드 + 실행 (처음엔 몇 분 걸림)
docker compose ps              # 상태 확인
docker compose logs -f backend # 백엔드 로그 보기 (Ctrl+C로 빠져나옴)
docker compose down            # 종료 (DB 데이터는 남음)
```

> ⚠️ `docker compose down -v` 처럼 `-v` 를 붙이면 **DB 데이터가 전부 삭제**됩니다.

- 접속: http://localhost:8088
- 구성: `frontend`(nginx, 8088→80) → `/api` 요청만 → `backend`(Spring Boot, 내부 8081) → `mysql`(MySQL 8.4, 내부 3306)
- 백엔드와 DB는 외부에 포트를 열지 않고, nginx를 통해서만 접근합니다.
- DB 데이터는 Docker 볼륨 `coffeejjang_mysql-data` 에 저장되어 컨테이너를 다시 만들어도 유지됩니다.
- 코드를 고친 뒤에는 `docker compose up -d --build` 로 다시 빌드합니다.

### 로컬 개발 vs Docker(운영)

| | 로컬 개발 (`gradlew bootRun`) | Docker (`docker compose`) |
|---|---|---|
| 설정 파일 | `application.properties` | + `application-prod.properties` (`SPRING_PROFILES_ACTIVE=prod`) |
| DB | MySQL (Docker, localhost:3308) | MySQL (컨테이너 내부) |
| 테이블 생성 | `update` | `update` (TODO: DB 설계 확정 후 Flyway + `validate`) |

MySQL 직접 접속:

```powershell
docker exec -it coffeejjang-db mysql -u coffeejjang -p coffeejjang
```

| 파일 | 역할 |
|---|---|
| `docker-compose.yml` | mysql, backend, frontend 컨테이너를 묶어서 실행 |
| `.env.example` | 필요한 설정값 목록 (복사해서 `.env` 로 사용) |
| `backend/Dockerfile` | Gradle로 jar 빌드 → JRE 이미지에서 실행 (멀티 스테이지) |
| `frontend/Dockerfile` | Node로 React 빌드 → nginx 이미지에서 정적 파일 제공 |
| `frontend/nginx.conf` | `/api` 백엔드 프록시 + React Router 새로고침 처리 |

## Django 버전과 비교

| Django | Spring Boot + React |
|---|---|
| `store/data.py` 더미 데이터 | 기존 사이트 수집 데이터(`seed/catalog.json`) → MySQL (`DataInitializer`) |
| `views.py` (HTML 렌더링) | `@RestController` (JSON 응답) |
| `templates/*.html` | `pages/*.jsx` |
| `_product_card.html`, `_header_sub.html` | `ProductCard.jsx`, `Header.jsx` |
| `|won` 템플릿 필터 | `won()` 함수 |
| 결제/임대 폼: 화면만 있음 | 실제 저장 + 입력값 검증 + 에러 메시지 |
| — | 장바구니, 바로구매, 주문완료 화면 |

## 다음 단계 (TODO)

- [ ] 디자인 시안 적용 (`wireframe.css` 교체)
- [ ] 회원/로그인 (Spring Security + JWT)
- [x] Docker Compose (frontend nginx + backend)
- [x] MySQL 전환 (compose에 DB 컨테이너 추가)
- [ ] DB 설계 확정 + Flyway 마이그레이션
- [ ] HTTPS, DB 자동 백업, 서버(Vultr) 배포
- [ ] GitHub Actions CI (빌드/테스트)
- [ ] AI 기능: 사용량·예산 기반 머신 추천, 상담 내용 요약 (LLM API, Python FastAPI 연동)
- [ ] API 테스트 코드 (MockMvc)
