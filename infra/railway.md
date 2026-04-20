# Railway 배포 메모

## 대상 서비스
- 백엔드: Spring Boot API
- 프런트엔드: React 앱
- 데이터베이스: PostgreSQL

## 필요한 환경 변수 예시
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `SPRING_JPA_HIBERNATE_DDL_AUTO`
- `VITE_API_BASE_URL`

## 배포 순서
1. Railway 프로젝트 생성
2. PostgreSQL 서비스 생성
3. 백엔드 서비스 연결 및 환경 변수 주입
4. 프런트엔드 서비스 연결 및 API 주소 설정
5. 기본 헬스체크와 데이터 연결 확인

## 메모
Railway CLI는 설치되어 있다. 로그인 정보와 프로젝트 접근 권한이 있으면 실제 연결 작업을 진행할 수 있다.
