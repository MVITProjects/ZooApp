# NewZooApp (`zooapp`)

A Spring Boot REST API backend for managing zoos, animals, biological taxonomy (species, families, conservation statuses), and geographic locations (continents, countries, cities).

> **Project Status:** Early development / scaffolding. The Spring Boot application, test setup, PostgreSQL schema design, Docker Compose config, and Kubernetes manifests are in place. The application currently runs against an in-memory H2 database (`jdbc:h2:mem:zoodb`) with a smoke-test endpoint (`GET /hello`); JPA entities, repositories, services, and PostgreSQL wiring are next.

---

## Tech Stack

- **Java:** 21
- **Framework:** Spring Boot 4.2.0 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`)
- **Build Tool:** Maven (via included Maven Wrapper `./mvnw`)
- **Databases:**
  - **H2** (in-memory, currently active for local development & tests)
  - **PostgreSQL 18** (`postgres:18.4-alpine3.22`, target production database)
- **Architecture:** Hexagonal Architecture (Ports & Adapters), package-by-feature (see the [project constitution](.specify/memory/constitution.md))
- **Utilities:** Lombok, Spring Boot DevTools, H2 Console
- **Infrastructure:** Docker Compose, Kubernetes

---

## Project Structure

```text
NewZooApp/
├── .specify/
│   └── memory/
│       └── constitution.md    # Authoritative architecture rules (Ports & Adapters, CQRS, validation)
├── DiagramSQL/
│   ├── diagram.md             # Mermaid ER diagram, FK table, and legacy Spanish → English mapping
│   ├── zoo_database.dbml      # DBML schema definition (for dbdiagram.io)
│   └── zoo_database.sql       # Idempotent PostgreSQL DDL script (tables & indexes)
├── k8s/
│   └── full-postgres.yaml     # Kubernetes Secret, PVC, Deployment, and NodePort Service for PostgreSQL
├── src/
│   ├── main/
│   │   ├── java/com/zoo/zooapp/
│   │   │   ├── ZooappApplication.java
│   │   │   ├── continent/     # First feature (domain / application / infrastructure)
│   │   │   └── controller/HelloController.java
│   │   └── resources/application.yml
│   └── test/
│       └── java/com/zoo/zooapp/
│           ├── ZooappApplicationTests.java
│           └── controller/HelloControllerTest.java
├── compose.yaml               # Local PostgreSQL container setup
├── .env.example               # Environment variable template for Docker Compose
├── pom.xml                    # Maven configuration
├── AGENTS.md / CLAUDE.md      # Guidelines for AI coding agents
└── README.md
```

---

## Database Schema

The target PostgreSQL schema (`zoo` database) uses **UUID primary keys** (`DEFAULT gen_random_uuid()`) and consists of 9 tables:

- **Location hierarchy:** `continent` → `country` → `city` → `zoo` (`budget`, `size`)
- **Taxonomy:** `family` + `conservation_status` (unique `status_code` and `status_name`) → `species` (`common_name`, `scientific_name`)
- **Animals:** `animal` referencing `sex`, `species`, `country` (as `fk_origin`), and optionally `zoo` (`fk_zoo` is nullable)

For the full ER diagram, constraints, and legacy Spanish-to-English table mapping, see [`DiagramSQL/diagram.md`](DiagramSQL/diagram.md). The executable DDL is in [`DiagramSQL/zoo_database.sql`](DiagramSQL/zoo_database.sql), and the DBML definition is in [`DiagramSQL/zoo_database.dbml`](DiagramSQL/zoo_database.dbml).

---

## Getting Started

### Prerequisites

- **JDK 21+** (Maven Wrapper `./mvnw` is included, so a local Maven installation is not required)
- **Docker & Docker Compose** (optional, for running PostgreSQL locally)
- **kubectl / Minikube** (optional, for Kubernetes deployment)

### Run the Application

```bash
./mvnw spring-boot:run
```

By default, the app starts on `http://localhost:8080`:

- **Smoke-test endpoint:** `GET http://localhost:8080/hello` → `Hello World!`
- **H2 Web Console:** `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:zoodb`
  - Username: `sa`
  - Password: *(empty)*

### Run Tests

```bash
./mvnw test
```

### Package the Application

```bash
./mvnw clean package
```

---

## PostgreSQL Setup

### Option 1: Docker Compose

1. Copy the environment template and adjust values if needed:

   ```bash
   cp .env.example .env
   ```

2. Start PostgreSQL:

   ```bash
   docker compose up -d
   ```

3. Create the `zoo` database and apply the schema:

   ```bash
   docker exec -i postgres_db psql -U postgres -c "CREATE DATABASE zoo ENCODING 'UTF8';"
   docker exec -i postgres_db psql -U postgres -d zoo < DiagramSQL/zoo_database.sql
   ```

### Option 2: Kubernetes

Apply the PostgreSQL manifest (creates a `Secret`, `PersistentVolumeClaim`, `Deployment`, and `NodePort` `Service` on port `5432`):

```bash
kubectl apply -f k8s/full-postgres.yaml
```

> See comments in [`k8s/full-postgres.yaml`](k8s/full-postgres.yaml) if you want to switch from auto-provisioned `standard` storage to a host-mounted local `PersistentVolume` (e.g., for Minikube).

---

## Configuration

Application settings live in [`src/main/resources/application.yml`](src/main/resources/application.yml):

| Property | Current Value | Notes |
|---|---|---|
| `spring.application.name` | `zooapp` | Application name |
| `spring.datasource.url` | `jdbc:h2:mem:zoodb` | Temporary H2 in-memory DB |
| `spring.h2.console.enabled` | `true` | Available at `/h2-console` |
| `spring.jpa.open-in-view` | `false` | OSIV disabled; fetch relations explicitly |

Environment variables for Docker Compose are defined in `.env` (gitignored) based on [`.env.example`](.env.example):

- `DB_USER` (default: `postgres`)
- `DB_PASSWORD` (default: `postgres`)
- `DB_PORT` (default: `5432`)
- `DB_HOST` (default: `postgres_db`)
