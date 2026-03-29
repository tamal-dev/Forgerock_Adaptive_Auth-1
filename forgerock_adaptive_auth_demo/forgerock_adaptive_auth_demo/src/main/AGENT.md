# 🤖 AGENT CONTEXT — ForgeRock Adaptive Auth Demo

> **Purpose of this file**: Provides a complete, self-contained architectural and operational
> reference so that an AI agent (or a new team member) can understand the full project context
> within minutes of opening the repository.

---

## 1. What Is This Service?

This is a **Spring Boot 3.x web application** that demonstrates **Adaptive Authentication** using
**ForgeRock Access Management (OpenAM)** as the Identity Provider (IdP).

Instead of managing usernames/passwords internally, the application delegates all authentication to
ForgeRock OpenAM via the **OAuth 2.0 Authorization Code Grant + OpenID Connect (OIDC)** protocol.
The authorization flow explicitly requests the `CustomerAdaptiveTreeDemo` authentication tree 
by injecting `acr_values` and `service` query parameters via an `OAuth2AuthorizationRequestResolver`.

### In Plain English
1. User visits the app → gets redirected to OpenAM login page.
2. User authenticates with OpenAM (which can apply adaptive/risk-based policies).
3. OpenAM issues tokens → app creates a session → user lands on the protected home page.
4. On logout, the app terminates the local session **and** informs OpenAM to end the SSO session.

### Key Value Propositions
- ✅ No passwords stored in the application database
- ✅ Single Sign-On (SSO) via ForgeRock
- ✅ Centralized, policy-driven adaptive authentication in OpenAM
- ✅ Industry-standard OIDC/OAuth 2.0 security model

---

## 2. Tech Stack Summary

| Layer | Technology | Version |
|---|---|---|
| Language | Java | 24 (toolchain) / 17+ runtime |
| Framework | Spring Boot | 3.5.12 |
| Security | Spring Security OAuth2 Client | Managed by Spring Boot BOM |
| Templating | Thymeleaf + thymeleaf-extras-springsecurity6 | Managed |
| Build Tool | Gradle (Wrapper) | See `gradle-wrapper.properties` |
| Identity Provider | ForgeRock OpenAM 7.3 (AM73) | External |
| Protocol | OAuth 2.0 + OpenID Connect (OIDC) | RFC 6749 / OIDC Core |
| Session Store | In-memory (JVM) via HTTP Session | Default Spring Boot |
| Container | Servlet (Tomcat embedded) | Default Spring Boot |

### Gradle Dependencies (`build.gradle`)
```groovy
implementation 'org.springframework.boot:spring-boot-starter-oauth2-client'   // OAuth2/OIDC client
implementation 'org.springframework.boot:spring-boot-starter-security'        // Spring Security core
implementation 'org.springframework.boot:spring-boot-starter-thymeleaf'       // Server-side templates
implementation 'org.springframework.boot:spring-boot-starter-web'             // Embedded Tomcat + MVC
implementation 'org.thymeleaf.extras:thymeleaf-extras-springsecurity6'        // Thymeleaf security tags
```

---

## 3. Repository Layout

```
forgerock_adaptive_auth_demo/                 ← Project root
├── AGENT.md                                  ← ★ This file (agent/onboarding context)
├── README.md                                 ← Human-readable overview
├── QUICKSTART.md                             ← 5-step getting-started guide
├── OAUTH2_FLOW.md                            ← Detailed OAuth2 flow diagrams
├── ENVIRONMENT_CONFIG.md                     ← Deployment configurations per platform
├── REFERENCE_CARD.md                         ← Quick lookup card for developers
├── IMPLEMENTATION_SUMMARY.md                 ← What was implemented and why
├── CHECKLIST.md                              ← Task tracking checklist
├── build.gradle                              ← Gradle build config + dependency definitions
├── settings.gradle                           ← Project name: forgerock_adaptive_auth_demo
├── gradle.properties                         ← Gradle JVM args / org properties
├── gradlew / gradlew.bat                     ← Gradle wrapper scripts
│
└── src/
    └── main/
        ├── java/com/homeblr2/forgerock/forgerock_adaptive_auth/
        │   ├── ForgerockAdaptiveAuthDemoApplication.java   ← Spring Boot entry point (@SpringBootApplication)
        │   │
        │   ├── config/
        │   │   ├── SecurityConfig.java                     ← ★ Core: OAuth2 + Security filter chain
        │   │   └── OidcLogoutSuccessHandler.java           ← ★ Custom OIDC logout (clears OpenAM session)
        │   │
        │   └── controller/
        │       ├── LoginController.java                    ← Routes: GET /login, GET /
        │       └── GlobalErrorController.java              ← Error page controller
        │
        └── resources/
            ├── application.yml                             ← ★ OAuth2 client config, server port, logging
            ├── templates/
            │   ├── login.html                              ← Public login page (Thymeleaf)
            │   └── home.html                              ← Protected home/dashboard page (Thymeleaf)
            └── static/
                ├── css/                                    ← Static stylesheets (publicly served)
                ├── js/                                     ← Static JavaScript (publicly served)
                └── images/                                 ← Static images (publicly served)
```

---

## 4. Key Architectural Concepts

### 4A. High-Level Design (HLD)

```
┌──────────────────────────────────────────────────────────────────┐
│                        USER (Browser)                            │
└─────────────────────────────┬────────────────────────────────────┘
                              │ 1. HTTP Request (GET /)
                              ▼
┌──────────────────────────────────────────────────────────────────┐
│   Spring Boot Application  (localhost:9090)                      │
│                                                                  │
│  ┌─────────────────────────────────────────────────────────┐     │
│  │ Spring Security Filter Chain  (SecurityConfig.java)     │     │
│  │   • CSRF via CookieCsrfTokenRepository                  │     │
│  │   • Public: /login, /error, /css/**, /js/**, /images/** │     │
│  │   • Protected: ALL other routes                         │     │
│  │   • OAuth2 Login: redirect to /oauth2/authorization/... │     │
│  │   • Logout: OIDC end_session + local session clear      │     │
│  └───────────────────────────┬─────────────────────────────┘     │
│                              │                                    │
│  ┌────────────────────────── ▼ ───────────────────────────────┐   │
│  │ Controllers                                                  │   │
│  │  LoginController:  GET /login → login.html                  │   │
│  │                    GET /     → home.html (auth required)    │   │
│  │  GlobalErrorController: /error → error page                 │   │
│  └───────────────────────────┬─────────────────────────────────┘  │
└──────────────────────────────┼───────────────────────────────────┘
                               │ 2. OAuth2 Redirect (302)
                               ▼
┌──────────────────────────────────────────────────────────────────┐
│  ForgeRock OpenAM 7.3  (openam73oel79.homeblr2.com:8181)         │
│  Realm: /customer                                                │
│                                                                  │
│  • /AM73/oauth2/customer/authorize   ← Authorization endpoint    │
│  • /AM73/oauth2/customer/access_token ← Token endpoint           │
│  • /AM73/oauth2/customer/userinfo     ← UserInfo endpoint        │
│  • /AM73/oauth2/connect/endSession    ← OIDC logout endpoint     │
│  • /.well-known/openid-configuration  ← OIDC Discovery           │
│                                                                  │
│  Registered OAuth2 Client in OpenAM:                             │
│    Client ID:      AdaptiveAuthSpringAppDemo                     │
│    Redirect URI:   http://<app-host>:9090/login/oauth2/code/openam │
│    Scopes:         openid, profile, email                        │
└──────────────────────────────────────────────────────────────────┘
```

### 4B. Low-Level Design (LLD) — Authentication Flow

```
Browser          Spring Boot App              ForgeRock OpenAM
   │                    │                           │
   │── GET / ──────────►│                           │
   │                    │ (Not authenticated)        │
   │◄── 302 /login ─────│                           │
   │                    │                           │
   │── GET /login ─────►│                           │
   │◄── login.html ─────│                           │
   │                    │                           │
   │── Click Login ─────►│                          │
   │                    │── 302 /oauth2/authorization/openam ──►│
   │                    │                           │
   │◄──────────── 302 OpenAM Login Page ────────────│
   │                    │                           │
   │── User enters credentials ───────────────────►│
   │                    │                           │ (Adaptive Auth policies applied)
   │                    │◄── auth_code (302 callback) ──────────│
   │                    │                           │
   │                    │── POST /access_token ─────►│
   │                    │◄── access_token, id_token ─│
   │                    │                           │
   │                    │── GET /userinfo ──────────►│
   │                    │◄── {sub, name, email} ─────│
   │                    │                           │
   │                    │ [Create Spring Security Session]       │
   │◄── 302 / ──────────│                           │
   │                    │                           │
   │── GET / ───────────►│                          │
   │◄── home.html ───────│                          │
```

### 4C. Logout Flow (OIDC RP-Initiated Logout)

```
Browser          Spring Boot App              ForgeRock OpenAM
   │                    │                           │
   │── POST /logout ───►│                           │
   │                    │ [Invalidate HttpSession]   │
   │                    │ [Clear Authentication]     │
   │                    │ [Delete JSESSIONID cookie] │
   │                    │                           │
   │                    │ (OidcLogoutSuccessHandler) │
   │                    │── Fetch end_session_endpoint from OIDC discovery
   │                    │── Build URL: end_session_endpoint?id_token_hint=...&post_logout_redirect_uri=.../login
   │◄── 302 OpenAM end_session URL ─────────────────│
   │                    │                           │
   │── GET end_session ──────────────────────────►│
   │                    │                           │ [Destroys OpenAM SSO session]
   │◄────────── 302 http://<app>:9090/login ─────────│
```

---

## 5. Session Management

| Aspect | Detail |
|---|---|
| Session Type | JVM in-memory `HttpSession` (Tomcat default) |
| Session Cookie | `JSESSIONID` (HTTP-only by default) |
| Session Binding | Spring Security stores `OAuth2AuthenticationToken` in session |
| CSRF Token Store | `CookieCsrfTokenRepository` (JavaScript-readable cookie for AJAX support) |
| CSRF Exclusions | `/login/oauth2/**` and `/logout` are excluded from CSRF checks |
| Post-Login Redirect | Always redirects to `/` on successful OAuth2 login |
| Session Invalidation | On logout: `invalidateHttpSession(true)`, `clearAuthentication(true)`, delete `JSESSIONID` |
| OpenAM SSO Logout | `OidcLogoutSuccessHandler` calls OpenAM's `end_session_endpoint` to kill SSO token |
| Post-Logout Redirect | Returns user to `/login` page |

> ⚠️ **Important**: There is no distributed session store (e.g., Redis). In clustered deployments,
> sticky sessions or a shared session store must be added.

---

## 6. API Endpoints

### Public Endpoints (No Authentication Required)

| Method | Path | Handler | Description |
|---|---|---|---|
| `GET` | `/login` | `LoginController#login()` | Renders the custom login page (`login.html`) |
| `GET` | `/error` | `GlobalErrorController` | Error page |
| `GET` | `/css/**` | Static Resources | CSS stylesheets |
| `GET` | `/js/**` | Static Resources | JavaScript files |
| `GET` | `/images/**` | Static Resources | Image assets |
| `GET` | `/login/oauth2/**` | Spring Security | OAuth2 callback endpoint (from OpenAM) |

### Protected Endpoints (Authentication Required)

| Method | Path | Handler | Description |
|---|---|---|---|
| `GET` | `/` | `LoginController#home()` | Main home/dashboard page (`home.html`) |

### Spring Security-Managed Endpoints

| Method | Path | Managed By | Description |
|---|---|---|---|
| `GET` | `/oauth2/authorization/openam` | Spring Security | Initiates OAuth2 login redirect to OpenAM |
| `GET` | `/login/oauth2/code/openam` | Spring Security | OAuth2 callback — receives auth code from OpenAM |
| `POST` | `/logout` | Spring Security | Triggers logout → `OidcLogoutSuccessHandler` |

---

## 7. Configuration

### `src/main/resources/application.yml` (Active Config)

```yaml
server:
  port: 9090                                       # App runs on port 9090 (not 8080!)

logging:
  level:
    org.springframework.security: DEBUG            # Verbose security logging
    org.springframework.security.oauth2: DEBUG
    org.springframework.web: DEBUG

spring:
  application:
    name: forgerock_adaptive_auth_demo
  security:
    oauth2:
      client:
        registration:
          openam:
            client-id: AdaptiveAuthSpringAppDemo   # Must match OpenAM registered client
            client-secret: Oracle123               # ⚠️ Change for production; use env vars
            scope: openid,profile,email
            authorization-grant-type: authorization_code
            redirect-uri: "{baseUrl}/login/oauth2/code/{registrationId}"
        provider:
          openam:
            issuer-uri: http://openam73oel79.homeblr2.com:8181/AM73/oauth2/customer
            # Spring auto-discovers OIDC endpoints from:
            # {issuer-uri}/.well-known/openid-configuration
```

### Key Configuration Variables

| Key | Current Value | Purpose |
|---|---|---|
| `server.port` | `9090` | Application HTTP port |
| `client-id` | `AdaptiveAuthSpringAppDemo` | OAuth2 client registered in OpenAM |
| `client-secret` | `Oracle123` | OAuth2 client secret (use env var in production) |
| `issuer-uri` | `http://openam73oel79.homeblr2.com:8181/AM73/oauth2/customer` | OpenAM realm OIDC issuer |
| `scope` | `openid,profile,email` | OIDC scopes requested during login |

### Production Override via Environment Variables

```yaml
# Use env vars for secrets in production:
client-secret: ${OAUTH_CLIENT_SECRET}
issuer-uri: ${OAUTH_ISSUER_URI}
```

```bash
export OAUTH_CLIENT_SECRET=<prod-secret>
export OAUTH_ISSUER_URI=https://openam.company.com/AM73/oauth2/customer
java -jar forgerock_adaptive_auth_demo-0.0.1-SNAPSHOT.jar
```

---

## 8. Key Classes — Quick Reference

| Class | Package | Role |
|---|---|---|
| `ForgerockAdaptiveAuthDemoApplication` | `…forgerock_adaptive_auth` | Entry point — `@SpringBootApplication` |
| `SecurityConfig` | `…config` | Defines the `SecurityFilterChain`; all OAuth2, CSRF, logout rules |
| `OidcLogoutSuccessHandler` | `…config` | Custom `LogoutSuccessHandler`; triggers OIDC RP-initiated logout at OpenAM |
| `LoginController` | `…controller` | `GET /login` → `login.html`; `GET /` → `home.html` |
| `GlobalErrorController` | `…controller` | Maps `/error` to an error page |

---

## 9. Build & Run

```bash
# Build (tests disabled — require OpenAM runtime)
./gradlew clean build

# Run
java -jar build/libs/forgerock_adaptive_auth_demo-0.0.1-SNAPSHOT.jar

# Run on different port
java -jar build/libs/forgerock_adaptive_auth_demo-0.0.1-SNAPSHOT.jar --server.port=8080

# Run with custom OpenAM credentials
java -jar build/libs/forgerock_adaptive_auth_demo-0.0.1-SNAPSHOT.jar \
  -DOAUTH_CLIENT_SECRET=mysecret \
  -DOAUTH_ISSUER_URI=https://openam.example.com/AM73/oauth2/customer
```

> **Note**: Tests are disabled in `build.gradle` (`enabled = false`) because they require a live
> OpenAM environment to resolve the OIDC discovery endpoint at startup.

---

## 10. ForgeRock OpenAM Prerequisites

Before the application can authenticate users, the following must be configured in OpenAM:

| Requirement | Value |
|---|---|
| OpenAM Realm | `/customer` |
| OAuth2 Client ID | `AdaptiveAuthSpringAppDemo` |
| OAuth2 Client Secret | `Oracle123` (or your configured secret) |
| Allowed Redirect URI | `http://<app-host>:9090/login/oauth2/code/openam` |
| Allowed Scopes | `openid`, `profile`, `email` |
| Grant Type | `Authorization Code` |
| OIDC Discovery | Must be enabled on the realm |

---

## 11. Security Notes

| Feature | Status | Notes |
|---|---|---|
| CSRF Protection | ✅ Enabled | `CookieCsrfTokenRepository`; skipped for OAuth2 callbacks & logout |
| Token Validation | ✅ Spring auto-validates | JWT signature verified against OpenAM JWKS |
| HTTPS | ⚠️ Not configured locally | **Must** be enabled for staging/production |
| Client Secret in Code | ⚠️ Hardcoded in dev | Use `${ENV_VAR}` references before deploying |
| In-Memory Sessions | ⚠️ Single node only | Add Redis or similar for clustered deployment |
| Rate Limiting | ❌ Not implemented | Add before production |
| Monitoring/Logging | ⚠️ DEBUG-level logging | Change to `INFO`/`WARN` for production |

---

## 12. Documentation Links

| Document | Purpose |
|---|---|
| [README.md](README.md) | Full project overview, setup instructions, FAQ |
| [QUICKSTART.md](QUICKSTART.md) | 5-step guide to get the app running |
| [OAUTH2_FLOW.md](OAUTH2_FLOW.md) | Detailed OAuth2/OIDC flow diagrams |
| [OAUTH2_IMPLEMENTATION.md](OAUTH2_IMPLEMENTATION.md) | Technical implementation reference |
| [ENVIRONMENT_CONFIG.md](ENVIRONMENT_CONFIG.md) | Deployment configs: Docker, K8s, AWS, Azure, Cloud Foundry |
| [REFERENCE_CARD.md](REFERENCE_CARD.md) | Quick lookup card for developers |
| [IMPLEMENTATION_SUMMARY.md](IMPLEMENTATION_SUMMARY.md) | Summary of what was built and why |
| [CHECKLIST.md](CHECKLIST.md) | Task checklist for project lead |

---

## 13. Common Pitfalls for an Agent

1. **Port**: The app runs on **port 9090**, not 8080. The `issuer-uri` OpenAM is on port 8181.
2. **Tests are disabled**: `build.gradle` has `enabled = false` for the test task — this is intentional.
3. **OIDC discovery**: Spring auto-discovers OpenAM endpoints from `{issuer-uri}/.well-known/openid-configuration`. If OpenAM is unreachable, the app **won't start**.
4. **`OidcLogoutSuccessHandler`**: Custom logout handler that diverges from Spring's default — it manually builds the end_session URL with `id_token_hint` and `post_logout_redirect_uri`.
5. **No database**: This app has **no persistence layer**. All state is in-memory (session) and delegated to OpenAM.
6. **CSRF cookie is not HTTP-only** (`withHttpOnlyFalse()`) — intentional, allows JavaScript to read the CSRF token.
7. **Client secret is hardcoded** in `application.yml` for dev purposes — must be externalized for production.
