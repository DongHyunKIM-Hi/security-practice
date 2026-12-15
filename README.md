# security-practice

스프링 시큐리티로 **로그인**(인증)과 **역할별 접근**(인가)만 붙인 작은 공지 API입니다. 설치 없이 앱 안에서 도는 메모리 DB(H2)를 쓰므로, JDK 17만 있으면 바로 띄울 수 있습니다.

**인증**은 요청한 사람이 누구인지 확인하는 일이고, **인가**는 그 사람이 이 요청을 해도 되는지 판단하는 일입니다. 인증으로 확인한 사람과 그 사람의 권한을 묶어 이 문서에서는 **신원**이라고 부릅니다. 시큐리티는 신원을 `SecurityContext` 에 담아 다룹니다.

클래스 이름과 로그인 흐름은 〈보안은 직접 만들지 않습니다〉에서 다룬 것과 같습니다. 다만 회원 번호를 꺼내 쓸 곳이 없어 `MemberUserDetails` 는 만들지 않고, 시큐리티가 준비해 둔 `UserDetails` 구현인 `User` 를 씁니다.

## 이 프로젝트로 복습할 것

- 로그인 요청에서 `AuthenticationManager` 가 회원을 찾아 비밀번호를 비교하고, `AuthController` 가 확인된 신원을 세션에 저장하는 흐름
- 경로마다 누가 부를 수 있는지를 `SecurityConfig` 한 곳에 적는 법(`permitAll` · `authenticated` · `hasRole`)
- 401(로그인하지 않음)과 403(권한이 모자람)이 갈리는 기준과, 둘을 JSON으로 돌려주는 처리기

## 한눈에 보기

![로그인은 한 번, 그다음 요청은 세션에서 꺼내 씁니다](docs/01-login-flow.svg)

![규칙이 허락하지 않으면, 로그인했느냐로 401과 403이 갈립니다](docs/02-401-or-403.svg)

## 계정과 규칙

앱을 켤 때마다 계정 둘과 공지 둘이 들어갑니다(`config/DataInitializer.java`). 앱을 끄면 메모리 DB와 함께 사라집니다.

| 계정 | 비밀번호 | 역할 |
| --- | --- | --- |
| `user@example.com` | `pass1234` | 일반 회원(USER) |
| `admin@example.com` | `admin1234` | 관리자(ADMIN) |

| 기능 | 요청 | 비로그인 | 일반 회원 | 관리자 |
| --- | --- | --- | --- | --- |
| 공지 목록 보기 | `GET /api/notices` | O | O | O |
| 내 정보 보기 | `GET /api/auth/me` | X (401) | O | O |
| 공지 쓰기 | `POST /api/notices` | X (401) | X (403) | O |
| 공지 지우기 | `DELETE /api/notices/{id}` | X (401) | X (403) | O |
| 로그인 · 로그아웃 | `POST /api/auth/login` · `POST /api/auth/logout` | O | O | O |

## 실행

JDK 17이 필요합니다. 프로젝트 폴더에서 실행합니다. 처음에는 Gradle과 라이브러리를 내려받느라 시간이 걸립니다.

```shell
./gradlew bootRun
```

Windows 명령 프롬프트에서는 `gradlew.bat bootRun`, PowerShell에서는 `.\gradlew.bat bootRun` 입니다. IntelliJ에서는 `PracticeApplication` 을 실행해도 됩니다. 로그 끝에 이 줄이 보이면 떴습니다(시간은 실행마다 다릅니다).

```txt
… : Started PracticeApplication in 1.834 seconds (process running for 2.073)
```

로그 아래에 `80% EXECUTING` 진행 표시가 남아 있어도 정상입니다. `bootRun` 은 앱이 꺼져야 끝나는 작업이기 때문입니다. 앱이 이 터미널을 쓰고 있으므로 아래 요청은 새 터미널에서 보내고, 다 끝나면 이 터미널에서 Ctrl+C로 앱을 끕니다. 8080 포트를 다른 앱이 쓰고 있으면 그 앱을 끄고 다시 띄웁니다.

## 같이 따라해봅시다

요청은 curl로 보냅니다. macOS·Linux 터미널에는 들어 있고, Windows는 Git Bash에서 칩니다. 요청 본문은 영어로 적습니다. 한국어 Windows의 Git Bash에서는 curl이 명령에 적은 한글을 UTF-8이 아닌 방식으로 바꿔 보내, 서버가 본문을 읽지 못하기 때문입니다. 위에서부터 차례로 보내야 결과가 아래와 같습니다. 앱을 다시 띄우면 처음 상태로 돌아갑니다.

`-s` 진행 표시 끔 · `-i` 응답 헤더까지 출력 · `-X` 메서드 · `-H` 헤더 · `-d` 본문 · `-c 파일` 받은 쿠키를 파일에 저장 · `-b 파일` 파일의 쿠키를 실어 보냄 · `-w` 응답 뒤에 상태 코드를 덧붙여 출력. 줄 끝의 역슬래시는 다음 줄로 이어진다는 표시입니다. 쿠키 파일은 명령을 친 폴더에 생깁니다.

### 1. 로그인하지 않고

공지 목록은 누구나 봅니다.

```shell
curl -s -w "  ← %{http_code}\n" localhost:8080/api/notices
```

```txt
[{"id":1,"title":"누구나 읽는 공지","content":"공지 목록은 로그인하지 않아도 볼 수 있습니다."},{"id":2,"title":"쓰기는 관리자만","content":"공지 쓰기와 지우기는 관리자 역할이 있어야 합니다."}]  ← 200
```

`SecurityConfig` 의 `requestMatchers(HttpMethod.GET, "/api/notices").permitAll()` 이 이 요청을 허락했습니다.

내 정보를 보고, 공지를 써 봅니다.

```shell
curl -s -w "  ← %{http_code}\n" localhost:8080/api/auth/me
curl -s -w "  ← %{http_code}\n" -X POST localhost:8080/api/notices \
  -H "Content-Type: application/json" \
  -d '{"title":"no login","content":"try writing"}'
```

```txt
{"code":"UNAUTHENTICATED","message":"로그인이 필요합니다"}  ← 401
{"code":"UNAUTHENTICATED","message":"로그인이 필요합니다"}  ← 401
```

둘 다 **401**입니다. 내 정보는 `anyRequest().authenticated()`, 공지 쓰기는 `hasRole("ADMIN")` 규칙에 걸렸습니다. 어느 쪽이든 로그인하지 않아 누구인지 모르는 요청이므로 `JsonAuthenticationEntryPoint` 가 401을 돌려줍니다. 관리자만 쓸 수 있는 공지 쓰기도 403이 아니라 401입니다.

### 2. 일반 회원으로

비밀번호를 틀려 봅니다.

```shell
curl -s -w "  ← %{http_code}\n" -X POST localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"wrong1234"}'
```

```txt
{"code":"LOGIN_FAILED","message":"이메일 또는 비밀번호가 맞지 않습니다"}  ← 401
```

`AuthenticationManager` 가 비밀번호가 다르다고 예외를 던졌고, `AuthController` 의 `@ExceptionHandler` 가 401로 바꿨습니다. 없는 이메일로 보내도 같은 응답입니다. 어느 쪽이 틀렸는지 알려 주지 않기 위해서입니다.

이번에는 맞는 비밀번호로 로그인하고, 받은 쿠키를 `user.txt` 에 저장합니다. 응답 헤더까지 봅니다.

```shell
curl -s -i -w "  ← %{http_code}\n" -c user.txt -X POST localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"pass1234"}'
```

```txt
HTTP/1.1 200
Set-Cookie: JSESSIONID=25ED99352191D77B3792031E96FED6A4; Path=/; HttpOnly
...
{"email":"user@example.com","authorities":["ROLE_USER","FACTOR_PASSWORD"]}  ← 200
```

출력은 필요한 줄만 옮겼습니다. `JSESSIONID` 가 세션 번호입니다. 신원을 담은 `SecurityContext` 가 이 번호의 세션에 저장되었습니다. 번호는 세션이 만들어질 때마다 서버가 새로 뽑으므로, 직접 받은 값은 위와 다릅니다.

`authorities` 는 시큐리티가 이 사람에게 준 권한 목록입니다. 회원의 역할 USER는 `ROLE_USER` 로 들어갑니다(`MemberUserDetailsService` 의 `roles(…)`). `FACTOR_PASSWORD` 는 비밀번호로 확인했다는 표시로, 이 프로젝트가 쓰는 시큐리티 7.1이 함께 넣어 줍니다. `hasRole("ADMIN")` 은 이 목록에서 `ROLE_ADMIN` 을 찾습니다.

저장한 쿠키를 실어 내 정보를 봅니다.

```shell
curl -s -w "  ← %{http_code}\n" -b user.txt localhost:8080/api/auth/me
```

```txt
{"email":"user@example.com","authorities":["ROLE_USER","FACTOR_PASSWORD"]}  ← 200
```

이번에는 200입니다. 시큐리티가 쿠키의 세션 번호로 세션을 찾아 신원을 꺼냈기 때문입니다.

같은 쿠키로 공지를 써 봅니다.

```shell
curl -s -w "  ← %{http_code}\n" -b user.txt -X POST localhost:8080/api/notices \
  -H "Content-Type: application/json" \
  -d '{"title":"user notice","content":"try writing"}'
```

```txt
{"code":"FORBIDDEN","message":"권한이 없습니다"}  ← 403
```

이번에는 **403**입니다. 누구인지는 알지만 `ROLE_ADMIN` 이 없어 `hasRole("ADMIN")` 규칙에 걸렸고, `JsonAccessDeniedHandler` 가 403을 돌려줍니다. 1의 401은 "누구인지 모른다", 이 403은 "누구인지는 알지만 안 된다"입니다.

### 3. 관리자로

관리자로 로그인해 쿠키를 `admin.txt` 에 따로 저장합니다. 쿠키 파일 하나가 브라우저 하나의 쿠키 저장소 노릇을 하므로, 파일을 나누면 두 사람이 따로 로그인한 것과 같습니다.

```shell
curl -s -w "  ← %{http_code}\n" -c admin.txt -X POST localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"admin1234"}'
```

```txt
{"email":"admin@example.com","authorities":["ROLE_ADMIN","FACTOR_PASSWORD"]}  ← 200
```

공지를 쓰고, 1번 공지를 지운 뒤, 목록을 봅니다.

```shell
curl -s -w "  ← %{http_code}\n" -b admin.txt -X POST localhost:8080/api/notices \
  -H "Content-Type: application/json" \
  -d '{"title":"admin notice","content":"written by admin"}'
curl -s -w "  ← %{http_code}\n" -b admin.txt -X DELETE localhost:8080/api/notices/1
curl -s -w "  ← %{http_code}\n" localhost:8080/api/notices
```

```txt
{"id":3,"title":"admin notice","content":"written by admin"}  ← 201
  ← 204
[{"id":2,"title":"쓰기는 관리자만","content":"공지 쓰기와 지우기는 관리자 역할이 있어야 합니다."},{"id":3,"title":"admin notice","content":"written by admin"}]  ← 200
```

`NoticeController` 에는 로그인이나 권한을 따지는 코드가 한 줄도 없습니다. 누가 부를 수 있는지는 `SecurityConfig` 가 컨트롤러 앞에서 이미 정했습니다.

### 4. 로그아웃

일반 회원이 로그아웃하고, 같은 쿠키로 내 정보를 다시 봅니다. 관리자 쪽도 봅니다.

```shell
curl -s -w "  ← %{http_code}\n" -b user.txt -X POST localhost:8080/api/auth/logout
curl -s -w "  ← %{http_code}\n" -b user.txt localhost:8080/api/auth/me
curl -s -w "  ← %{http_code}\n" -b admin.txt localhost:8080/api/auth/me
```

```txt
  ← 204
{"code":"UNAUTHENTICATED","message":"로그인이 필요합니다"}  ← 401
{"email":"admin@example.com","authorities":["ROLE_ADMIN","FACTOR_PASSWORD"]}  ← 200
```

로그아웃은 세션을 버립니다(`session.invalidate()`). `user.txt` 에는 옛 세션 번호가 그대로 있지만, 그 번호로 찾을 세션이 없으므로 401입니다. 관리자의 세션은 따로 있어서 그대로 200입니다.

## 정리

- 로그인은 한 번입니다. `AuthenticationManager` 가 확인한 신원을 `AuthController` 가 세션에 저장하고, 그다음 요청은 쿠키의 세션 번호로 그 신원을 꺼냅니다.
- 누가 무엇을 부를 수 있는지는 `SecurityConfig` 한 곳에 적습니다. 컨트롤러는 권한을 따지지 않습니다.
- 규칙에 막히면, 로그인하지 않았을 때는 401(`UNAUTHENTICATED`), 로그인했지만 권한이 모자랄 때는 403(`FORBIDDEN`)입니다.

## 코드 지도

`src/main/java/com/example/practice/` 아래에 있습니다.

| 파일 | 하는 일 |
| --- | --- |
| `config/SecurityConfig.java` | 경로별 규칙(`authorizeHttpRequests`), 401·403 처리기 연결, `PasswordEncoder`·`AuthenticationManager`·`SecurityContextRepository`·`SessionAuthenticationStrategy` 빈 |
| `controller/AuthController.java` | 로그인(확인 → 세션 번호 새로 뽑기 → 담기 → 세션에 저장), 로그아웃, 내 정보, 로그인 실패를 401로 |
| `security/MemberUserDetailsService.java` | 이메일로 회원을 찾아 시큐리티가 아는 모양(`UserDetails`)으로 바꿈 |
| `security/JsonAuthenticationEntryPoint.java` | 로그인하지 않았을 때 돌려줄 401 본문 |
| `security/JsonAccessDeniedHandler.java` | 권한이 모자랄 때 돌려줄 403 본문 |
| `controller/NoticeController.java` | 공지 목록·쓰기·지우기. 권한을 따지는 코드는 없음 |
| `config/DataInitializer.java` | 계정 둘과 공지 둘. 비밀번호는 `PasswordEncoder` 로 바꿔서 넣음 |
| `domain/` · `repository/` · `dto/` | 회원·공지 엔티티, JPA 리포지토리, 요청·응답 모양 |

로그인할 때는 세션 번호를 새로 뽑습니다(`AuthController` 의 `login()` 주석 2번). 로그인 전에 남이 심어 둔 세션 번호가 로그인 뒤에도 그대로 쓰이면, 그 번호를 아는 사람이 로그인한 사람 행세를 할 수 있습니다. 이 공격을 세션 고정이라고 하고, 막는 코드는 〈기억에는 빈틈이 따라옵니다〉에서 다룬 것과 같습니다.

`SecurityConfig` 는 CSRF 보호를 끕니다. 인증·인가만 보려고 curl로 CSRF 토큰 없이 보내기 위해서입니다. 세션 쿠키로 로그인하는 브라우저 서비스라면 〈기억에는 빈틈이 따라옵니다〉에서 다룬 대로 켭니다.
