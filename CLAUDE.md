# LIKELION-PORTAL-MSA

멋쟁이사자처럼 강남대 포털 서비스 (MSA 구성 중 하나)

## 레포 구성
| 레포 | 역할 |
|------|------|
| LIKELION-PORTAL-MSA | 포털 Spring Boot 서비스 (현재 레포) |
| LIKELION-AUTH-MSA | 인증 서비스 — 유저 정보 source of truth |
| LIKELION-MSA | K8s 설정 전용 (portal-service 포함) |
| LIKELION-APPLY-MSA | 지원 서비스 (참고용) |

## 기술 스택
- Kotlin + Spring Boot 3.5.9 / Java 21
- MariaDB / Redis / Spring Security + JWT
- Spring Cloud OpenFeign (서비스 간 통신)
- K8s 배포, 이미지: `ghcr.io/likelionknu/msa-likelion-portal:latest`

## 패키지 구조
`com.likelionknu.portal.{도메인}.data.{entity|enums|repository}`
- 도메인: user, notice, project, schedule, document, notification, setting
- `common/config` — SecurityConfig, SwaggerConfig
- `common/exception` — PortalException, GlobalExceptionHandler
- `common/response` — ApiResponse (`{ success, message, data }`)
- `client` — AuthFeignClient (auth-service 호출)

## 주요 설계 원칙
- `portal_user.auth_email`로 AuthService 참조 (FK 없음, 이벤트 기반 sync)
- `club_role`은 AuthService `auth_user.role`로 통합 — portal에 없음
- `portal_user_history`: 기수/파트 이력 (현재는 portal_user 본체)
- `userRole`은 portal DB에 없음 — AuthService Feign(`/auth/v1/users`) 응답에서 가져옴
- JWT 검증은 Traefik이 담당, 포털은 `X-User-Email` 헤더만 읽음
- 공통 응답: `ApiResponse<T>` — `{ success, message, data }`
- Swagger: `http://localhost:8084/swagger-ui/index.html`
- yml 파일 커밋 O / secret.yml 커밋 X (.gitignore 등록됨)

## 개발 프로세스
1. 이슈 생성
2. 이슈 기반 브랜치 생성 (`feat/#이슈번호`)
3. 개발 완료 후 PR 생성
4. 코드 리뷰 및 승인 (2명) 후 merge

## 커밋 규칙
- `feat`: 새 기능 추가
- `fix`: 버그 수정
- `refactor`: 코드 리팩토링
- `chore`: 작은 수정

## 진행 현황
- [x] K8s 설정 (LIKELION-MSA에 portal 추가)
- [x] Entity / Repository 작성 (ERD 기반)
- [x] 프로젝트 세팅 (build.gradle, yml 등)
- [x] `GET /v1/users` — 내 정보 조회 (portal DB + auth Feign 조합)
- [ ] 나머지 Service / Controller 작성 예정
