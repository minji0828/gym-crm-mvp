# 백엔드

## 개요
이 디렉터리는 Spring Boot 기반 API 서버 전용이다. MVP 단계에서는 모듈형 모놀리스를 유지하되, BC와 계층 경계를 분명히 나눈다.

## 현재 포함 내용
- `build.gradle`
- `settings.gradle`
- `gradle.properties`
- `src/main/java`
- `src/main/resources`
- `src/test/java`

## 빌드 기준
- `Spring Boot 4.0.5`
- `Gradle 9.x`
- `Java 25 toolchain`

현재 로컬 환경은 아직 `Java 17`이므로, 실제 빌드와 테스트를 돌리려면 `JDK 25` 또는 Gradle toolchain 자동 다운로드가 가능한 환경이 필요하다.

## 패키지 원칙
- 공통: `com.gymcrm.api.common`
- 회원 BC: `com.gymcrm.api.member`
- 체크인 BC: `com.gymcrm.api.checkin`
- PT BC: `com.gymcrm.api.pt`
- 결제 BC: `com.gymcrm.api.billing`
- 환불/해지 BC: `com.gymcrm.api.refund`

각 BC 내부는 아래 계층으로 분리한다.
- `presentation`: 컨트롤러, 요청/응답 DTO
- `application`: 유스케이스, 서비스, 트랜잭션 경계
- `domain`: 엔터티, 값 객체, 도메인 규칙
- `infrastructure`: JPA 구현, 외부 시스템 연동

## 다음 작업
- BC별 패키지에 엔터티와 유스케이스 추가
- 회원 조회, 체크인, 환불/해지 API 작성
- Railway PostgreSQL 연결값 반영
