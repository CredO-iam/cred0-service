# Client Management Specification

This document describes only the implemented functionality related to registered OAuth2 client management.

## 1. Architecture

### 1.1 Relevant Modules

```
io.cred0.core.clients
|- api/
|  |- RegisteredClientController
|  |- RegisteredClientApiExceptionHandler
|  |- RegisteredClientRequest
|  |- RegisteredClientDto
|  \- RegisteredClientsResponse
|- service/
|  |- RegisteredClientAdminService
|  \- JpaRegisteredClientRepository
|- persistence/
|  |- RegisteredClientEntity
|  \- JpaRegisteredClientEntityRepository
|- mappers/
|  |- RegisteredClientDtoMapper
|  |- RegisteredClientEntityMapper
|  \- RegisteredClientMapper
\- config/
   \- RegisteredClientRepositoryConfig
```

### 1.2 Runtime Flow

```
HTTP -> RegisteredClientController
     -> RegisteredClientAdminService
     -> JpaRegisteredClientRepository (implements RegisteredClientRepository)
     -> JpaRegisteredClientEntityRepository
     -> oauth2_registered_client table
```

### 1.3 Mapping Boundaries

| Conversion                                        | Mapper                         |
|--------------------------------------------------|--------------------------------|
| `RegisteredClientRequest` -> `RegisteredClient`  | `RegisteredClientDtoMapper`    |
| `RegisteredClient` -> `RegisteredClientDto`      | `RegisteredClientDtoMapper`    |
| `RegisteredClient` -> `RegisteredClientEntity`   | `RegisteredClientEntityMapper` |
| `RegisteredClientEntity` -> `RegisteredClient`   | `RegisteredClientEntityMapper` |
| String values <-> OAuth2 security types          | `RegisteredClientMapper`       |

## 2. Domain and Persistence Model

### 2.1 Domain Object

Core domain type: `org.springframework.security.oauth2.server.authorization.client.RegisteredClient`.

### 2.2 API Model

`RegisteredClientDto` response fields:

- `id`
- `clientId`
- `clientIdIssuedAt`
- `clientSecretExpiresAt`
- `clientName`
- `clientAuthenticationMethods`
- `authorizationGrantTypes`
- `redirectUris`
- `postLogoutRedirectUris`
- `scopes`
- `clientSettings`
- `tokenSettings`

`RegisteredClientRequest` accepts the same fields plus the write-only `clientSecret` input.
The response DTO never contains plaintext or encoded client-secret material.

Mapper rules in `RegisteredClientDtoMapper`:

- Required: `clientId`, `clientName`
- Auto-generated when missing: `id`
- Defaults when missing:
  - `clientIdIssuedAt` -> `Instant.now()`
  - `clientAuthenticationMethods` -> `client_secret_basic`
  - `authorizationGrantTypes` -> `client_credentials`

### 2.3 Persistence Model

Entity: `RegisteredClientEntity`  
Table: `oauth2_registered_client`

| Column                        | Type          | Constraints              |
|------------------------------|---------------|--------------------------|
| `id`                         | VARCHAR(100)  | PK, NOT NULL             |
| `client_id`                  | VARCHAR(200)  | NOT NULL, UNIQUE         |
| `client_id_issued_at`        | TIMESTAMP     | nullable                 |
| `client_secret`              | VARCHAR(500)  | nullable                 |
| `client_secret_expires_at`   | TIMESTAMP     | nullable                 |
| `client_name`                | VARCHAR(200)  | NOT NULL                 |
| `client_authentication_methods` | VARCHAR(1000) | NOT NULL              |
| `authorization_grant_types`  | VARCHAR(1000) | NOT NULL                 |
| `redirect_uris`              | VARCHAR(1000) | nullable                 |
| `post_logout_redirect_uris`  | VARCHAR(1000) | nullable                 |
| `scopes`                     | VARCHAR(1000) | NOT NULL                 |
| `client_settings`            | LOB/TEXT      | NOT NULL                 |
| `token_settings`             | LOB/TEXT      | NOT NULL                 |

Unique constraint: `uk_oauth2_registered_client_client_id` on `client_id`.

### 2.4 Serialization Rules

Implemented in `RegisteredClientEntityMapper`:

- Collections are stored as comma-delimited strings
- `clientSettings` and `tokenSettings` are stored as JSON
- JSON mapper is built with Spring Security modules via `RegisteredClientRepositoryConfig`
- If `tokenSettings` has no `access_token_format`, mapper applies `SELF_CONTAINED`

### 2.5 Repository Adapter

`JpaRegisteredClientEntityRepository`:

```java
interface JpaRegisteredClientEntityRepository extends JpaRepository<RegisteredClientEntity, String> {
    Optional<RegisteredClientEntity> findByClientId(String clientId);
}
```

Used by `JpaRegisteredClientRepository` as the persistence adapter behind the Spring Authorization Server `RegisteredClientRepository` contract.

## 3. Client Management REST API

Base path: `/admin/registered-clients`

### 3.1 List

`GET /admin/registered-clients`

- `200 OK`
- Response body: `RegisteredClientsResponse`

### 3.2 Get by Internal ID

`GET /admin/registered-clients/{id}`

- `200 OK` with `RegisteredClientDto`
- `404 Not Found` if no client exists for `id`

### 3.3 Get by OAuth2 Client ID

`GET /admin/registered-clients/by-client-id/{clientId}`

- `200 OK` with `RegisteredClientDto`
- `404 Not Found` if no client exists for `clientId`

### 3.4 Create or Update

`POST /admin/registered-clients`

- Request body: `RegisteredClientRequest`
- A nonblank `clientSecret` is encoded with the configured `PasswordEncoder` before persistence.
- When updating, an omitted, null or blank `clientSecret` retains the stored encoded value. An omitted or null `clientSecretExpiresAt` also retains its expiry. An explicit expiry updates it.
- A nonblank `clientSecret` replaces the stored value. The replacement uses the supplied `clientSecretExpiresAt`. Omission or null gives the replacement no expiry.
- Concurrent saves of an existing client serialize before reading the credential, so a metadata-only save uses the latest committed credential.
- Persists via `RegisteredClientAdminService`, which delegates to `JpaRegisteredClientRepository`.
- `200 OK` with `RegisteredClientDto` after re-reading the persisted entity by `id`.
- `400 Bad Request` with a generic message if the request body cannot be read.
- `500 Internal Server Error` if persistence or the subsequent re-read fails. Persistence errors return a generic message.

### 3.5 Delete

`DELETE /admin/registered-clients/{id}`

- `204 No Content`

## 4. Security Model

### 4.1 Explicit Security Rules in Code

Implemented in `SecurityConfig`:

- Dedicated filter chain for H2 console with highest order
- H2 console requests are permitted
- CSRF is ignored for H2 console matcher
- Frame options are set to `sameOrigin`

### 4.2 Client Management API Security State

The application security chain requires an authenticated session for `/admin/**`, including registered-client management. The current rule checks authentication only. Hosted client ownership is a future SaaS requirement.

### 4.3 Authorization Server Runtime Endpoints

The repository adapter supplies registered clients to Spring Authorization Server. The [MVP acceptance contract](../../PRODUCT_CONTEXT.md) defines the separate end-to-end checks for token issuance and OpenID Connect.

## 5. OAuth2 scope catalog

The administrative scope catalog uses the same authenticated session as
registered-client management. Response entries have a stable UUID `id`, a
case-sensitive OAuth2 scope-token `name`, and an optional `description`.

| Request | Successful response |
| --- | --- |
| `GET /admin/scopes` | `200` with `{"scopes":[...]}` sorted by name. |
| `GET /admin/scopes/{id}` | `200` with the scope entry. |
| `POST /admin/scopes` | `201` with the created entry. |
| `PUT /admin/scopes/{id}` | `200` with the updated entry and the same ID. |
| `DELETE /admin/scopes/{id}` | `204` after deletion. |

Create and update accept `name` and an optional `description`. Names must
be 1–200 ASCII scope-token characters as defined by [RFC 6749 §3.3](https://www.rfc-editor.org/rfc/rfc6749#section-3.3).
The client storage format reserves comma as its delimiter. Descriptions may
contain up to 500 characters. Invalid input or a malformed ID returns
`400`. A missing entry returns `404`. Duplicate names and attempts to
rename or delete a referenced or initial scope return `409`. Descriptions
of these scopes can still be updated. Startup creates missing `openid`,
`profile` and `email` entries and preserves existing entries and IDs.

Registered clients continue to send and receive `scopes` as a list of
case-sensitive protocol names, which identify catalog entries. The UUID
identifies the catalog resource in management routes. All supplied names
must exist at save time. The comma-joined scope names must fit the current
1,000-character storage limit. Invalid names and unknown entries return a
generic `400` with no change to the client. Empty and omitted scopes still
save an empty list. No client scope storage migration is required.

Existing client scope strings are read unchanged. Before editing a legacy
client with an unregistered name, create the catalog entry or omit the old
name in the submitted list. A newly registered name also protects legacy
references from rename and deletion. The admin UI provides a Scopes tab
and lists the naming rule on the client form.
