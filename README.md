# TP2 Keycloak — identity stack

Follow-up to the Spring Boot TP (TP1): we **replace HTTP Basic
authentication** with **Keycloak** / **OAuth2 / OIDC**.

This workspace contains both the TP1 API and the TP2 identity-provider
configuration. A single Compose file starts them together:

- `docker-compose.yml` — listings API + PostgreSQL + Adminer + Keycloak + its
  PostgreSQL, all on the `middleware` network
- `realm/realm.json` — the realm, clients, accounts, and roles
- `spa/` (bonus) — a small SPA that consumes the TP1 API with a JWT
- [`exercise.md`](exercise.md) — the full statement (core 1·2·3a·3b·4·5 + bonus 6·7·8)
---

## Prerequisites

- Linux or WSL2, Bash terminal.
- Docker + Docker Compose (see `docker compose version`)
- JDK 27 + Maven 3.9+ (already installed for TP1)
- Ports free on the host: `8081` (Keycloak), `9001` (Keycloak health / management),
  `8080` (the API, base — no change for this TP), `5435` (the API's Postgres,
  base), `5436` (Keycloak's Postgres, this file)

> **Tip:** use `http://localhost:8081` (not `http://127.0.0.1:8081`) for
> **Keycloak** URLs in every doc. Keycloak copies the request `Host` header
> into the token's `iss` claim. If you mix hosts, the `JwtDecoder` will
> reject the token (`issuer` mismatch), which is hard to debug.

## How the pieces fit (one Compose stack)

All services are defined in this workspace's `docker-compose.yml` and share
the `middleware` network:

| Stack | Services | Host ports |
|---|---|---|
| This workspace | `listings-api`, `listings-postgres`, `adminer`, `keycloak`, `keycloak-postgres` | API `8080`, Adminer `8082`, Keycloak `8081` (+ `9001` health), Postgres `5435` / `5436` |

Services find each other by service name over the network, never by
`localhost`. The API reaches Keycloak at `keycloak:8080` (Keycloak's internal
port).

> **Why did Keycloak move to 8081?** Because the API stays on 8080 for every
> TP. Two services cannot publish the same host port, so the one that is
> "added on top" (Keycloak) takes 8081. The API never changes its port.

## Run

### 1) Start the complete stack

```bash
docker compose up -d
docker compose ps
curl -fsS http://localhost:8080/actuator/health
curl -fsS http://localhost:9001/health/ready
```

`healthy` for `keycloak` means *ready* (realm imported): the healthcheck calls
`/health/ready` on Keycloak's **management port** (container 9000, published on
host **9001**). From the host:

```bash
curl -fsS http://localhost:9001/health/ready      # {"status": "UP", ...}
```

The health endpoints are **not** on the main port: `http://localhost:8081/health/ready`
answers 404.

Endpoints on the host:

- Admin console: <http://localhost:8081/admin> (`admin` / `admin`)
- Health (management port): <http://localhost:9001/health/ready>
- `alice` user console: <http://localhost:8081/realms/listings/account/>
  (`alice` / `secret`)
- accounts (password `secret`): `alice`, `bob` (role `seller`), `carol` (no role)
- issuer of the `listings` realm: `http://localhost:8081/realms/listings`
  (this is the value of `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI`)
- JWKS (public keys):
  <http://localhost:8081/realms/listings/protocol/openid-connect/certs>

The checks of each step are Bruno folders ("Verify with Bruno" below); the
folder of each step, the JWT claims and the Adminer checks are in
[`docs/verification.md`](docs/verification.md).

### 3) SPA (bonus, Step 7)

```bash
cd spa
python3 -m http.server 3000        # or any static file server
# open http://localhost:3000
```

The SPA imports `keycloak-js` 26.2.4 from a CDN (Keycloak 26 no longer serves
`/js/keycloak.js`) and calls the API at `http://localhost:8080` (see
`spa/js/config.js`). Serve it from `http://localhost:3000` or `:5500`: those
are the origins allowed by `realm.json`. The API needs CORS for that origin
(exercise Step 7).

## Verify with Bruno

The folder `bruno/` of this repo is a [Bruno](https://www.usebruno.com/)
collection: one folder per step (stack and realm, token and JWT, Bearer
validation, roles, identity from the token, Step 6 contracts), plus the TP1
checks replayed with Keycloak tokens. Install Bruno as in the TP1 README
("Verification tools"), then:

1. open the collection `bruno/` of this repo, select the environment `local`;
2. Steps 1 and 2: run their folder directly;
3. from Step 3b on, run the folder `Setup - tokens` first: it gets an access
   token for alice, bob, and carol (password grant, client `listings-api`).
   A token lives **5 minutes**: run it again when every request answers 401;
4. run the folder named in the `Verify` box: every test must be green.

The folder of each step: [`docs/verification.md` §5](docs/verification.md).

The TP1 collection sends HTTP Basic: after Step 3b it no longer applies. The
database stays readable in Adminer
(<http://localhost:8082>, TP1 stack).

## Stop

```bash
docker compose down       # stop the stack, keep database data
docker compose down -v    # optional: remove both database volumes and Keycloak data
```

## Tree

```
middleware-listings-tp/
├── .gitignore
├── bruno/                    # Bruno collection: one folder per step + TP1 replay
├── docker-compose.yml        # API + Keycloak + their PostgreSQL databases
├── realm/
│   └── realm.json            # realm "listings" — clients, users, roles, audience mapper
├── docs/
│   ├── primer.md             # Keycloak, OAuth2, OIDC, JWT, test strategy
│   └── verification.md       # start / stop, Bruno folder per step, claims, Adminer checks
├── realm-export/             # BONUS (Step 8b) — created by you: full realm export
│                             #   (kc.sh export, see exercise Appendix C); NOT under realm/
├── spa/                      # BONUS (Step 7) — keycloak-js + fetch
│   ├── index.html
│   ├── js/{config,auth,api,ui}.js
│   └── README-spa.md
├── README.md                 # this file
└── exercise.md               # the statement (core 1·2·3a·3b·4·5 + bonus 6·7·8)
```

## Useful links (project version)

- Keycloak 26.x — documentation: <https://www.keycloak.org/documentation>
- Keycloak — health checks (management port): <https://www.keycloak.org/server/health>
- Keycloak — Import & Export: <https://www.keycloak.org/misc/import-export>
- Spring Security 7.1 — OAuth2 Resource Server / JWT:
  <https://docs.spring.io/spring-security/reference/7.1/servlet/oauth2/resource-server/jwt.html>
- keycloak-js (JavaScript adapter): <https://www.keycloak.org/securing-apps/javascript-adapter>
- OIDC — Core: <https://openid.net/specs/openid-connect-core-1_0.html>

> TP rule: no `TODO`, no stub, no secret in production code.
> The passwords in `realm.json` (`secret`) are demos, not real secrets.
