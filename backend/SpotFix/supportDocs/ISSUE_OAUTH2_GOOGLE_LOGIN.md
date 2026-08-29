# Issue: Implement Google OAuth2 Login with JWT Token Flow

## Summary
Add Google OAuth2 authentication to the SpotFix application, allowing users to sign in with their Google accounts. On successful authentication, the backend creates/links a local user account and returns a JWT token to the frontend via redirect.

## Status
✅ **Backend Implementation Complete** - Ready for frontend integration

---

## Backend Changes Made

### 1. Security Configuration (`SecurityConfiguration.java`)
- Configured OAuth2 login with custom `OAuth2AuthenticationSuccessHandler`
- Permitted `/oauth2/**` and `/login/oauth2/code/**` endpoints
- Enabled JWT resource server for token validation

### 2. OAuth2 Success Handler (`OAuth2AuthenticationSuccessHandler.java`)
Handles the complete OAuth2 flow:
- Extracts user info from Google (email, given_name, family_name, picture)
- Finds existing user by email **OR** creates new user:
  - Generates unique login from email prefix
  - Sets activated=true (Google users are pre-verified)
  - Assigns ROLE_USER authority
  - Stores random password hash (required by DB schema)
- Generates JWT token via `JwtService`
- Redirects to `${frontendUrl}/oauth2/callback?token=<JWT>`

### 3. Configuration Properties
- `application.yml`: Added `application.frontend-url` (default: `http://localhost:3000`)
- `ApplicationProperties.java`: Added `frontendUrl` binding
- Environment variables: `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, `FRONTEND_URL`

### 4. Google Cloud Console Setup Required
```
Authorized redirect URI: http://localhost:8080/login/oauth2/code/google
Scopes: openid, profile, email
```

---

## Frontend Integration Required

### Callback Route: `/oauth2/callback`
The frontend **must** implement this route to complete the flow:

```javascript
// Example React/Vue route handler
const handleOAuth2Callback = () => {
  const urlParams = new URLSearchParams(window.location.search);
  const token = urlParams.get('token');
  
  if (token) {
    // Store JWT token
    localStorage.setItem('auth_token', token);
    // Or set in httpOnly cookie via API call
    
    // Clean URL and redirect to app
    window.history.replaceState({}, document.title, '/home-page');
    window.location.href = '/home-page';
  } else {
    // Handle error - redirect to login with error message
    window.location.href = '/login?error=oauth_failed';
  }
};
```

### Login Button
Add "Login with Google" button linking to:
```
http://localhost:8080/oauth2/authorization/google
```

---

## Testing the Flow

### 1. Start Backend
```bash
cd backend/SpotFix
export GOOGLE_CLIENT_ID="your-client-id"
export GOOGLE_CLIENT_SECRET="your-client-secret"
export FRONTEND_URL="http://localhost:3000"
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### 2. Test OAuth2 Flow
1. Open browser to `http://localhost:8080/oauth2/authorization/google`
2. Complete Google consent
3. Should redirect to `http://localhost:3000/oauth2/callback?token=<JWT>`
4. Frontend captures token, stores it, redirects to home

### 3. Verify JWT Works
```bash
# Use token to call protected API
curl -H "Authorization: Bearer <TOKEN>" http://localhost:8080/api/account
```

---

## Files Modified

| File | Purpose |
|------|---------|
| `backend/SpotFix/src/main/java/com/diviso/spot_fix/config/SecurityConfiguration.java` | OAuth2 login config |
| `backend/SpotFix/src/main/java/com/diviso/spot_fix/security/OAuth2AuthenticationSuccessHandler.java` | Success handler with user creation + JWT |
| `backend/SpotFix/src/main/java/com/diviso/spot_fix/config/ApplicationProperties.java` | Frontend URL property |
| `backend/SpotFix/src/main/resources/config/application.yml` | Frontend URL config |

---

## Acceptance Criteria
- [x] Backend OAuth2 flow implemented
- [x] Google user → local user mapping works
- [x] JWT token generated on success
- [x] Redirect to frontend with token
- [ ] Frontend `/oauth2/callback` route implemented
- [ ] Frontend "Login with Google" button added
- [ ] End-to-end flow tested
- [ ] Error handling for missing email, duplicate accounts

---

## Related
- `GOOGLE_OAUTH_SETUP.md` - Detailed setup guide
- Spring Security OAuth2 Client documentation
- JHipster OAuth2 configuration guide