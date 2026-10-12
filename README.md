# MonkMarket

MonkMarket is an AI-agent-powered e-commerce platform built with a Flutter client, Spring Boot backend services, and PostgreSQL. The project is currently establishing its backend foundation, with the Identity Service and API Gateway being the primary active areas.

## Current Development Plan

This is the working project map. Update the **Status** and **Current Work** columns as development moves forward.

| Area                                                         | Main structure / responsibility | Status | Current Work |
|--------------------------------------------------------------|---|---|---|
| Project foundation                                           | Backend service layout, Maven projects, Docker setup | In Progress | Stabilizing service structure |
| API Gateway                                                  | External entry point, routing, security boundary | In Progress | Gateway configuration and request routing |
| [Identity Service](./docs/structure/IDENTITY-SERVICE-DOC.md) | User identity and authentication boundary | In Progress | Building authentication foundation |
## Current Identity Structure

The identity model is intentionally being kept as a pre-structure rather than a large finalized schema. The current direction is:

```text
User
├── AuthIdentifier
│   ├── LOCAL
│   └── GOOGLE
├── UserRole ─── Role
└── UserAddress
```

Authentication identities belong to one MonkMarket user. A user can therefore have more than one authentication method without creating duplicate application accounts. Local authentication stores a password hash; external providers store the provider identity and do not require a local password.

## HLD Review

The current high-level design has a reasonable foundation for a Spring Boot microservice e-commerce platform. Flutter communicates through the API Gateway, while the Identity Service owns authentication and identity lifecycle concerns. The planned authentication model separates the core user from authentication providers and authorization roles, which keeps local and external login extensible. The intended hybrid session model uses short-lived access JWTs for normal request validation at the gateway and stateful refresh-session control in the Identity Service. Downstream services should use the authenticated user identity and keep their own business authorization rules. The next architectural priority is completing the identity/gateway boundary before expanding the commerce domains.

## Backend Structure

```text
backend/
├── api-gateway/
├── identity-service/
└── docker-compose.yml
```

Planned domain expansion:

```text
Identity
  ↓
User / Seller
  ↓
Catalog
  ↓
Cart
  ↓
Order / Payment
  ↓
AI / Agent capabilities
```

## Documentation

See [`docs/README.md`](./docs/README.md) for the current architecture notes and development documentation.
