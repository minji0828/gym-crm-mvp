# 경량 헬스장 CRM 개발 계획

## 문서 목적
이 문서는 `prd`의 제품 목표를 실제 구현 단계로 나누어 설명하는 실행 계획서다.  
`spec`은 기능 정의, `tasks`는 체크리스트, `ADR`은 선택 근거를 담당한다.

## 참고한 레퍼런스
- `tobyilee/tobyreminder`: `plan/spec/tasks`를 분리해 단계별 구현을 관리하는 방식 차용
- `tobyilee/ccmonitor`: README에서 제품 개요, 동작 방식, 사용 흐름을 명확히 설명하는 방식 차용
- `tobyilee/toby-shorturl`: 저장소 링크는 받았지만 현재 세부 내용은 도구로 안정적으로 확인하지 못함

## 기술 스택

### Backend
- Spring Boot 4.0.x
- Java 25
- Gradle 9.x
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL

### Frontend
- React
- Vite
- shadcn 스타일 토큰 기반 UI
- 카드 + 모달 중심 운영 워크플로

### Infra
- Railway
- PostgreSQL 단일 인스턴스
- Shared DB + `tenant_id` 멀티테넌시

## Phase 1. 기반 구조 정리
- 프런트/백엔드 폴더 완전 분리
- 백엔드 BC 분리: `gym`, `staff`, `member`, `checkin`, `billing`, `pt`, `refund`, `auth`
- 프런트 레이어 분리: `app`, `shared`, `entities`, `features`, `widgets`
- ADR, PRD, 정책 문서 정리

## Phase 2. 인증과 멀티테넌시
- JWT 로그인
- Access Token 30분, Refresh Token 1일
- Refresh rotation
- 로그아웃 시 refresh revoke
- `tenantId` 클레임 기반 데이터 범위 고정

## Phase 3. 회원 운영 MVP
- 회원 등록, 목록, 상세
- 운영 메모 수정
- 체크인 입력과 차단 정책 적용
- 연체, 만료, 정지, 해지 상태 반영

## Phase 4. 결제, PT, 환불 운영
- 결제 기록 입력과 상태 추적
- PT 패키지 생성, 세션 기록, 잔여 횟수 차감
- 환불/해지 기록과 처리 이력 저장
- 역할별 액션 제한 반영

## Phase 5. 운영 대시보드 품질 향상
- 회원 검색, 상태 필터, 이력 패널 정리
- 알림 카드: 만료 예정, 연체, PT 잔여 부족
- 로그인 후 역할별 워크스페이스 노출
- 토스 계열의 카드형 운영 UI 마감

## Phase 6. 배포 준비
- Railway 환경 변수 정리
- CORS, API base URL, DB 접속 설정 점검
- 시드 데이터와 운영용 기본 계정 규칙 정리
- README, 실행 명령, 데모 로그인 흐름 정리

## Phase 7. 포트폴리오 강화
- 직원별 세션 관리
- 전체 기기 로그아웃
- 감사 로그 또는 활동 이력
- DB 마이그레이션 체계
- API 문서 공개

## 현재 우선순위
1. `plan/spec/tasks` 문서 체계 고정
2. Git 저장소 초기화와 원격 레포 연결
3. 배포용 README와 실행 절차 정리
4. 이후 기능은 `tasks/tasks.md` 기준으로 단위 작업 진행
