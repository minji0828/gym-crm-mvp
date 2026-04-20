# 기능 명세서

## 제품 정의
독립 헬스장과 소형 피트니스 스튜디오가 회원 운영, 체크인, PT, 결제, 환불/해지를 하나의 관리자 화면에서 처리하는 경량 CRM이다.

## 기술 스택

| 영역 | 선택 |
| --- | --- |
| Backend | Spring Boot 4.0.x, Java 25, Gradle 9.x, JPA, PostgreSQL |
| Security | Spring Security, JWT Access/Refresh Token |
| Frontend | React, Vite |
| UI | shadcn 스타일 토큰, 카드/모달 조합 |
| Infra | Railway |

## bounded context

### 1. gym
- 헬스장 기본 정보
- 멀티테넌시의 논리 단위

### 2. staff
- 직원 계정
- 역할: `OWNER`, `MANAGER`, `FRONT_DESK`, `TRAINER`

### 3. auth
- 로그인
- Access Token 30분
- Refresh Token 1일
- Refresh rotation
- 로그아웃 시 refresh revoke

### 4. member
- 회원 프로필
- 회원권 상태
- 운영 메모

### 5. checkin
- 체크인 이력
- 입장 차단 정책

### 6. billing
- 결제 기록
- `PAID`, `UNPAID`, `OVERDUE`

### 7. pt
- PT 패키지
- PT 세션
- 잔여 횟수 차감

### 8. refund
- 환불/해지 이력
- 처리자, 처리 시각, 사유 저장

## 핵심 엔터티
- 회원: 이름, 연락처, 비상 연락처, 이용권 종류, 상태, 시작일, 종료일, 메모
- 이용권 상태: `ACTIVE`, `FROZEN`, `EXPIRED`, `CANCELLED`
- 체크인: 회원, 체크인 시각, 처리 직원, 메모
- 결제 기록: 금액, 상태, 마감일, 처리 직원
- PT 패키지: 담당 트레이너, 총 횟수, 잔여 횟수, 만료일
- PT 세션: 수업일, 노트, 처리자
- 환불/해지 이력: 유형, 사유, 처리자, 처리 시각
- 리프레시 세션: `tenantId`, `email`, `tokenId`, 만료 시각, revoke 시각

## 핵심 업무 흐름

### 1. 로그인
- 직원은 헬스장을 선택하고 이메일/비밀번호로 로그인한다
- 서버는 access token과 refresh token을 함께 발급한다
- 프런트는 만료 시 refresh를 1회 시도하고 실패하면 로그아웃한다

### 2. 회원 검색 및 상세 조회
- 직원은 이름/연락처로 회원을 찾는다
- 상세 워크스페이스에서 메모, 체크인, 결제, PT, 환불/해지 이력을 본다

### 3. 현장 체크인
- 회원 상태와 최근 결제 상태를 확인한다
- `EXPIRED`, `CANCELLED`, `FROZEN`, `OVERDUE` 상태면 체크인을 막는다
- 허용 상태면 체크인을 저장하고 처리자를 남긴다

### 4. 결제 기록 입력
- 데스크 또는 매니저가 결제 상태를 저장한다
- 최신 결제 상태가 `OVERDUE`면 체크인이 차단된다

### 5. PT 운영
- 매니저/운영자는 PT 패키지를 생성한다
- 트레이너는 PT 세션을 기록한다
- 세션 저장 시 잔여 횟수가 1 감소한다

### 6. 환불 및 해지
- 매니저 이상만 처리 가능하다
- 해지 또는 환불 이력은 사유, 처리자, 처리 시각을 저장한다

### 7. 로그아웃
- 프런트는 refresh token으로 `/api/auth/logout` 호출
- 서버는 해당 refresh 세션을 revoke 처리
- revoke된 refresh token은 더 이상 재발급에 사용할 수 없다

## MVP 화면
- 로그인 화면
- 운영 대시보드
- 회원 목록 및 검색
- 회원 상세 워크스페이스
- 체크인 입력 모달
- 결제 입력 모달
- PT 관리 모달
- 환불/해지 처리 모달

## 권한 모델

| 역할 | 허용 |
| --- | --- |
| OWNER | 전체 접근 |
| MANAGER | 전체 접근 |
| FRONT_DESK | 회원 조회/등록, 체크인, 결제 입력, 메모 수정 |
| TRAINER | 회원 조회, 메모 수정, PT 조회, PT 세션 기록 |

## API 기준
- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`
- `GET /api/gyms/current`
- `GET /api/staff/current`
- `GET /api/members`
- `POST /api/members`
- `PATCH /api/members/{id}/memo`
- `POST /api/checkins`
- `POST /api/billing-records`
- `POST /api/pt/packages`
- `POST /api/pt/sessions`
- `GET /api/pt/sessions/member/{memberId}`
- `POST /api/refund-cancellations`

## 인수 기준
- 로그인 시 access token과 refresh token이 함께 발급되어야 한다
- access token 만료 시 refresh로 재발급이 가능해야 한다
- 로그아웃 후 같은 refresh token으로 재발급이 되면 안 된다
- refresh rotation 이후 이전 refresh token은 재사용할 수 없어야 한다
- 상태가 `CANCELLED`인 회원은 체크인할 수 없어야 한다
- `FROZEN` 상태 회원은 `EXPIRED`와 구분되어 보여야 한다
- `OVERDUE` 상태 회원은 체크인할 수 없어야 한다
- 정지 기간은 최대 1개월까지만 입력할 수 있어야 한다
- PT 세션 기록 직후 잔여 횟수가 즉시 반영되어야 한다
- 환불 및 해지 처리 내역은 처리자와 시각을 남겨야 한다
- 권한 없는 역할은 해당 액션 버튼이 숨겨지거나 차단되어야 한다
