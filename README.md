# 경량 헬스장 CRM

독립 헬스장과 소형 피트니스 스튜디오를 위한 운영 CRM이다.  
회원 관리, 체크인, PT, 결제, 환불/해지, JWT 인증을 하나의 관리 화면으로 묶는 것을 목표로 한다.

## 현재 스택
- Backend: Spring Boot 4.0.x, Java 25, Gradle 9.x, PostgreSQL
- Frontend: React, Vite
- Auth: Spring Security, JWT Access/Refresh Token
- Deploy: Railway

## 현재 상태
- 멀티테넌시: Shared DB + `tenant_id`
- 인증: access 30분, refresh 1일, refresh rotation, logout revoke
- 운영 화면: 회원 목록, 회원 상세, 체크인, 결제, PT, 환불/해지

## 문서
- 제품 목표: [docs/prd.md](/mnt/c/users/alswl/desktop/iu/docs/prd.md)
- 실행 계획: [docs/plan.md](/mnt/c/users/alswl/desktop/iu/docs/plan.md)
- 기능 명세: [docs/spec.md](/mnt/c/users/alswl/desktop/iu/docs/spec.md)
- 작업 체크리스트: [tasks/tasks.md](/mnt/c/users/alswl/desktop/iu/tasks/tasks.md)
- 아키텍처 결정: [docs/adr/README.md](/mnt/c/users/alswl/desktop/iu/docs/adr/README.md)

## 로컬 실행

### Backend
```bash
./backend/gradlew -p backend test
```

### Frontend
```bash
cd frontend
npm run build
```

## 다음 우선순위
1. Git 저장소 초기화와 원격 GitHub 레포 연결
2. Railway 배포용 환경 변수/README 정리
3. 세션 목록, 전체 기기 로그아웃, 운영 알림 큐 고도화

