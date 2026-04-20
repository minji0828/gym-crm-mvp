# 기술 아키텍처 개요

## 문서 위치
- 핵심 기술 결정과 선택 이유는 [ADR 인덱스](/mnt/c/users/alswl/desktop/iu/docs/adr/README.md)와 [기술 선택 요약](/mnt/c/users/alswl/desktop/iu/docs/tech-decisions.md)에서 관리한다.
- 이 문서는 현재 구조를 빠르게 설명하는 요약본으로 유지한다.

## 전체 구성
- `backend/`: Spring Boot API 서버
- `frontend/`: React 기반 관리자 화면
- `db/`: PostgreSQL 스키마 및 초기 데이터
- `infra/`: Railway 배포 관련 설정

## 백엔드 방향
- Spring Boot 4.0 계열을 기준으로 REST API를 제공한다
- 빌드 도구는 Gradle 9.x, Java 기준은 25 toolchain으로 고정한다
- MVP 단계에서는 모듈형 모놀리스를 유지하되, BC 간 경계를 코드 구조에서 분명히 나눈다
- 주요 BC는 회원, 체크인, PT, 결제, 환불/해지로 나눈다
- 패키지는 기술 레이어 기준이 아니라 도메인 단위로 나누고, 각 도메인 내부에서 계층을 분리한다
- 각 BC 내부 계층은 `presentation`, `application`, `domain`, `infrastructure`를 기본으로 둔다
- BC 간 직접 엔터티 참조는 피하고, 필요한 경우 식별자나 전용 조회 모델로 연결한다
- 멀티테넌시는 물리 DB 하나를 유지하되 `tenant_id` 컬럼으로 논리 분리한다
- 현재 tenant는 JWT의 `tenantId` 클레임을 기준으로 식별하고, 모든 조회/저장은 현재 tenant 범위로 제한한다
- 인증은 Spring Security + JWT를 사용하고, access token 30분, refresh token 1일, logout revoke 전략을 적용한다

## 프런트엔드 방향
- React SPA로 시작하고, 운영 화면 중심으로 빠른 입력 흐름을 우선한다
- 주요 화면은 대시보드, 회원 목록, 회원 상세, 체크인, PT 관리, 환불/해지다
- 검색과 상태 배지는 데스크 사용 속도를 우선해 설계한다
- 프런트 구조는 `app / shared / entities / features / widgets` 기준으로 나눈다
- 공통 API 클라이언트와 tenant 상태는 `shared`, 도메인 표시 모델은 `entities`, 사용자 액션은 `features`, 화면 조합은 `widgets`에서 관리한다

## 데이터베이스 방향
- PostgreSQL 단일 데이터베이스를 사용한다
- 핵심 테이블은 `members`, `memberships`, `checkins`, `pt_packages`, `pt_sessions`, `billing_records`, `refund_cancellations`다
- 모든 변경 이력에는 생성 시각과 처리자 정보를 남긴다
- 모든 업무 테이블은 `tenant_id`를 포함해 헬스장 단위 논리 분리를 유지한다

## 백엔드 패키지 원칙
- 공통 모듈은 `com.gymcrm.api.common` 아래에 둔다
- BC는 `com.gymcrm.api.member`, `checkin`, `pt`, `billing`, `refund`처럼 분리한다
- 예시 구조:
  `com.gymcrm.api.member.presentation`
  `com.gymcrm.api.member.application`
  `com.gymcrm.api.member.domain`
  `com.gymcrm.api.member.infrastructure`
- 컨트롤러는 `presentation`, 유스케이스 서비스는 `application`, 핵심 규칙은 `domain`, JPA 구현과 외부 연동은 `infrastructure`에 둔다

## 배포 방향
- 백엔드, 프런트엔드, PostgreSQL을 Railway에서 관리한다
- 환경 변수는 Railway 프로젝트 변수로 주입한다
- MVP 단계에서는 단일 프로덕션 환경부터 구성한다
