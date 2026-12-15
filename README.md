# Taper

Taper is a web app for finding barbers by location and haircut style: fades, tapers, curly hair, scissor work, braids and more. This repository holds the backend, a REST API built with Spring Boot and PostgreSQL.

> **Status:** early development. Barber listing, profiles and style filtering work. Location search, profile editing, reviews, portfolio images and booking are planned.

## Tech stack

- **Java 25** with **Spring Boot 4.1** (Web MVC, Data JPA / Hibernate, Bean Validation)
- **PostgreSQL** (PostGIS image), run locally with **Docker Compose**
- **Maven** (wrapper included)
- **OpenAPI 3.1 / Swagger UI** via springdoc

## Getting started

### Prerequisites

- JDK 25
- Docker Desktop (or another Docker engine with Compose)

### 1. Configure the database credentials

```bash
cp .env.example .env
```

Edit `.env` if you want different credentials. It's gitignored.

### 2. Start PostgreSQL

```bash
docker compose up -d
```

This starts a `taper-db` container on port `5432`, with data stored in the `taper-data` volume.

### 3. Run the API

```bash
cd taper/taper
sh mvnw spring-boot:run
```

The API runs on `http://localhost:8080`. On the first start against an empty database, it seeds 7 test barbers and 12 styles.

> `mvnw` isn't marked executable in git, so run it with `sh mvnw`, or run `chmod +x mvnw` once to use `./mvnw`.

### Resetting the database

The schema is managed by Hibernate (`ddl-auto=update`), which can't migrate every change. If the API returns 500s after you pull, for example after the styles change in `feat/barber-styles`, wipe the local data and let it re-seed:

```bash
docker compose down -v
docker compose up -d
```

This deletes everything in your local database.

## API

Interactive docs are available while the API is running:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI spec: `http://localhost:8080/v3/api-docs`

### Endpoints

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/barbers` | Paginated list of barbers, sorted by `id` ascending. Optional `style` filter. |
| `GET` | `/barbers/{id}` | A single barber's profile. |
| `GET` | `/styles` | Paginated list of every style in the catalog, with how many barbers have each, sorted alphabetically by name. |
| `POST` | `/styles/add` | Adds a style to the catalog. Takes a JSON body. |

### Pagination

List endpoints take `page` (default `0`, min `0`) and `size` (min `1`, max `100`). `size` defaults to `10` for `/barbers` and `20` for `/styles`. Pages past the end return `200` with an empty `items` array.

```json
{
  "items": [ ... ],
  "page": 0,
  "size": 10,
  "totalItems": 7,
  "totalPages": 1
}
```

### Filtering barbers by style

```
GET /barbers?style=fade
GET /barbers?style=fade&style=curly
GET /barbers?style=fade,curly
```

A barber matches if they have **any** of the requested styles. `totalItems` and `totalPages` reflect the filtered results. Matching is case-insensitive: `?style=Fade` and `?style=fade` return the same barbers. A style nobody has returns `200` with an empty `items` array.

### Listing styles

`GET /styles` returns the whole catalog, including styles no barber has yet. `barberCount` is how many barbers have that style, and it's `0` for unused ones, so a client can hide or grey them out.

```json
{
  "items": [
    { "name": "beard", "barberCount": 1 },
    { "name": "buzz", "barberCount": 0 },
    { "name": "fade", "barberCount": 3 }
  ],
  "page": 0,
  "size": 20,
  "totalItems": 12,
  "totalPages": 1
}
```

### Adding a style

```
POST /styles/add
Content-Type: application/json

{ "name": "mullet" }
```

Names are trimmed and stored lowercase, and must be under 1000 characters after trimming. Returns `200` with an empty body on success.

| Status | When |
| --- | --- |
| `400` | Body is missing or isn't valid JSON |
| `400` | `name` is missing, null or blank (`"name: Name is required"`) |
| `400` | `name` contains a number, or is 1000 characters or longer |
| `409` | The style already exists (the comparison ignores case and surrounding spaces) |

### Barber shape

```json
{
  "id": 1,
  "name": "Marcus Reed",
  "shopName": "Fresh Cuts",
  "address": {
    "street": "12 Bank St",
    "city": "Waterbury",
    "state": "CT",
    "zipCode": "06702"
  },
  "bio": "Fades and tapers, 10 years in the chair.",
  "styles": ["fade", "lineup", "taper"],
  "profileImageUrl": null
}
```

- `styles` is always an array, sorted alphabetically, and empty if the barber has none.
- `bio` and `profileImageUrl` may be `null`.
- Email and phone number are never included in responses.

### Errors

Errors share one JSON shape, with UTC timestamps:

```json
{
  "timestamp": "2026-11-05T04:36:40.705507Z",
  "status": 400,
  "error": "Bad Request",
  "message": "size: must be less than or equal to 100"
}
```

| Status | When |
| --- | --- |
| `400` | Invalid parameter, e.g. `size=0` or a non-numeric id, or a missing, malformed or invalid request body |
| `404` | Unknown barber id (`"Barber with id 999 not found"`) or unknown route (`"No endpoint at /..."`) |
| `405` | Unsupported HTTP method; the `Allow` header lists what's supported |
| `409` | Adding a style that already exists |
| `500` | Unexpected server error |

### CORS

Requests are allowed from `http://localhost:5173` (the Vite dev server) by default. Change it with `app.cors.allowed-origin` in `application.properties`.

## Project layout

```
taper/taper/src/main/java/io/github/mikeandike08/taper/
├── config/       CORS config and test data seeder
├── controller/   REST endpoints
├── dto/          Public response shapes (BarberSummary, AddressDTO, ListResponse)
├── exceptions/   Global error handling and ErrorResponse
├── model/        JPA entities (Barber, Style)
├── repository/   Spring Data repositories and query specifications
└── service/      Business logic
```

## Workflow

Work is tracked in GitHub issues. Each feature goes in on its own branch, through a PR that references its issue (`Closes #N`).
