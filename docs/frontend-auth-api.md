# Frontend Authentication and Authorization API

Base URL for local Docker Compose: `http://localhost:8080/api/v1`

All bodies and responses use JSON unless noted. Auth and admin endpoints return their DTOs/entities directly. Customer endpoints return the wrapper formats shown below.

## Local Setup

Set the following environment values before `docker compose up --build`:

```bash
export LOS_AUTH_BOOTSTRAP_PASSWORD='LocalOnly-Admin-Password-2026!'
export LOS_AUTH_JWT_SECRET="$(openssl rand -base64 32)"
export SPRING_MAIL_HOST='smtp.example.test'
export SPRING_MAIL_PORT='587'
export SPRING_MAIL_USERNAME='local-smtp-user'
export SPRING_MAIL_PASSWORD='local-smtp-password'
docker compose up --build
```

Use a disposable SMTP sandbox for local testing. The sample credentials above are examples only. The bootstrap username and email default to `admin` and `admin@localhost`; override with `LOS_AUTH_BOOTSTRAP_USERNAME` and `LOS_AUTH_BOOTSTRAP_EMAIL`. Bootstrap seeding creates/updates the `ADMIN` role and adds its standard permissions, but it does not overwrite the password on an already-existing account.

If the application is run outside Docker, configure the same values in the environment. The URL prefix `/api/v1` comes from `server.servlet.context-path`.

## Frontend Session Rules

1. Call login with username or email and password.
2. Keep the access token in memory where practical; send it as `Authorization: Bearer <accessToken>` to protected endpoints. The access token lasts 15 minutes by default.
3. Keep the refresh token in a secure, HttpOnly cookie where the frontend architecture permits. Do not log either token. Refresh tokens rotate on every successful refresh and last 30 days by default.
4. On `401`, try refresh once. If refresh fails, clear the session and send the user to login. On `403`, show an authorization error; refresh will not grant missing permissions.
5. After logout, clear local tokens. Logout revokes the current server session.
6. A fifth wrong password locks the account and sends a code to the registered email. The lock lasts 15 minutes by default, but a valid OTP can unlock it immediately. OTPs expire after 10 minutes and have at most five guesses.

`deviceName` is optional UI/device metadata. `location` is optional and is client-reported; do not treat it as verified location. The server captures the request's remote IP and User-Agent. If deploying behind a reverse proxy, configure trusted proxy handling before using forwarded IP headers; this implementation does not trust arbitrary `X-Forwarded-For` values.

## Authentication API

### Login

`POST /auth/login` (public)

```json
{
  "username": "admin",
  "password": "LocalOnly-Admin-Password-2026!",
  "deviceName": "Chrome on macOS",
  "location": "Accra, Ghana"
}
```

Example `200` response:

```json
{
  "tokenType": "Bearer",
  "accessToken": "<signed-jwt>",
  "refreshToken": "<opaque-refresh-token>",
  "accessTokenExpiresAt": "2026-12-01T12:15:00Z",
  "userId": "<uuid>",
  "username": "admin",
  "roles": ["ADMIN"],
  "permissions": ["AUTHORIZATION:WRITE", "CUSTOMER:READ", "CUSTOMER:WRITE"]
}
```

The date and tokens are examples. Login accepts either the username or registered email in the `username` field. Invalid credentials return `401`; a locked account returns `423`; excessive failed attempts from one IP return `429`.

### Refresh

`POST /auth/refresh` (public; possession of a valid refresh token is required)

```json
{
  "refreshToken": "<refresh-token-from-login>"
}
```

Response shape matches login. Replace both saved tokens with the returned values; the prior refresh token is invalidated as part of rotation.

### Verify OTP

`POST /auth/verify-otp` (public)

```json
{
  "username": "admin",
  "otp": "123456"
}
```

Example response:

```json
{
  "message": "Account verified and unlocked"
}
```

The OTP above is a placeholder. Retrieve the actual OTP from the configured SMTP test inbox. An invalid or expired OTP returns `400`.

### Resend OTP

`POST /auth/resend-otp` (public)

```json
{
  "username": "admin"
}
```

Response: `202 Accepted` with `{ "message": "Verification code sent" }`. Resend is limited to once per 60 seconds.

### Logout

`POST /auth/logout` (authenticated)

Header: `Authorization: Bearer <accessToken>`

Response: `204 No Content`. The access token's session is revoked and its refresh token cannot be used again.

## Admin API

Every admin route below requires `Authorization: Bearer <accessToken>` with the `AUTHORIZATION:WRITE` permission. All routes are under `/admin`.

### List Users, Roles, and Permissions

- `GET /admin/users`
- `GET /admin/roles`
- `GET /admin/permissions`

Each returns a JSON array. User responses include role IDs and account state; never display or log password hashes. The `passwordHash`, OTP hash, and OTP expiry are excluded from JSON serialization.

### Create Permission

`POST /admin/permissions`

```json
{
  "code": "LOAN_APPLICATION:READ",
  "resource": "LOAN_APPLICATION",
  "action": "READ",
  "description": "View loan applications"
}
```

Codes are normalized to uppercase. A duplicate code returns `409`.

### Create Role

`POST /admin/roles`

```json
{
  "name": "LOAN_OFFICER",
  "description": "Review loan applications",
  "permissionIds": ["<permission-uuid>"]
}
```

Use IDs returned from `GET /admin/permissions`. An empty or omitted `permissionIds` set creates a role without permissions. A missing referenced ID returns `400`.

### Create User

`POST /admin/users`

```json
{
  "username": "loan.officer",
  "email": "loan.officer@example.test",
  "password": "LocalOnly-User-Password-2026!",
  "fullName": "Loan Officer",
  "phoneNumber": "0201234567",
  "roleIds": ["<role-uuid>"]
}
```

Password must be at least 12 characters. Username/email collisions return `409`. Use a role ID from `GET /admin/roles`; omitted `roleIds` creates a user with no permissions.

### Assign Roles

`PUT /admin/users/{userId}/roles`

```json
{
  "roleIds": ["<role-uuid>"]
}
```

This replaces the user's role set. An empty array removes all role assignments.

## Customer API

Customer routes use the permission identifiers below:

- Create/update: `CUSTOMER:WRITE`
- Read/list: `CUSTOMER:READ`

### Create Customer

`POST /customer`

```json
{
  "cif": "CIF-TEST-1001",
  "fullName": "Sample Customer",
  "nationalIdHash": "hash-value-not-raw-national-id",
  "dateOfBirth": "1990-04-15",
  "phoneNumber": "0201234567",
  "email": "customer@example.test",
  "addressDto": {
    "line1": "12 Test Street",
    "city": "Accra",
    "province": "Greater Accra",
    "postalCode": "GA-100-1001",
    "country": "Ghana"
  },
  "kycEnums": "PENDING"
}
```

`kycEnums` values: `PENDING`, `VERIFIED`, `REJECTED`. The service sets KYC status to `PENDING` on creation. `dateOfBirth` must be in the past; phone number must be exactly 10 digits.

Example success response:

```json
{
  "success": true,
  "message": "create customer successfully",
  "status": 201,
  "data": {
    "id": "<uuid>",
    "cif": "CIF-TEST-1001",
    "fullName": "Sample Customer",
    "nationalIdHash": "hash-value-not-raw-national-id",
    "dateOfBirth": "1990-04-15",
    "phoneNumber": "0201234567",
    "email": "customer@example.test",
    "addressDto": {
      "line1": "12 Test Street",
      "city": "Accra",
      "province": "Greater Accra",
      "postalCode": "GA-100-1001",
      "country": "Ghana"
    },
    "kycEnums": "PENDING",
    "createdAt": "2026-12-01T10:00:00Z",
    "updatedAt": "2026-12-01T10:00:00Z"
  },
  "timeStamp": "2026-12-01T10:00:00"
}
```

### Read Customer

- `GET /customer/{cif}` returns `SimpleResponse<CustomerDto>`.
- `GET /customer?page=0&size=20&sort=createdAt,desc` returns a `MultipleResponse<CustomerDto>` with `content`, `number`, `size`, `totalPage`, `totalElement`, `hasNext`, and `hasPrevious`.

### Update Customer

`PUT /customer/{id}`

Send the customer fields to update using the same `CustomerDto` shape. Response is `SimpleResponse<CustomerDto>`.

## Frontend Test Plan

1. Start MongoDB and the API with the local environment configured above. Confirm the application starts and the bootstrap account is created. If the bootstrap password is unset or shorter than 12 characters, it is intentionally skipped.
2. Login as bootstrap `admin`. Verify the response contains an access token, refresh token, role `ADMIN`, and the three default permissions.
3. Call `GET /admin/permissions`, `GET /admin/roles`, and `GET /admin/users` with the access token. Without the token, expect `401`; as a user without `AUTHORIZATION:WRITE`, expect `403`.
4. Create `LOAN_APPLICATION:READ`, create a `LOAN_OFFICER` role with its permission ID, create a user with that role ID, then verify the list routes return those records.
5. Refresh once and verify the new token pair works. Reuse the old refresh token and verify it returns `401`.
6. Logout with the current access token. Verify refresh using that session's current refresh token returns `401`.
7. Login with an incorrect password five times. On the fifth response expect `423` and an OTP in the SMTP test inbox. Verify the OTP, then login with the correct password.
8. Create a customer as admin and confirm `201`. Create a user with no roles and confirm customer/admin calls return `403`.
9. Test validation: malformed email/password returns `400`; duplicate username/email/permission/role returns `409`; missing CIF lookup returns `404`.
10. Send at least 30 failed login attempts in ten minutes from the same IP and confirm the API returns `429`. The threshold and durations can be changed through `LOS_AUTH_*` settings.

## Frontend Integration Notes

The API does not currently implement CORS configuration. If the frontend runs on another origin, configure an explicit allowlist for its development and production origins before browser requests. Never use wildcard origins with credentials. The current docs intentionally do not claim client-reported location is trustworthy, and there is no geolocation lookup service in this API.
