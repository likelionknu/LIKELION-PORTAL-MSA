# LIKELION-PORTAL-MSA

멋쟁이사자처럼 경북대 포털 서비스 (MSA 구성 중 하나)

## 레포 구성
| 레포 | 역할 |
|------|------|
| LIKELION-PORTAL-MSA | 포털 Spring Boot 서비스 (현재 레포) |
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

## 주요 설계 원칙
- `portal_user.auth_email`로 AuthService 참조 (FK 없음, 이벤트 기반 sync)
- `club_role`은 AuthService `auth_user.role`로 통합 — portal에 없음
- `portal_user_history`: 기수/파트 이력 (현재는 portal_user 본체)
- yml 파일 커밋 O / secret.yml 커밋 X (.gitignore 등록됨)

## 진행 현황
- [x] K8s 설정 (LIKELION-MSA에 portal 추가)
- [x] Entity / Repository 작성 (ERD 기반)
- [x] 프로젝트 세팅 (build.gradle, yml 등)
- [ ] Service / Controller 작성 예정
