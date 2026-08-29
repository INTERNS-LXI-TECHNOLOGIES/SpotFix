# Google OAuth Setup Guide for SpotFix

This document explains how Google authentication was set up in this project, how it works, and why each piece matters.

## 1. What OAuth is

OAuth 2.0 is an authorization framework that allows a user to log in to an application using another trusted provider, such as Google, without giving the application the user's Google password.

The app does not receive the user's password directly. Instead:

1. The user clicks "Continue with Google".
2. The app redirects the browser to Google's login screen.
3. Google asks the user to approve access.
4. Google redirects back to the app with an authorization code or token.
5. The app exchanges that code for user information and creates its own session or JWT.

This is how social login works in modern web apps.

## 2. Why this project needed the Google OAuth config

Before the setup, the backend was configured as a JWT-based API only. It had login for username/password and JWT generation, but no Spring OAuth2 client registration for Google.

Because of that:

- `/oauth2/authorization/google` did not exist as a valid Spring endpoint
- the frontend link to Google was pointing to a route the backend had not configured
- there was no Google client configuration in the application properties

The project needed three things:

1. Spring Security OAuth2 client support
2. Google registration configuration
3. OAuth endpoints opened for public access

---

## 3. The backend configuration added

### Security configuration update

In `SecurityConfiguration.java`, the app now permits the OAuth endpoints and enables OAuth2 login:

```java
.requestMatchers("/oauth2/**").permitAll()
.requestMatchers("/login/oauth2/code/**").permitAll()
.oauth2Login(withDefaults())
```

This tells Spring Security:

- allow public access to the OAuth begin and callback endpoints
- enable the OAuth2 login flow

### Google registration config in `application.yml`

This was added:

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: ${GOOGLE_CLIENT_ID:}
            client-secret: ${GOOGLE_CLIENT_SECRET:}
            redirect-uri: "{baseUrl}/login/oauth2/code/{registrationId}"
            scope:
              - openid
              - profile
              - email
        provider:
          google:
            authorization-uri: https://accounts.google.com/o/oauth2/v2/auth
            token-uri: https://oauth2.googleapis.com/token
            user-info-uri: https://openidconnect.googleapis.com/v1/userinfo
            user-name-attribute: sub
```

This tells Spring:

- which provider is Google
- which client ID and secret to use
- where to redirect after the user signs in
- which scopes are requested from Google

The values are loaded from environment variables:

```bash
GOOGLE_CLIENT_ID
GOOGLE_CLIENT_SECRET
```

This is the safest approach because secrets should not be hardcoded in source code.

---

## 4. How the OAuth flow works in this app

### Step 1: User clicks login button

The frontend login form now sends the user to:

```ts
const GOOGLE_AUTH_URL = `${API_BASE_URL}/oauth2/authorization/google`;
```

This request goes to the backend.

### Step 2: Backend starts Google OAuth flow

Spring Security sees the request to `/oauth2/authorization/google` and uses the Google registration entries from the config to build the Google authorization URL.

### Step 3: User signs in with Google

The browser is redirected to Google.
Google asks for consent:

- profile
- email
- openid

### Step 4: Google redirects back

After the user approves, Google redirects to:

```text
http://localhost:8080/login/oauth2/code/google
```

This is the callback endpoint the app is listening for.

### Step 5: Spring exchanges the code

Spring Security receives the authorization code and calls Google's token endpoint to exchange it for tokens.

### Step 6: User info is loaded

The app loads the user information from Google's user-info endpoint.

### Step 7: App creates its own authentication result

At this point, the app can:

- create a user record if it doesn't exist
- map Google profile values to local user fields
- create a JWT for the app's own API
- store session info or return authenticated state

---

## 5. Why this is different from the normal username/password login

The project already has a custom JWT login flow in `AuthenticateController`:

```java
@PostMapping("/authenticate")
public ResponseEntity<JWTToken> authorize(@Valid @RequestBody LoginVM loginVM)
```

This authenticates using the local credentials and creates a JWT using:

```java
this.jwtEncoder.encode(...)
```

That is a standard app-owned login method.

Google OAuth is different because authentication is delegated to Google. The app trusts Google as the identity provider instead of checking username/password directly.

---

## 6. Security lessons

### OAuth is not authentication by itself

OAuth is mainly an authorization framework. In modern usage, it is often paired with OpenID Connect (OIDC) for identity.

- OAuth 2.0 = delegated authorization
- OpenID Connect = identity layer on top of OAuth
- Google uses OIDC for login

### Do not expose secrets in code

The configuration uses environment variables:

```bash
export GOOGLE_CLIENT_ID=your-client-id
export GOOGLE_CLIENT_SECRET=your-client-secret
```

This prevents secret leakage in Git repositories.

### Redirect URIs must match exactly

Google OAuth requires the redirect URI to match exactly the registered URL. If the app runs on a different host or port, the callback must be configured in the Google developer console.

### Always validate scopes

Only request scopes that are needed. In this setup:

- `openid`
- `profile`
- `email`

These are common and appropriate.

---

## 7. How to run it for real

You must add the Google OAuth credentials in your backend environment before running the app.

Backend-only environment example:

```bash
export GOOGLE_CLIENT_ID=your_google_client_id_here
export GOOGLE_CLIENT_SECRET=your_google_client_secret_here
export FRONTEND_URL=http://localhost:3000
```

If you are using a local `.env` file in the project root, keep it outside source control and include only backend values:

```bash
GOOGLE_CLIENT_ID=your_google_client_id_here
GOOGLE_CLIENT_SECRET=your_google_client_secret_here
FRONTEND_URL=http://localhost:3000
```

Do not put `GOOGLE_CLIENT_SECRET` in the frontend app. The frontend should only know the API base URL, such as:

```bash
NEXT_PUBLIC_API_URL=http://localhost:8080
```

Then start the app:

```bash
cd backend/SpotFix
./mvnw spring-boot:run
```

Now the frontend login button should redirect to:

```text
http://localhost:8080/oauth2/authorization/google
```

Then Google will handle the login and redirect back to the app.

---

## 8. Important note about production

For real production use, you should also:

- create a user service that maps Google users to local users
- handle first-time sign-in or user registration
- store roles/permissions from the authenticated principal
- secure the redirect URI and callback URL
- use HTTPS in production
- configure environment-specific settings for dev and prod

---

## 9. Summary

The project was missing the core OAuth2 client configuration for Google. The app is now prepared for the Google login flow by:

- exposing the proper Spring OAuth endpoints
- enabling `oauth2Login`
- registering Google as the OAuth provider
- updating the frontend Google button to use the same backend API base URL

This is the correct foundation for social login and helps you understand how modern OAuth and security work in real Spring Boot applications.

## 10. Redirect target after Google login

The backend now redirects successful Google authentication to the frontend home page via `FRONTEND_URL`.

Default behavior:

```text
http://localhost:3000/home-page
```

This is handled server-side in the backend OAuth success handler, so no frontend login code change is needed for the redirect itself.
