# security-practice

스프링 시큐리티 복습 실습입니다. 작은 공지 API에 **로그인**(인증)과 **역할별 접근**(인가)을 직접 붙입니다.

| 브랜치 | 들어 있는 것 |
| --- | --- |
| `main` | 시작 코드. 회원·공지 엔티티, 공지 API, 실습용 계정은 있고 **시큐리티 코드만 비어 있습니다** |
| `answer` | 다섯 문제를 다 푼 코드. 커밋 하나가 문제 하나입니다 |

문제마다의 상황·힌트·확인 방법·정답 코드는 수업 교안의 「마무리 실습 — 공지 API에 로그인과 권한을 붙입니다」 페이지에 있습니다.

![다섯 문제가 채우는 자리](docs/00-problem-map.svg)

## 문제

| # | 상황 | 손댈 파일 |
| --- | --- | --- |
| 1 | 공지 목록조차 열리지 않습니다 | `config/SecurityConfig.java` |
| 2 | 시큐리티가 우리 회원 테이블을 모릅니다 | `security/MemberUserDetailsService.java` (새 파일) |
| 3 | 로그인할 API가 없습니다 | `controller/AuthController.java` (새 파일) · `SecurityConfig` |
| 4 | 로그인을 안 했는지, 권한이 없는지 구별되지 않습니다 | `security/` 처리기 두 개 (새 파일) · `SecurityConfig` |
| 5 | 로그아웃이 없고, 로그인 전 세션 번호가 그대로 쓰입니다 | `AuthController` · `SecurityConfig` |

## 다 만들면

| 기능 | 요청 | 로그인 안 함 | 일반 회원 | 관리자 |
| --- | --- | --- | --- | --- |
| 공지 목록 보기 | `GET /api/notices` | O | O | O |
| 내 정보 보기 | `GET /api/auth/me` | X (401) | O | O |
| 공지 쓰기 | `POST /api/notices` | X (401) | X (403) | O |
| 공지 지우기 | `DELETE /api/notices/{id}` | X (401) | X (403) | O |
| 로그인 · 로그아웃 | `POST /api/auth/login` · `POST /api/auth/logout` | O | O | O |

![규칙이 허락하지 않으면, 로그인했느냐로 401과 403이 갈립니다](docs/02-401-or-403.svg)

## 실행

PostgreSQL에 데이터베이스를 하나 만듭니다.

```sql
CREATE DATABASE security_practice;
```

접속 정보는 `src/main/resources/application.yml` 에 있습니다(사용자 `postgres`, 비밀번호 `postgres`). 본인 비밀번호가 다르면 `password` 줄을 고칩니다. 테이블은 앱을 켤 때마다 지우고 새로 만들고, 그때마다 아래 계정 둘과 공지 둘이 들어갑니다(`config/DataInitializer.java`).

| 계정 | 비밀번호 | 역할 |
| --- | --- | --- |
| `user@example.com` | `pass1234` | 일반 회원(USER) |
| `admin@example.com` | `admin1234` | 관리자(ADMIN) |

JDK 17이 필요합니다. 프로젝트 폴더에서 실행합니다.

```shell
./gradlew bootRun
```

Windows 명령 프롬프트에서는 `gradlew.bat bootRun`, PowerShell에서는 `.\gradlew.bat bootRun` 입니다. IntelliJ에서 `PracticeApplication` 을 실행해도 됩니다. 코드를 고친 뒤에는 앱을 껐다가 다시 띄웁니다.
