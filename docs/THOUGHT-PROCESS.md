# MonkMarket Architecture Thought Process

## Current Boundary

The first architectural boundary is:

```text
Flutter
   ↓
API Gateway
   ↓
Identity Service
   ↓
PostgreSQL
```

The Gateway is the external entry point. The Identity Service owns registration, login, external-provider authentication, identity linking, authorization data, token issuance and session lifecycle.

## Identity Model

```text
User
├── AuthIdentifier
│   ├── LOCAL
│   └── GOOGLE
├── UserRole ─── Role
└── UserAddress
```

`User` represents the canonical MonkMarket account. `AuthIdentifier` represents how that account authenticates. This allows one user to have both local and external authentication without creating separate application accounts.

For a local identity:

```text
provider = LOCAL
provider_user_id = null
password_hash = stored password hash
```

For an external identity:

```text
provider = GOOGLE
provider_user_id = provider subject/identifier
password_hash = null
```

The database should enforce uniqueness for an external provider identity so the same provider account cannot be attached to multiple MonkMarket users.

## Authorization 

Roles are modeled as database-backed entities rather than a fixed collection directly on `User`:

```text
User → UserRole → Role
```

This keeps the authorization model open for future role and permission expansion. A role assignment is separate from account status and from workflows such as seller approval.

## Session Direction

The planned session model is hybrid:

```text
Short-lived access JWT
        ↓
Gateway validates locally
        ↓
Business services
```

and:

```text
Long-lived refresh token
        ↓
Identity Service
        ↓
Stateful refresh-session record
```

This avoids a database lookup for every normal API request while retaining server-side control over refresh-token rotation, logout, revocation and future device/session management.

## Development Principle

The project should establish the major domain boundaries first and add detailed tables only when the corresponding domain is implemented. The schema is therefore treated as an evolving pre-structure rather than a requirement to fully design the entire marketplace before the first services are operational.
