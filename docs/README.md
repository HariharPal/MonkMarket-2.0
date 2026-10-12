# MonkMarket Documentation

This directory contains the architectural and implementation notes for MonkMarket.

## Documents

| Document | Purpose | Status |
|---|---|---|
| [Thought Process](./THOUGHT-PROCESS.md) | Records the reasoning behind identity, authentication, authorization and session design decisions. | Active |

## Current Architecture Focus

The current development phase is centered on the Identity Service and API Gateway. The target design uses a database-backed user identity model, local and Google authentication providers, role-based authorization, and a hybrid session strategy using short-lived access JWTs with stateful refresh-session control.

The documentation should evolve together with the implementation. Decisions that materially change the service boundaries, authentication flow, authorization model or persistence model should be recorded here.
