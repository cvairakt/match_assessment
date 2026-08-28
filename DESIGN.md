# DESIGN.md

## Architecture

```
Controller
      ↓
  Service
      ↓
 Repository
      ↓
 PostgreSQL
```

### Layer responsibilities

| Layer        | Responsibility                                                            |
|--------------|---------------------------------------------------------------------------|
| Controller   | Bind parameters, validate payloads, map HTTP statuses, keep responses DTOs |
| Service      | Business rules, transaction boundaries               |
| Repository   | Persistence and querying                                                  |
| Entity       | Object-relational model                                                   |
| DTO          | Request/response contract of the API                                      |
| Mapper       | Entity ↔ DTO conversion (MapStruct)                                       |
| Exception    | Consistent error JSON across the API                                      |


## Validation Strategy

Two layers of validation:

1. **Bean Validation (Jakarta) on request DTOs** – triggered by `@Valid` on
   controller method parameters:

2. **Service-level checks** 

Failures bubble up to the global exception handler as 400/404 responses.

## Error Handling Strategy

A single `@RestControllerAdvice` (`GlobalExceptionHandler`) translates every
exception into the canonical body:

```json
{
  "timestamp": "2025-01-01T12:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Match not found",
  "path": "/api/v1/matches/5"
}
```


## Design Decisions

- **Concrete services** – unit tests mock the repository and mapper dependencies
  directly; no interface indirection.
- **Constructor injection only** – via Lombok `@RequiredArgsConstructor` /
  explicit constructors. No field injection.
- **MapStruct for mapping** – compile-time generated, type-safe, avoids manual
  mapper boilerplate.
- **Nested id-based odds CRUD** – all odds endpoints live under the match
  resource in `MatchOddsController`: `POST /api/v1/matches/{matchId}/odds`
  (create), `GET .../odds`, `PUT .../odds/{oddsId}` (update by id),
  `DELETE .../odds/{oddsId}`.
  Update/delete verify the row be, and create rejects a duplicate `(matchId, specifier)` with 409.

## Assumptions

- Endpoint `GET /api/v1/matches/{matchId}/odds` is exposed under the match
  sub-resource, as the requirement lists it under the Match endpoints section.
- `Delete match` cascades to its odds (referential integrity + `orphanRemoval`).
- Updating a match only mutates `description`, `matchDate` and `matchTime`;
  teams and sport cannot be changed by the client.
- `GET /api/v1/matches` accepts an optional `team` query parameter
  (case-insensitive substring, matches either participating team); omitted it
  returns all matches.
- Integration tests run against an in-memory H2 database (PostgreSQL-compatible
  mode); the full PostgreSQL stack is verified through Docker Compose.