# 구현 태스크

## 사용 규칙
- 백엔드 먼저 구현하고 프런트를 같은 인터페이스에 매핑한다
- 애매한 정책이나 화면 흐름은 바로 사용자에게 확인한다
- 완료한 항목만 `[x]`로 바꾼다

## Phase 1. 기반 구조

### 1-1. 저장소 구조
- [x] `backend/`, `frontend/`, `db/`, `infra/` 분리
- [x] `docs/adr/` 문서 체계 추가
- [x] `docs/prd.md`, `docs/spec.md`, `docs/policy.md` 정리

### 1-2. 백엔드 아키텍처
- [x] Spring Boot 4.0.x + Java 25 + Gradle 9.x 전환
- [x] BC 단위 패키지 분리
- [x] `presentation/application/domain/infrastructure` 계층 분리

### 1-3. 프런트 아키텍처
- [x] `app/shared/entities/features/widgets` 구조 정리
- [x] 카드/모달 중심 운영 UI 구조 정리

## Phase 2. 인증과 멀티테넌시

### 2-1. 멀티테넌시
- [x] Shared DB + `tenant_id` 전략 반영
- [x] `gym` BC 추가
- [x] `staff` BC 추가

### 2-2. JWT 인증
- [x] 로그인 API 구현
- [x] Access Token 30분 설정
- [x] Refresh Token 1일 설정
- [x] `tenantId`, `role`, `tokenType`, `jti` 클레임 반영
- [x] Spring Security Resource Server 연결

### 2-3. 세션 관리
- [x] refresh token rotation 구현
- [x] refresh token 서버 저장소 추가
- [x] 로그아웃 시 refresh revoke 구현
- [ ] 전체 기기 로그아웃
- [ ] 세션 목록 조회

## Phase 3. 회원 운영

### 3-1. 회원
- [x] 회원 등록 API
- [x] 회원 목록 조회 API
- [x] 회원 상세 조회 API
- [x] 회원 메모 수정 API

### 3-2. 체크인
- [x] 체크인 생성 API
- [x] 체크인 이력 조회 API
- [x] 만료/정지/해지/연체 체크인 차단

### 3-3. 프런트 회원 흐름
- [x] 회원 목록/검색 UI
- [x] 회원 상세 워크스페이스 UI
- [x] 메모 수정 모달
- [x] 체크인 입력 모달
- [ ] 회원 상세 이력 정렬/필터 고도화

## Phase 4. 결제, PT, 환불

### 4-1. 결제
- [x] 결제 기록 생성 API
- [x] 결제 이력 조회 API
- [x] 연체 상태 반영
- [x] 결제 입력 모달

### 4-2. PT
- [x] PT 패키지 생성 API
- [x] PT 세션 기록 API
- [x] 회원 기준 PT 세션 조회 API
- [x] PT 잔여 횟수 차감 규칙
- [x] PT 관리 모달

### 4-3. 환불/해지
- [x] 환불/해지 생성 API
- [x] 환불/해지 이력 조회 API
- [x] 환불/해지 입력 모달

## Phase 5. 권한과 운영 화면

### 5-1. 역할 제한
- [x] 백엔드 역할 가드 적용
- [x] 프런트 역할별 버튼 노출 차등 적용
- [x] `OWNER`, `MANAGER`, `FRONT_DESK`, `TRAINER` 기준 정리

### 5-2. 대시보드
- [x] 운영 지표 카드
- [x] 회원 워크스페이스 카드
- [x] 빠른 액션 카드
- [x] 로그인 후 현재 직원/헬스장 컨텍스트 표시
- [ ] 알림 큐 고도화

## Phase 6. 배포 준비

### 6-1. Railway
- [x] PostgreSQL + Railway 방향 문서화
- [x] CORS 기본 설정
- [ ] Railway 서비스별 환경 변수 문서화
- [ ] 배포용 README 정리

### 6-2. 실행 검증
- [x] `./backend/gradlew -p backend test`
- [x] `frontend npm run build`
- [ ] Railway 실제 배포 검증

## Phase 7. 문서와 운영

### 7-1. 문서
- [x] ADR 문서 작성
- [x] 기술 선택 요약 작성
- [x] `plan/spec/tasks` 문서 분리
- [ ] API 문서 공개

### 7-2. GitHub
- [ ] 로컬 Git 저장소 초기화
- [ ] 원격 GitHub 레포 생성
- [ ] 기본 브랜치/README/초기 커밋 정리
- [ ] 진행 방식: 작은 단위 커밋 + PR 기준으로 전환
