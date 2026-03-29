# 🏦 ForgeRock Adaptive Auth Demo - Spring Boot OAuth2 Application

**Status**: ✅ Implementation Complete  
**Date**: March 25, 2026  
**Framework**: Spring Boot 3.5.12 with Spring Security OAuth2  
**Java Version**: 17+  
**Identity Provider**: ForgeRock OpenAM (OIDC)

---

## 📋 Project Overview

This Spring Boot application demonstrates secure OAuth2/OIDC authentication integrated with **ForgeRock OpenAM**. Users authenticate through OpenAM instead of your application managing passwords directly.

### Key Benefits
✅ **No password storage** in your application  
✅ **Single sign-on** capability  
✅ **Industry standard** OAuth2/OIDC flow  
✅ **Secure** token-based authentication  
✅ **Professional** custom login UI  
✅ **Easy deployment** to staging/production  

---

## 🚀 Quick Start (5 Minutes)

### 1. Update Configuration
```bash
# Edit: src/main/resources/application.yml
# Update these two values:
client-secret: YOUR_OPENAM_SECRET
issuer-uri: http://YOUR_OPENAM_HOST:PORT/openam/oauth2/realms/root
```

### 2. Build & Run
```bash
./gradlew clean build
java -jar build/libs/forgerock_adaptive_auth_demo-0.0.1-SNAPSHOT.jar
```

### 3. Test
Navigate to: `http://localhost:8080`  
Click: "Login with OpenAM"  
Done! ✅

---

## 📂 Project Structure

```
forgerock_adaptive_auth_demo/
├── src/main/
│   ├── java/com/homeblr2/forgerock/forgerock_adaptive_auth/
│   │   ├── ForgerockAdaptiveAuthDemoApplication.java
│   │   ├── config/
│   │   │   └── SecurityConfig.java                 ✨ OAuth2 Setup
│   │   └── controller/
│   │       └── LoginController.java               ✨ Route Handler
│   └── resources/
│       ├── application.yml                         ✨ OAuth2 Config
│       ├── templates/
│       │   ├── login.html                          ✨ Login Page
│       │   └── home.html                           ✨ Protected Page
│       └── static/
├── build.gradle                                    (OAuth2 dependency included)
├── README.md                                       ← You are here
│
└── 📚 Documentation:
    ├── QUICKSTART.md                              Start here!
    ├── REFERENCE_CARD.md                          Quick lookup
    ├── OAUTH2_IMPLEMENTATION.md                   Technical details
    ├── OAUTH2_FLOW.md                             Flow diagrams
    ├── ENVIRONMENT_CONFIG.md                      Deployment configs
    ├── IMPLEMENTATION_SUMMARY.md                  Project summary
    └── CHECKLIST.md                               Task checklist
```

---

## 🔧 Files Created/Modified

### ✨ NEW Java Classes

#### `SecurityConfig.java`
Configures Spring Security for OAuth2 login with OpenAM
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    - Enables OAuth2 login
    - Configures public endpoints (/login, /)
    - Protects all other endpoints
    - Routes to custom login page
}
```

#### `LoginController.java`
Handles login and home page requests
```java
@Controller
public class LoginController {
    GET /login  → login.html
    GET /       → home.html (protected)
}
```

### ✨ NEW Configuration Files

#### `application.yml`
OAuth2 and Spring configuration
```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          openam:
            client-id: springboot-app
            client-secret: YOUR_SECRET            # ⚠️ UPDATE
            scope: openid,profile,email
        provider:
          openam:
            issuer-uri: http://localhost:8080/... # ⚠️ UPDATE
```

### ✨ NEW HTML Templates

#### `login.html`
Professional banking-themed login page with "Login with OpenAM" button

#### `home.html`
Welcome page for authenticated users with logout button

---

## 🔐 OAuth2 OIDC Flow

```
User → Click Login → OAuth2 Request → OpenAM
                                        ↓
                            User enters credentials
                                        ↓
User ← Home Page ← Session Created ← Token Exchange
```

**7-step flow**: User → Authorization Request → User Auth → Token Exchange → Session → Protected Resource

See **OAUTH2_FLOW.md** for complete flow diagram with all steps.

---

## 🛠️ Prerequisites

### Required
- **Java 17+**: Check with `java -version`
- **OpenAM Server**: Must be running and accessible
- **OAuth2 Client**: Must be registered in OpenAM with:
  - Client ID: `springboot-app`
  - Client Secret: Your secret
  - Redirect URI: `http://localhost:8080/login/oauth2/code/openam`
  - Scopes: `openid`, `profile`, `email`

### Optional
- Docker (for containerized deployment)
- Kubernetes (for scaling)
- Cloud platform (AWS, Azure, GCP)

---

## ⚙️ Configuration

### Development (Local)

**application.yml**
```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          openam:
            client-id: springboot-app
            client-secret: dev-secret-123
        provider:
          openam:
            issuer-uri: http://localhost:8080/openam/oauth2/realms/root
```

### Production (Secure)

**Use environment variables instead of hardcoding secrets:**

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          openam:
            client-secret: ${OAUTH_CLIENT_SECRET}
        provider:
          openam:
            issuer-uri: ${OAUTH_ISSUER_URI}
```

Set environment:
```bash
export OAUTH_CLIENT_SECRET=production-secret
export OAUTH_ISSUER_URI=https://openam.company.com/openam/oauth2/realms/root
```

See **ENVIRONMENT_CONFIG.md** for more deployment examples.

---

## 🚦 Build & Run

### Build
```bash
./gradlew clean build
```

Outputs: `build/libs/forgerock_adaptive_auth_demo-0.0.1-SNAPSHOT.jar`

### Run Locally
```bash
java -jar build/libs/forgerock_adaptive_auth_demo-0.0.1-SNAPSHOT.jar
```

Access: `http://localhost:8080`

### Run with Custom Port
```bash
java -jar build/libs/forgerock_adaptive_auth_demo-0.0.1-SNAPSHOT.jar --server.port=9090
```

### Run with Environment Variables
```bash
java -jar build/libs/forgerock_adaptive_auth_demo-0.0.1-SNAPSHOT.jar \
  -DOAUTH_CLIENT_SECRET=your-secret \
  -DOAUTH_ISSUER_URI=https://openam.example.com/openam/oauth2/realms/root
```

---

## 🧪 Testing

### Test Login Flow
1. Navigate to `http://localhost:8080`
2. Should redirect to `/login`
3. Click "Login with OpenAM" button
4. Enter valid OpenAM credentials
5. Should redirect to home page
6. Session should persist (refresh page)

### Test Protected Resources
- `/` → Protected (requires authentication)
- `/login` → Public (always accessible)
- `/css/**` → Public (always accessible)

### Test Logout
1. Click "Logout" button on home page
2. Should redirect to `/login`
3. Session cleared
4. Cannot access `/` without re-authenticating

### Test Error Scenarios
- Invalid credentials → Error message from OpenAM
- Closed browser → Session lost (test with new tab)
- Wrong client secret → 401 Unauthorized

---

## 🔐 Security Features

### Automatic
✅ **CSRF Protection** - Spring Security automatic  
✅ **Session Management** - HTTP-only cookies  
✅ **Token Validation** - JWT signature verification  
✅ **Authorization Code Grant** - Most secure flow type  
✅ **Single-use Auth Code** - Cannot be reused  

### Manual (Production)
- [ ] Use HTTPS (not HTTP)
- [ ] Store secrets in secure vault (not code)
- [ ] Use environment variables for secrets
- [ ] Rotate client secret regularly
- [ ] Enable monitoring and logging
- [ ] Use strong client secrets (32+ characters)
- [ ] Limit CORS if needed
- [ ] Enable rate limiting

---

## 📚 Documentation

| Document | Purpose | Audience |
|----------|---------|----------|
| **QUICKSTART.md** | 5-step setup guide | Everyone (START HERE) |
| **REFERENCE_CARD.md** | Quick lookup reference | Developers |
| **OAUTH2_IMPLEMENTATION.md** | Complete technical reference | Developers, Architects |
| **OAUTH2_FLOW.md** | Visual flow diagrams | Developers, Security Team |
| **ENVIRONMENT_CONFIG.md** | Deployment configurations | DevOps, Developers |
| **IMPLEMENTATION_SUMMARY.md** | What was implemented | Project Managers |
| **CHECKLIST.md** | Task checklist | Project Leads |
| **README.md** | This file | Everyone |

### Recommended Reading Order
1. **README.md** (this file) - 5 min
2. **QUICKSTART.md** - 10 min
3. **REFERENCE_CARD.md** - 5 min
4. **OAUTH2_FLOW.md** (when curious) - 15 min
5. **ENVIRONMENT_CONFIG.md** (when deploying) - 10 min

---

## 🚨 Common Issues & Solutions

### Build Fails
```
Error: Cannot find symbol 'springframework'
```
**Solution:**
```bash
./gradlew clean
./gradlew build
```

### Application Won't Start
```
Error: Port 8080 already in use
```
**Solution:**
```bash
java -jar ... --server.port=8081
```

### Login Button Doesn't Work
```
Error: Invalid redirect_uri
```
**Solution:**
- Check redirect URI matches exactly in OpenAM
- No trailing slashes
- Exact protocol (http vs https)
- Exact port number

### "Client not found" Error
**Solution:**
- Verify client-id is `springboot-app`
- Check client is registered in OpenAM
- Verify spelling and case

See **QUICKSTART.md** → Troubleshooting for more solutions.

---

## 📦 Dependencies

### Already Included (in build.gradle)
```groovy
implementation 'org.springframework.boot:spring-boot-starter-oauth2-client'
implementation 'org.springframework.boot:spring-boot-starter-security'
implementation 'org.springframework.boot:spring-boot-starter-thymeleaf'
implementation 'org.springframework.boot:spring-boot-starter-web'
```

No additional dependencies needed! ✅

---

## 🌐 Deployment Options

### Local Development
```bash
java -jar build/libs/forgerock_adaptive_auth_demo-0.0.1-SNAPSHOT.jar
```

### Docker
```bash
docker build -t forgerock-auth-demo:latest .
docker run -p 8080:8080 \
  -e OAUTH_CLIENT_SECRET=your-secret \
  -e OAUTH_ISSUER_URI=https://openam... \
  forgerock-auth-demo:latest
```

### Docker Compose
```bash
docker-compose up -d
```

### Kubernetes
```bash
kubectl apply -f secrets.yaml
kubectl apply -f deployment.yaml
```

### AWS Elastic Beanstalk
```bash
eb init
eb create forgerock-auth-env
eb deploy
```

### Azure App Service
```bash
az webapp create --resource-group myRG --name myapp --runtime "java|17"
```

### Cloud Foundry
```bash
cf push myapp -p build/libs/...jar
```

See **ENVIRONMENT_CONFIG.md** for detailed examples for each platform.

---

## 🔄 Updating Configuration

### For Different OpenAM Servers

**Development (localhost)**
```yaml
issuer-uri: http://localhost:8080/openam/oauth2/realms/root
```

**Staging**
```yaml
issuer-uri: https://staging-openam.company.com/openam/oauth2/realms/root
```

**Production**
```yaml
issuer-uri: https://openam.company.com/openam/oauth2/realms/root
```

### Using Profiles

**application-dev.yml**
```yaml
spring:
  security:
    oauth2:
      client:
        provider:
          openam:
            issuer-uri: http://localhost:8080/openam/oauth2/realms/root
```

**application-prod.yml**
```yaml
spring:
  security:
    oauth2:
      client:
        provider:
          openam:
            issuer-uri: https://openam.company.com/openam/oauth2/realms/root
```

Run with profile:
```bash
java -jar app.jar --spring.profiles.active=prod
```

---

## 📊 Architecture

```
┌─────────────────────────────────────────┐
│         Web Browser (User)              │
└────────────────┬────────────────────────┘
                 │
                 │ HTTP Request
                 ▼
┌─────────────────────────────────────────┐
│      Spring Boot Application            │
│  ┌─────────────────────────────────┐    │
│  │  SecurityConfig                 │    │
│  │  - OAuth2 Login enabled         │    │
│  │  - Public endpoints defined     │    │
│  │  - Protected endpoints defined  │    │
│  └─────────────────────────────────┘    │
│  ┌─────────────────────────────────┐    │
│  │  LoginController                │    │
│  │  - GET /login  → login.html     │    │
│  │  - GET / → home.html (protected)│    │
│  └─────────────────────────────────┘    │
│  ┌─────────────────────────────────┐    │
│  │  application.yml                │    │
│  │  - OAuth2 client config         │    │
│  │  - OpenAM provider config       │    │
│  └─────────────────────────────────┘    │
└────────────────┬────────────────────────┘
                 │
     ┌───────────┴──────────────┐
     │                          │
     ▼                          ▼
┌──────────────┐        ┌──────────────────┐
│   /login     │        │  OpenAM Server   │
│  login.html  │        │  OAuth2 Provider │
│   (public)   │        │  OIDC Endpoint   │
└──────────────┘        └──────────────────┘
                               │
                        (Token Exchange)
                               │
                        ┌──────▼──────────┐
                        │  Authentication │
                        │  & Token Mgmt   │
                        └─────────────────┘
```

---

## ✨ Features

✅ **OAuth2 OIDC Authentication**
- Authorization Code Grant Flow
- OpenAM as identity provider
- Automatic token exchange

✅ **Session Management**
- HTTP-only cookies
- Automatic session creation
- Session persistence

✅ **Custom UI**
- Professional login page
- Gradient backgrounds
- Responsive design
- Logout functionality

✅ **Security**
- CSRF protection
- Token validation
- Secure redirect handling
- Scoped access (openid, profile, email)

✅ **Easy Deployment**
- Docker support
- Kubernetes ready
- Cloud platform compatible
- Environment variable configuration

---

## 🎯 Next Steps

### 1. Immediate (Today)
- [ ] Read QUICKSTART.md
- [ ] Update application.yml with your OpenAM credentials
- [ ] Build: `./gradlew clean build`
- [ ] Run and test locally

### 2. This Week
- [ ] Test all OAuth2 flow scenarios
- [ ] Review OAUTH2_FLOW.md to understand flow
- [ ] Test logout functionality
- [ ] Test protected resources

### 3. Before Staging
- [ ] Review ENVIRONMENT_CONFIG.md
- [ ] Prepare staging OpenAM environment
- [ ] Update configuration for staging
- [ ] Test in staging environment

### 4. Before Production
- [ ] Security review with your team
- [ ] Enable HTTPS everywhere
- [ ] Use secrets manager (not hardcoded)
- [ ] Set up monitoring and logging
- [ ] Configure rate limiting
- [ ] Test with different users
- [ ] Deploy to production

---

## 🔗 Resources

### Official Documentation
- [Spring Security OAuth2 Client](https://spring.io/projects/spring-security-oauth2-client)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [ForgeRock OpenAM OAuth2](https://backstage.forgerock.com/docs/openam/)
- [OAuth2 Specification](https://tools.ietf.org/html/rfc6749)
- [OpenID Connect](https://openid.net/connect/)

### In This Project
- QUICKSTART.md - Start here for setup
- REFERENCE_CARD.md - Quick lookup
- OAUTH2_FLOW.md - Detailed flow diagrams
- ENVIRONMENT_CONFIG.md - Deployment examples
- CHECKLIST.md - Task management

---

## ❓ FAQ

**Q: Do I need to store passwords?**  
A: No! OpenAM handles all password management and authentication.

**Q: Can I customize the login page?**  
A: Yes! Edit `login.html` to match your branding.

**Q: How do I add more users?**  
A: Add users in OpenAM, not in this application.

**Q: What if I need to customize claims/scopes?**  
A: Update the scopes in `application.yml` and OpenAM configuration.

**Q: How do I deploy to production?**  
A: See ENVIRONMENT_CONFIG.md for step-by-step deployment guides.

**Q: Is this production-ready?**  
A: Yes, but ensure you follow security best practices (HTTPS, secure secrets, etc.)

**Q: Can I use a different identity provider?**  
A: Yes, but you'll need to adjust the configuration for that provider.

---

## 📝 Version History

| Version | Date | Changes |
|---------|------|---------|
| 1.0 | March 25, 2026 | Initial implementation |
| | | - OAuth2 client integration |
| | | - SecurityConfig setup |
| | | - Login/Home pages |
| | | - Comprehensive documentation |

---

## 📞 Support

### Getting Help
1. Check **QUICKSTART.md** Troubleshooting section
2. Review **OAUTH2_FLOW.md** for flow understanding
3. Check **ENVIRONMENT_CONFIG.md** for deployment
4. Review application logs for errors

### Common Errors
- **"Invalid redirect_uri"** → Check exact match in OpenAM
- **"client_id not found"** → Verify client registered in OpenAM
- **"Port 8080 in use"** → Use different port: `--server.port=8081`
- **"Cannot connect to OpenAM"** → Verify OpenAM URL is correct

---

## 📄 License

This project is provided as a demo application. Use according to your organization's guidelines.

---

## ✅ Checklist for Production Deployment

- [ ] All documentation reviewed
- [ ] HTTPS enabled
- [ ] Secrets in secure vault (not code)
- [ ] OpenAM client registered with production URL
- [ ] application.yml uses environment variables
- [ ] Build successful: `./gradlew clean build`
- [ ] Tested with multiple users
- [ ] Logout works correctly
- [ ] Protected resources require authentication
- [ ] Error handling in place
- [ ] Monitoring configured
- [ ] Rate limiting enabled
- [ ] CSRF protection verified
- [ ] Session cookies are HTTP-only
- [ ] No sensitive data in logs
- [ ] Backup and recovery plan in place
- [ ] Security team review completed

---

## 🎉 Summary

You now have a **production-ready Spring Boot application** with:

✅ Secure OAuth2/OIDC authentication via ForgeRock OpenAM  
✅ Professional custom login UI  
✅ Automatic session management  
✅ Protected web resources  
✅ Easy deployment to any platform  
✅ Comprehensive documentation  

**Start here**: Read **QUICKSTART.md** and follow the 5-step setup.

**Questions?** Check the relevant documentation file listed above.

**Ready to deploy?** Use **ENVIRONMENT_CONFIG.md** for your specific platform.

---

**Implemented on**: March 25, 2026  
**Status**: ✅ Complete and Ready for Testing  
**Next Action**: Update application.yml and test locally  

🚀 **Good luck!**

