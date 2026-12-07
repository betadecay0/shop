# ☕ 커피짱 (coffeejjang) — 원두·커피머신 쇼핑몰 리뉴얼

[![CI/CD](https://github.com/betadecay0/shop/actions/workflows/ci-cd.yml/badge.svg)](https://github.com/betadecay0/shop/actions/workflows/ci-cd.yml)

원두커피·국산차 도매와 **에스프레소머신 무상임대**를 하는 업체의 쇼핑몰을 리뉴얼한 외주 프로젝트입니다.
오래된 PHP 사이트(frameset, 비밀번호 없는 문의 폼)를 **Spring Boot REST API + React SPA + Docker** 구조로 다시 만들었습니다.

> 실제 코드는 [`coffeejjang/`](coffeejjang/) 폴더에 있습니다. 실행 방법·API 목록은 [coffeejjang/README.md](coffeejjang/README.md)

## 주요 기능

**손님**
- 2단 카테고리 쇼핑몰 (기존 사이트 상품 21개·이미지 이관)
- 무상임대 안내 + 임대 상담 신청
- **1:1 문의 게시판** — 전부 비밀글, 비회원은 글 비밀번호로 열람, 댓글로 주고받기, 이미지·PDF 첨부
- 모바일 전화상담(`tel:`)

**관리자** (`/admin`)
- 세션 로그인 (Spring Security, CSRF 방어)
- 대시보드: 답변대기·오늘 접수·상품/머신 현황
- 문의 답변(첨부)·상태 변경·내부 메모
- 상품 등록/수정/숨김, 이미지 업로드·대표 지정 / 임대머신 관리

## 기술 스택

| 영역 | 사용 기술 |
|---|---|
| Backend | Java 17, Spring Boot 4, Spring Data JPA, Spring Security, Bean Validation, Gradle |
| Frontend | React 19, React Router, Vite |
| DB | MySQL 8.4 (테스트: H2) |
| Infra | Docker Compose (nginx + Spring Boot + MySQL), AWS Lightsail, GitHub Actions CI/CD |

## 구조

```
브라우저 ──> nginx ─┬─ React 정적 파일
                    └─ /api ──> Spring Boot ──> MySQL
                                   └─ uploads/ (상품 이미지·문의 첨부)
```

백엔드는 **도메인별 패키지**(`product`, `machine`, `inquiry`, `order`, `admin`, `global`)로 나눴습니다.

## 설계하면서 고민한 것

모든 결정과 이유는 [설계 결정 기록](coffeejjang/docs/기능정리_DB설계.md)에 정리했습니다. 몇 가지만:

- **임대 머신을 상품과 분리** — 판매하지 않는 머신에 가격·주문이 붙지 않도록
- **문의 4종(임대/대량구매/AS/상품)을 테이블 하나 + 종류 컬럼으로** — 입력 항목이 같고, 관리자가 한 곳에서 처리
- **첨부파일에 `inquiry_id` 를 반정규화** — 본문·댓글 첨부를 문의 단위로 한 번에 조회, 정합성은 엔티티에서 보장
- **주문상품에 상품명·가격 스냅샷 저장** — 가격이 바뀌어도 주문 내역·환불 금액 유지
- **결제 금액은 서버가 DB 가격으로 계산** — 화면에서 넘어온 금액을 믿지 않음
- **삭제 대신 숨김(soft delete)**, **세션 로그인 + CSRF**, **비밀번호는 BCrypt**

## 폴더

| 경로 | 내용 |
|---|---|
| `coffeejjang/` | **현재 버전** (Spring Boot + React + Docker) |
| `coffeejjang/docs/` | 기능 정리, ERD, 설계 결정 기록 |
| `config/`, `store/`, `manage.py` | 초기 와이어프레임 프로토타입 (Django) |
