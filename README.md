# Spring Boot TP1 — listings API skeleton

Operational guide (install, run, build, project layout) for the classifieds
**listings** micro-service. The statement, the steps, and the contracts are in
[`exercise.md`](exercise.md), the source of truth for the exercise. The
copy-pasteable checks are in [`docs/verification.md`](docs/verification.md).

This folder is also **the base of every TP2** (Keycloak, Monitoring, IA,
Messaging): its `docker-compose.yml` creates the shared `middleware` network
that the TP2 stacks attach to.

---

## Prerequisites

The project is **Spring Boot 4.1.1 / Java 27** with **PostgreSQL 16**. Two ways
to run it:

| Mode | What it is | Needs on the host |
|---|---|---|
| **1. Docker Compose** (default) | build and run the API and its PostgreSQL in containers | **Docker Engine + Compose plugin** only |
| **2. Maven on the host** | run the app from your IDE / terminal, against the compose PostgreSQL | **JDK 27 + Maven 3.9+**, and Docker for PostgreSQL |

Mode 1 is the default path and the one the TP2s build on. Use mode 2 when you
want your IDE's debugger attached to the app.

### Operating system and shell

All commands are **Bash on Linux**: a Linux distribution, or **WSL2** on
Windows (Ubuntu or Debian, Docker Desktop with WSL integration, repos cloned
in `~/`). PowerShell, cmd and Git Bash are not supported.

### Install — mode 1 (Docker Compose)

Skip the Docker lines with Docker Desktop (WSL integration): Docker comes from
Windows.

```bash
sudo apt update
sudo apt install -y python3 curl docker.io docker-compose-v2   # Ubuntu
sudo apt install -y python3 curl docker.io docker-compose      # Debian
sudo systemctl enable --now docker
sudo usermod -aG docker $USER        # then log out and in again

docker compose version               # expect "Docker Compose version v2.x"
```

No Java and no Maven are needed on the host in this mode.

### Install — mode 2 (Maven on the host)

No distribution packages JDK 27, and Ubuntu 24.04 ships Maven 3.8. Use
SDKMAN (<https://sdkman.io>):

```bash
sdk list java | grep -- '-tem'      # pick the 27.x Temurin identifier
sdk install java <27.x-tem>
sdk install maven
java -version                       # expect 27.x
mvn -version                        # expect 3.9+
```

### IDE setup (either mode)

- **IntelliJ IDEA** — `File → Open` on this folder (the one with `pom.xml`);
  `File → Project Structure → SDKs → Download JDK 27`; run
  `ListingsApplication`.
- **VS Code** — "Extension Pack for Java"; point `java.jdt.ls.java.home` to a
  JDK 27.

### Verification tools (Bruno and Adminer)

The `Verify` boxes of [`exercise.md`](exercise.md) run requests from a
**Bruno** collection and read the tables in **Adminer**. No shell variable to
export, no command to copy.

- **Bruno** (HTTP requests with their tests), either:
  - **VS Code**: install the extension "Bruno" (`bruno-api-client.bruno`);
  - **IntelliJ IDEA** or any other editor: install the Bruno desktop app
    (<https://www.usebruno.com/downloads>), free, no account.

  Then:
  1. open the collection: the folder `bruno/` of this project;
  2. select the environment `local` (top right);
  3. run the folder `Setup - accounts` once per fresh database;
  4. run the folder named in the `Verify` box (right click → *Run*): every
     test must be green. A red test names what is wrong.

  One folder per step. The bonus folders end with `(bonus)`; the folder
  `Step 7 - Geolocation timeout (bonus, needs slow-geo)` needs the slow geocoder of
  [`docs/verification.md`](docs/verification.md) §3. Earlier folders keep
  passing after later steps: run them again to catch a regression.

  If every request answers 401, step 3 was skipped. If Bruno complains
  about `{{baseUrl}}`, step 2 was skipped.
- **Adminer** (database in the browser) starts with the stack. Open
  <http://localhost:8082/?pgsql=listings-postgres&username=listings&db=listings>:
  the login form is then filled in, type only the password. The credentials
  are those of the PostgreSQL database (`docker-compose.yml`); Adminer has no
  account of its own:

  | Field | Value |
  |---|---|
  | System | PostgreSQL |
  | Server | `listings-postgres` |
  | Username | `listings` |
  | Password | `listings` |
  | Database | `listings` |

  The server is `listings-postgres`, not `localhost`: Adminer runs in its own
  container and reaches the database by its name on the `middleware`
  network. *Show structure* lists the columns of a table, *Select data* its
  rows. If the login form comes back without an error, delete the cookies of
  `localhost:8082` (left over from another Adminer version).
- **Swagger UI** (explore the API you wrote, nothing to install):
  <http://localhost:8080/swagger-ui.html>. Click **Authorize**, type
  `alice@test.org` / `secret123`, then *Try it out* on any endpoint. It shows
  what **your** code exposes, not what the exercise asks: it does not replace
  the Bruno tests.

### Reading the diagrams

The diagrams of [`exercise.md`](exercise.md) (and of the TP2 statements) are
```` ```mermaid ```` blocks. GitHub renders them in its preview. If your editor shows
the raw code instead of a diagram, enable Mermaid in its Markdown preview:

- **IntelliJ IDEA** — `Settings → Languages & Frameworks → Markdown →
  Markdown Extensions → Mermaid` (download it if prompted).
- **VS Code** — install the extension "Markdown Preview Mermaid Support"
  (`bierner.markdown-mermaid`), then open the preview (`Ctrl+Shift+V`).

---

## Run

Pick **one** mode per session. Both use port 8080: running both at once makes
the second one fail to start.

### Mode 1 — Docker Compose

```bash
cd middleware-listings-tp/
docker compose up -d --build         # build the image, start API + PostgreSQL
docker compose ps                    # wait for "healthy" on both
curl -fsS http://localhost:8080/actuator/health
```

- **After every Java or resource change**, rebuild:
  `docker compose up -d --build listings-api`. A plain `restart` reruns the old
  image.
- Logs: `docker compose logs -f listings-api`.
- Stop: `docker compose down`. Wipe the database: `docker compose down -v`.

### Mode 2 — Maven on the host

```bash
cd middleware-listings-tp/
docker compose up -d listings-postgres       # only the database
mvn spring-boot:run
curl -fsS http://localhost:8080/actuator/health
```

The app reads `jdbc:postgresql://localhost:5435/listings` (user / password
`listings`) from `application.yml`; override with `DB_HOST`, `DB_PORT`,
`DB_NAME`, `DB_USER`, `DB_PASS`.

### URLs available at startup

| URL | What it is |
|---|---|
| <http://localhost:8080/actuator/health> | health check (JSON, `"status":"UP"`) |
| <http://localhost:8080/actuator/info> | application info |
| <http://localhost:8080/actuator/metrics> | list of metric names |
| <http://localhost:8080/v3/api-docs> | OpenAPI document (JSON); after Step 6b, use the groups `/v3/api-docs/listings-v1` and `/v3/api-docs/listings-v2` |
| <http://localhost:8080/swagger-ui.html> | Swagger UI |
| `localhost:5435` | PostgreSQL (db / user / password `listings`) |
| <http://localhost:8082/?pgsql=listings-postgres&username=listings&db=listings> | Adminer, the database in the browser (password `listings`) |
| <http://localhost:8080/actuator/liquibase> | the Liquibase changeSets applied to the database |

The business endpoints (`/auth/*`, `/listings*`) are described in [API](#api).

---

## Build & test

`mvn clean verify` compiles, runs `ListingsSmokeTest`, and packages the jar.
The smoke test boots the full context, so it needs PostgreSQL.

```bash
# mode 2 (JDK 27 on the host), with the compose database running
mvn clean verify
```

```bash
# mode 1 (no Java on the host): run Maven in a container on the compose network
docker compose up -d listings-postgres
docker run --rm --network middleware \
  -e DB_HOST=listings-postgres -e DB_PORT=5432 \
  -v "$PWD":/app -v listings-m2:/root/.m2 -w /app \
  maven:3-eclipse-temurin-27 mvn -B clean verify
```

In the container variant, `target/` is created by root; delete it with
`sudo rm -rf target` if your IDE complains.

---

## Tree

```
springboot/
├── README.md                          # this file: install / run / build
├── exercise.md                        # the statement (Steps 1-10)
├── docs/verification.md               # copy-pasteable checks, one section per step
├── docs/primer.md                     # Maven, Spring Boot, doc versions, test strategy
├── pom.xml                            # Boot 4.1.1, Java 27, PostgreSQL, Liquibase, springdoc
├── Dockerfile                         # multi-stage: JDK 27 + Maven -> JRE 27
├── docker-compose.yml                 # API (8080) + PostgreSQL (5435) on the `middleware` network
├── .dockerignore
├── .gitignore
│
├── src/main/java/com/app/listings
│   ├── ListingsApplication.java       # entry point
│   ├── application/service/
│   │   ├── UserService.java           # provided
│   │   ├── UserServiceImpl.java       # provided: register (409, BCrypt, SELLER), lookups
│   │   ├── ListingService.java        # to implement (Steps 2-3, 6-9)
│   │   └── ListingServiceImpl.java    # to implement
│   ├── config/
│   │   ├── ApiVersioningConfig.java   # to implement (Step 6)
│   │   ├── OpenApiSecurityConfig.java # provided: HTTP Basic in Swagger UI ("Authorize")
│   │   └── SecurityConfig.java        # provided: BCrypt, UserDetailsService, Basic chain; tightened in Step 3
│   ├── domain/
│   │   ├── Category.java              # enum, 9 values
│   │   ├── Role.java                  # enum, SELLER
│   │   ├── entity/
│   │   │   ├── User.java              # provided, table app_user
│   │   │   └── Listing.java           # id only, to complete (Steps 2, 5)
│   │   ├── exception/
│   │   │   └── EmailAlreadyExistsException.java   # provided (409)
│   │   └── repository/
│   │       ├── UserRepository.java    # provided
│   │       └── ListingRepository.java # to complete
│   └── web/
│       ├── advice/GlobalExceptionHandler.java     # provided: problem details, Spring MVC 4xx, 409, 422, 500
│       ├── controller/
│       │   ├── AuthController.java    # stubs, wired in Step 1
│       │   └── ListingController.java # stubs, Steps 2-3, 6, 9
│       └── dto/
│           ├── UserRequestDto.java    # provided
│           ├── UserResponseDto.java   # provided
│           ├── ListingRequestDto.java # empty, to complete
│           └── ListingResponseDto.java# empty, to complete
│
├── src/main/resources
│   ├── application.yml                # PostgreSQL, actuator, Jackson non_null, listings.* properties
│   ├── application-dev.yml            # dev profile: SQL logging
│   └── db/changelog/
│       ├── db.changelog-master.yaml   # includes the changelogs, in order
│       ├── v1.0-init.yaml             # provided: app_user.id, listing.id
│       └── v1.0.1-identity.yaml       # provided: identity columns of app_user
│
└── src/test/java/com/app/listings
    └── ListingsSmokeTest.java         # context test, needs PostgreSQL
```

---

## Schema migrations (Liquibase)

The PostgreSQL schema is managed by **Liquibase**, not by Hibernate
(`spring.jpa.hibernate.ddl-auto: none`). Every schema change is a YAML
**changeSet**, applied once at startup and recorded in the table
`databasechangelog`.

| File | Provided / added | Content |
|---|---|---|
| `v1.0-init.yaml` | provided | `app_user.id`, `listing.id` |
| `v1.0.1-identity.yaml` | provided | `email`, `username`, `password_hash`, `role`, `registration_date` on `app_user` |
| `v1.0.2-listing.yaml` | you, Step 2a | V1 columns of `listing` |
| `v1.1-v2-fields.yaml` | you, Step 5 | V2 columns of `listing` |

Rules:

- **Never edit an applied changeSet.** Liquibase stores a checksum per
  changeSet and refuses to start when an applied one has changed. Add a new
  changeSet instead.
- **Additive only**: add tables and columns; do not rename or drop.
- Each new file needs its `include` line in `db.changelog-master.yaml`, in
  execution order.

The table is `app_user`, not `user`: `user` is a reserved word in PostgreSQL.

Inspect the database:

- **Adminer**
  (<http://localhost:8082/?pgsql=listings-postgres&username=listings&db=listings>,
  see "Verification tools"): the tables of the schema `public`;
  *Show structure* on `listing` lists its columns, *Select data* its rows.
- **The applied changeSets**: <http://localhost:8080/actuator/liquibase>
  (id, file, order of execution), or the table `databasechangelog` in
  Adminer.

---

## Dependencies added during the TP

The skeleton's `pom.xml` contains everything the core needs. The only
dependency the exercise adds is for **Step 4 (bonus, XML)**. Paste it in
`<dependencies>` (the why is in `exercise.md`, Appendix B):

```xml
<dependency>
    <groupId>tools.jackson.dataformat</groupId>
    <artifactId>jackson-dataformat-xml</artifactId>
    <!-- version managed by the Spring Boot BOM -->
</dependency>
```

Then rebuild (`docker compose up -d --build listings-api`).

---

## Notes on Spring Boot 4

- **Jackson 3**: packages and coordinates are `tools.jackson.*`. Jackson 2
  artifacts (`com.fasterxml.jackson.*`, except the annotations) are not used by
  Boot 4's auto-configuration.
- **Native API versioning** (Spring Framework 7): configured with
  `WebMvcConfigurer#configureApiVersioning`, used in Step 6.
- **Spring Security 7**: `DaoAuthenticationProvider` takes the
  `UserDetailsService` in its constructor (see `SecurityConfig`).
- The startup WARN `Global AuthenticationManager configured with an
  AuthenticationProvider bean` comes from the provided `SecurityConfig` and is
  harmless.

---

## API

Authentication is HTTP Basic (email / password). Reading listings is public;
only the owner updates or deletes a listing. Errors are problem details
(`application/problem+json`).

| Endpoint | Auth | Success | Errors |
|---|---|---|---|
| `POST /auth/register` | no | 201 | 400, 409, 422 |
| `GET /auth/me` | yes | 200 | 401 |
| `POST /listings` | yes | 201 + `Location` | 400, 401, 422 |
| `GET /listings` | no | 200 | 400 |
| `GET /listings/{id}` | no | 200 | 400, 404 |
| `PUT /listings/{id}` | owner | 200 | 400, 401, 403, 404, 422 |
| `DELETE /listings/{id}` | owner | 204 | 400, 401, 403, 404 |

```bash
API=http://localhost:8080
JSON='Content-Type: application/json'
ALICE=alice@test.org:secret123

# Register (409 if the account already exists), then read your account
curl -i -H "$JSON" "$API/auth/register" \
  -d '{"email":"alice@test.org","username":"alice","password":"secret123"}'
curl -u "$ALICE" "$API/auth/me"

# Create: the Location header gives the URL of the listing
curl -i -u "$ALICE" -H "$JSON" "$API/listings" \
  -d '{"title":"Bike","description":"road bike","price":350,"category":"SPORTS"}'

ID=1   # the id returned by the creation

# Search (every parameter is optional), then read one listing
curl "$API/listings?category=SPORTS&maxPrice=400&page=0&size=10"
curl "$API/listings/$ID"

# Update: "active": false hides the listing from everyone but its owner
curl -X PUT -u "$ALICE" -H "$JSON" "$API/listings/$ID" \
  -d '{"title":"Bike","price":300,"category":"SPORTS","active":true}'

# Delete
curl -i -X DELETE -u "$ALICE" "$API/listings/$ID"
```

Categories: `ELECTRONICS`, `FURNITURE`, `CLOTHING`, `BOOKS`, `VEHICLES`,
`SPORTS`, `HOUSEHOLD`, `GARDEN`, `OTHER`.

---

## Versioning

The query parameter `?version=V1|V2` selects the version; V1 is the default.
An unknown version answers 400 and lists `availableVersions`.

- **V1** is deprecated: its responses carry the headers `Deprecation`
  (2026-01-01) and `Sunset` (2027-01-01).
- **V2** adds `negotiable` (visible to everyone), and `active`,
  `streetAddress`, `city`, `postalCode`, `country`, `latitude`, `longitude`
  (visible to the owner only).
- A V1 `PUT` never changes the V2 fields. In a V2 `PUT`, an absent V2 field is
  left unchanged.

```bash
# Write, then read V2 fields as the owner
curl -X PUT -u "$ALICE" -H "$JSON" "$API/listings/$ID?version=V2" \
  -d '{"title":"Bike","price":300,"category":"SPORTS","negotiable":true,"city":"Paris"}'
curl -u "$ALICE" "$API/listings/$ID?version=V2"

# The same listing for a visitor: no private field
curl "$API/listings/$ID?version=V2"

# V1 deprecation headers
curl -i "$API/listings/$ID"
```

One OpenAPI document per version: `/v3/api-docs/listings-v1` and
`/v3/api-docs/listings-v2`.

---

## Metrics

The counter `listings.creations` increases by 1 on every successful creation.
It exists from startup and restarts from 0 with the application.

```bash
curl "$API/actuator/metrics/listings.creations"
```

---

## Technical choices

- **Separate V2 request DTO**: the V1 DTO does not know the V2 fields, so a V1
  client can neither write nor erase them.
- **One service for both versions**: V1 and V2 share the same rules; only the
  DTOs and the mappings differ.
- **404, not 403, for a hidden listing**: a non-owner must not learn that it
  exists.
- **Visibility filtered in the SQL query**: the pages and `totalElements` stay
  correct, which filtering in Java afterwards would break.
- **Ownership checked in the service**: the security chain does not know the
  owner of a listing without loading it.
- **Stateless session**: Basic sends the credentials on every request, so a
  server session would be useless.
- **Additive migrations, nullable V2 columns**: existing rows and V1 clients
  keep working.
- **Counter registered at startup**: the metric is readable before the first
  creation, instead of answering 404.

The bonus steps are not implemented: XML (Step 4), GPS enrichment (Step 7) and
distance search (Step 9).
