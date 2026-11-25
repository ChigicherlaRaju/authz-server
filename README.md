# <center>Spring Boot OAuth 2.1 Authorization Server

A local OAuth 2.1 & OpenID Connect (OIDC) 1.0 Authorization Server built with Spring Boot and Spring Security.

#### Prerequisites & Startup

1. Configure `application.yaml` with client settings, redirect URIs (including Postman's callback `https://pstmn.io`), and unique client secrets.
2. Start the application on port `9000`.
3. Verify server metadata at: `http://localhost:9000/.well-known/openid-configuration`

---

## Core Flows & Usage

* **Authorization Code Flow (PKCE):** Request a code via `/oauth2/authorize`, authenticate with default credentials (`user` / `password`), and exchange the code at `/oauth2/token` using `curl` or Postman.
* **Machine-to-Machine (`client_credentials`):** Request non-interactive access tokens using `oidc-client`.
* **Token Lifecycle:** Support for refreshing, fetching user info (`/userinfo`), introspecting tokens (`/oauth2/introspect`), and revoking tokens (`/oauth2/revoke`).

---


#### 1. How to Get an Access Token Using a Browser (Authorization Code + PKCE)

OAuth 2.1 uses a two-step flow requiring PKCE.

##### Step 1: Request the Authorization Code
Navigate in your browser to the authorization endpoint with appropriate parameters (`response_type=code`, `client_id=oidc-client`, `scope=openid profile`, `redirect_uri`, `code_challenge`, and `code_challenge_method=S256`).


##### Step 2: Log In & Copy the Code
1. Log in with credentials (e.g., `user` / `password`).
2. Capture the returned `code` parameter from the redirect URI.

##### Sample Request:
```curl
http://localhost:9000/oauth2/authorize?response_type=code&client_id=oidc-client&scope=openid%20profile&redirect_uri=http://localhost:8080/login/oauth2/code/oidc-client&code_challenge=E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM&code_challenge_method=S256
```

##### Sample Response:
```curl
http://localhost:8080/login/oauth2/code/oidc-client?code=QB2W79pAJGl_ZOev8C7nNlAgULvhXRJfqXSfOv5xd6i7xsfCvSM9rLOF_tnpwe72ijxoIXCWvwWKi3r2ikj2IfyNjiVWO8cmwX2Ve2kFgIgNgUno4CluM7DIEtIFULJf
```

##### Step 3: Exchange the Code for Tokens
Send a `POST` request to `/oauth2/token` using `curl` with `grant_type=authorization_code`, the retrieved `code`, `redirect_uri`, and `code_verifier`. The server responds with `access_token`, `refresh_token`, and `id_token`.

##### Example:
```curl
curl -X POST http://localhost:9000/oauth2/token \
  -u oidc-client:oidc-secret \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=authorization_code" \
  -d "code=QB2W79pAJGl_ZOev8C7nNlAgULvhXRJfqXSfOv5xd6i7xsfCvSM9rLOF_tnpwe72ijxoIXCWvwWKi3r2ikj2IfyNjiVWO8cmwX2Ve2kFgIgNgUno4CluM7DIEtIFULJf" \
  -d "redirect_uri=http://localhost:8080/login/oauth2/code/oidc-client" \
  -d "code_verifier=dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"
```

##### Sample Response:

```json
{
  "access_token": "eyJraWQiOiIzMjAwNTQwMy0wNTNkLTRlMzItYjE0Ni04ZjBmOGNkOTYyNWUiLCJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ1c2VyIiwiYXVkIjoib2lkYy1jbGllbnQiLCJuYmYiOjE3OTU0NDYwNzcsInNjb3BlIjpbIm9wZW5pZCIsInByb2ZpbGUiXSwiaXNzIjoiaHR0cDovL2xvY2FsaG9zdDo5MDAwIiwiZXhwIjoxNzk1NDQ2Mzc3LCJpYXQiOjE3OTU0NDYwNzcsImp0aSI6ImYzZDRlMmJlLWQ2NzgtNGQ1Ny1iNDE4LTY3MjQyMWQxNGIwMSJ9.YBXOwLU65J7wXGhx-h9Q3Rs4pnIXGAbyCVsNszYIONnbwY8NLdC_FSX0_jn5X_RRLJo41i2PSqriZ8sOFo-18BsItmKjtgDGzq-5Jo9qlg7zw7QEl53v5FdxhOkWVdrfZdZYQYZckcwkdvkhjwnNnrWU4xKFHY0JHD2gdCYOFLsCvkUBvJ-JpYab3ITc6H6bSFGKhJ_3qMTF8Dc-wBdF_YQGa9ap8D1JK4Sc0b6uEuEvmXLJa1xDpoMSB06WkaiuAZosXOjmxQbn5EfhcvP6CRI0rZ-iYtlrazdG0jQvAsCwnYjTTs25k2vZfTWMfzoT9hwdcAn5cYF6kRLBdlYtMQ",
  "refresh_token": "bsG0PoTCojA1AhHnE19QdyblfaZMVOP60e21Cl5fLqs_D0hUDaMGXu-DgE7ZirR31JZjzAY6ygdLqi8FDqdg6LIYX9RB8XPKPbfDHhcRdCOkztFvThoycGPq1DBABN7b",
  "scope": "openid profile",
  "id_token": "eyJraWQiOiIzMjAwNTQwMy0wNTNkLTRlMzItYjE0Ni04ZjBmOGNkOTYyNWUiLCJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ1c2VyIiwiYXVkIjoib2lkYy1jbGllbnQiLCJhenAiOiJvaWRjLWNsaWVudCIsImF1dGhfdGltZSI6MTc5NTQ0MzYxNiwiaXNzIjoiaHR0cDovL2xvY2FsaG9zdDo5MDAwIiwiZXhwIjoxNzk1NDQ3ODc3LCJpYXQiOjE3OTU0NDYwNzcsImp0aSI6IjhlZTY2ZTRlLTNiNjctNDgxMS1hZGJkLTYyMDJlNTc4ZmM1YyIsInNpZCI6InMzWXdFMEtxVWVhckZFMU5aeHB1eFVNZTdvUGlXNmlKNjFwWXVwTkxKSkUifQ.enKl3a3Z0K4wuQIydYecrcD5cXei2cqLQVaNINHdEhML9Gbl5BrkmvhywJFm_MiaU1QxBTY9L7KOatMjwAzi4EBMxKVBC7_6dbrdhZ25yD53707fuDsgp74P8gal7Sc0FDL2ouu2A8NXYKjT97jgwI4JT6SRCKznfGSGVRWxNJJtt9dwIUvXbMz44XgWv5aGtmqIniCaX8AJTBdUfcAHpGXLd1CFsQvPTydlxEdFwP0bKQ5XLLz5KNfXgDseUov61TkadJ7ew4zAl_32O1OvNO14CfZ1gKvWog42SbeYpb9jUly1IAsatxB8N2_7uZHVroE_h-3n64ydlJq3p23zxQ",
  "token_type": "Bearer",
  "expires_in": 299
}
```

---

#### 2. Machine-to-Machine Access Token (`client_credentials`)

For service-to-service communication without user interaction, use the `client_credentials` grant type:

##### Example #1:
```bash
curl --location 'http://localhost:9000/oauth2/token' \
  --header 'Content-Type: application/x-www-form-urlencoded' \
  -u login-client:login-secret \
  --data-urlencode 'grant_type=client_credentials' \
  --data-urlencode 'scope=openid profile'
```
##### Example #2:
```curl
curl -X POST login-client:login-secret@localhost:9000/oauth2/token -d "grant_type=client_credentials" -d "scope=openid profile"
```

---

#### 3. One-Click Token Generation from Postman

Postman automates the PKCE and authorization code flow.

##### Step 1: Configure Authorization in Postman
1. Go to the **Authorization** tab in Postman and select **Auth Type: `OAuth 2.0`**.
2. Set **Grant Type** to `Authorization Code (With PKCE)` and check **Authorize using browser** (Callback URL: `https://pstmn.io`).
3. Fill in the Auth URL (`http://localhost:9000/oauth2/authorize`), Access Token URL (`http://localhost:9000/oauth2/token`), Client ID (`oidc-client`), Client Secret (`oidc-secret`), and Scope (`openid profile`).

##### Step 2: Fetch & Use the Token
1. Click **Get New Access Token**, authenticate in the browser, and allow the redirect back to Postman.
2. Click **Use Token** to attach the bearer token to your requests.

---

#### Useful Endpoints Reference

| Endpoint | Method | Purpose |
| :--- | :---: | :--- |
| `/.well-known/openid-configuration` | `GET` | OIDC discovery metadata |
| `/oauth2/authorize` | `GET` | User authentication & authorization code request |
| `/oauth2/token` | `POST` | Exchange code, refresh token, or client credentials for tokens |
| `/oauth2/jwks` | `GET` | Public JWK keys used by Resource Servers to verify JWT signatures |
| `/userinfo` | `GET` | Fetch authenticated user claims (requires `Bearer <access_token>`) |
| `/oauth2/introspect` | `POST` | Check token active status and metadata |
| `/oauth2/revoke` | `POST` | Revoke an active access or refresh token |

---
