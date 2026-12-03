# dukkaebi-common

두깨비의 Spring Boot 4.0 서비스가 공유하는 Gradle 라이브러리입니다.

| 모듈 | 제공하는 기능 |
| --- | --- |
| `common-core` | `BaseResponse`, `ErrorResponse`, 공통 상태 코드와 예외 |
| `common-web` | MVC `ApiResponse`, `GlobalExceptionHandler` 자동 등록 |
| `common-security` | JWT 인증과 역할 변환, MVC·WebFlux 필터 체인, 401·403 응답 |

`common-web`과 `common-security`는 각각 `common-core`를 사용합니다. 게이트웨이는 `common-core`와 `common-security`를 가져옵니다.

## 서비스에서 사용하기

같은 상위 폴더에 서비스 저장소와 `dukkaebi-common`이 있으면 Gradle composite build로 연결됩니다. 공통 코드가 다른 경로에 있으면 `DUKKAEBI_COMMON_DIR`에 지정합니다. 독립 빌드에서는 서비스의 `commonVersion`에 맞는 패키지를 읽습니다.

Spring Security의 Resource Server가 JWT 서명을 검증합니다. 공통 보안 설정은 Servlet과 WebFlux에 `JwtTimestampValidator`, `JwtValidator`, `JwtAuthenticationConverter`를 등록합니다. `exp`는 필수이며 시간 오차 허용은 0초입니다. `JwtValidator`는 `dukkaebi-api` audience와 회원 ID, 세션 ID, 역할을 확인합니다. 변환기는 `roles` 배열을 `ROLE_` 권한으로 매핑하고, 배열이 없는 기존 JWT에는 `role`을 사용합니다. 컨트롤러는 `@AuthenticationPrincipal JwtPrincipal`로 회원 ID와 세션 ID를 받을 수 있습니다.

서비스는 `spring.security.oauth2.resourceserver.jwt`로 발급자와 공개키를 설정합니다. Spring Boot가 생성하는 JWT decoder에는 공통 검증기가 자동 적용됩니다. 자체 decoder를 제공하는 서비스는 Auth의 `JwtConfig`처럼 검증기를 직접 연결합니다. JWT 서명과 opaque refresh token의 발급·교체·폐기는 Auth에서 관리합니다.

```yaml
dukkaebi:
  security:
    public-endpoints:
      - method: GET
        path: /actuator/health
    role-endpoints:
      - method: POST
        path: /api/v1/problems
        roles: [ADMIN]
```

공개 경로는 HTTP 메서드를 지정합니다. 역할 경로에서 메서드를 생략하면 해당 경로의 모든 메서드에 적용됩니다. 공개 경로, 역할 경로, 일반 인증 순서로 검사하며 처음 매칭된 규칙을 적용합니다. 경로가 겹칠 때는 의도적으로 공개할 메서드와 경로만 `public-endpoints`에 추가합니다. 게이트웨이에서 문제 목록의 `GET`을 공개하고 같은 경로의 `POST`에 `ADMIN`을 요구하는 경우가 이에 해당합니다. 두 목록을 생략하면 전체 경로에 인증이 필요합니다. 서비스가 자체 보안 체인이나 MVC 예외 처리기를 등록한 경우 Spring Boot는 그 빈을 사용합니다.

## 빌드와 배포

`./gradlew check`가 세 모듈을 검사합니다. 새 버전을 배포하려면 `gradle.properties`의 `commonVersion`을 올리고 GitHub Actions의 `Publish GitHub Packages` 워크플로를 실행합니다. 워크플로는 테스트를 실행한 뒤 저장소의 `GITHUB_TOKEN`으로 세 모듈을 게시합니다.

서비스의 `commonVersion`을 게시된 버전으로 맞추면 GitHub Packages에서 의존성을 읽습니다. 독립 CI에서는 패키지 읽기 권한이 있는 `GITHUB_TOKEN`을 사용합니다. 로컬에서 원격 패키지를 읽을 때는 `GITHUB_ACTOR`에 GitHub 사용자 이름을, `GITHUB_TOKEN`에 `read:packages` 권한이 있는 classic PAT를 지정합니다.
