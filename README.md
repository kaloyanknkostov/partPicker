# 🖥️ PCPartPicker BG

A full-stack **PC part picker** clone focused on **Bulgarian component prices**. Browse PC parts, compare prices from local merchants, assemble builds with per-category slots, and get automatic compatibility checks — all in Bulgarian leva (BGN) with Euro conversion.

Built with **Java 21 · Spring Boot 4.1 · PostgreSQL · Flyway · Thymeleaf · HTMX · Tailwind CSS 3**.

---

## ✨ Features

| Area | Details |
|---|---|
| **Product Catalog** | Browse CPUs, GPUs, motherboards, RAM, storage, PSUs, cases, coolers, and monitors with search, category filtering, and sorting (price / name / newest) |
| **Build Assembler** | Pick one part per category into a session-based PC build; view the running total in BGN & EUR |
| **Compatibility Engine** | Automatic warnings: CPU ↔ motherboard socket, RAM type, form factor, cooler socket support, PSU wattage estimates |
| **Shareable Builds** | Every build gets a unique public ID — share a read-only link with anyone |
| **Price Import Pipeline** | Admin-only console to import real prices from Pazaruvaj (with stub adapters for Plasico and JAR Computers) |
| **Price History** | Every import creates a `PriceSnapshot` for future price-over-time analysis |
| **Seed Catalog** | Ships with 70+ realistic Bulgarian-priced parts so the app is usable out of the box |
| **HTMX Interactivity** | Search filtering, build panel updates, and admin imports all use HTMX partial swaps — no full page reloads |
| **REST API** | JSON endpoints at `/api/parts` and `/api/builds/{publicId}` for headless access |
| **Security** | Spring Security with form + HTTP Basic login; admin pages behind `ROLE_ADMIN` |

---

## 🏗️ Architecture

```
bg.kaloyan.pcpartpicker
├── config/             # SecurityConfig, AdminProperties
├── domain/             # JPA entities: Product, PcBuild, BuildItem, Offer, Merchant, ...
├── importing/          # Source adapter pattern (Pazaruvaj, Plasico, JAR)
├── repository/         # Spring Data JPA repositories
├── seed/               # SampleCatalogLoader — seeds demo parts on startup
├── service/            # BuildService, ProductCatalogService, CompatibilityService, MoneyParser
└── web/
    ├── api/            # REST controllers (ProductApiController, BuildApiController)
    ├── CatalogController       # /parts, /parts/{id}
    ├── BuildController         # /list, /builds/items, /builds/{publicId}
    ├── AdminImportController   # /admin/imports
    ├── LoginController         # /login
    └── GlobalExceptionHandler
```

### Domain Model

```
Product ──< ProductSpec        (key-value specs: socket, memory_type, tdp, ...)
Product ──< Offer ──> Merchant (per-merchant pricing)
Product ──< PriceSnapshot      (historical price captures)
PcBuild ──< BuildItem ──> Product (one item per PartCategory)
ImportRun                      (audit log of each import execution)
```

### Key Enums

- **`PartCategory`** — `CPU`, `MOTHERBOARD`, `RAM`, `STORAGE`, `GPU`, `PSU`, `CASE`, `COOLER`, `MONITOR`
- **`SourceType`** — `PAZARUVAJ`, `PLASICO`, `JAR_COMPUTERS`, `SEED`
- **`ImportStatus`** — `RUNNING`, `SUCCESS`, `PARTIAL`, `FAILED`

---

## 📋 Prerequisites

- **Java 21+** (project compiles with `java.version=21`)
- **Maven 3.9+** (or use system `mvn`)
- **Docker & Docker Compose** (for PostgreSQL)
- **Node.js & npm** (only if you need to rebuild Tailwind CSS)

---

## 🚀 Quick Start

The fastest way is to use the included startup script:

```bash
chmod +x start.sh
./start.sh
```

Or run manually:

```bash
# 1. Start PostgreSQL
docker compose up -d

# 2. (Optional) Rebuild Tailwind CSS
npm install
npm run build:css

# 3. Start the Spring Boot app
mvn spring-boot:run
```

Open **http://localhost:8080** — you'll be redirected to the build list.

### Admin Console

Navigate to **http://localhost:8080/admin/imports** to import prices from external sources.

Default credentials: `admin` / `admin`

Override via environment variables:

```bash
APP_ADMIN_USERNAME=myuser APP_ADMIN_PASSWORD=secret mvn spring-boot:run
```

---

## ⚙️ Configuration

All settings live in [`application.yml`](src/main/resources/application.yml) and can be overridden with environment variables:

| Variable | Default | Description |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/pcpartpicker_bg` | PostgreSQL JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | `pcpartpicker` | DB username |
| `SPRING_DATASOURCE_PASSWORD` | `pcpartpicker` | DB password |
| `APP_ADMIN_USERNAME` | `admin` | Admin login username |
| `APP_ADMIN_PASSWORD` | `admin` | Admin login password |
| `APP_SEED_ENABLED` | `true` | Load demo catalog on startup |

---

## 🗂️ Project Structure

```
pcpartPicker/
├── docker-compose.yml              # PostgreSQL 17 Alpine
├── pom.xml                         # Maven build with Spring Boot 4.1
├── package.json                    # Tailwind CSS build scripts
├── tailwind.config.js              # Custom colors: ink, mint, signal, gold
├── start.sh                        # One-command startup script
└── src/
    ├── main/
    │   ├── java/bg/kaloyan/pcpartpicker/
    │   │   ├── PcPartPickerBgApplication.java
    │   │   ├── config/             # Security, admin properties
    │   │   ├── domain/             # 11 entity/enum classes
    │   │   ├── importing/          # 9 classes (adapter pattern)
    │   │   ├── repository/         # 5 Spring Data repos
    │   │   ├── seed/               # Demo data loader
    │   │   ├── service/            # 8 service classes
    │   │   └── web/                # 6 controllers (MVC + REST)
    │   └── resources/
    │       ├── application.yml
    │       ├── db/migration/       # Flyway V1 schema
    │       ├── static/
    │       │   ├── css/            # input.css → app.css (Tailwind)
    │       │   └── images/         # SVG placeholders per category
    │       └── templates/          # Thymeleaf: 6 pages + 4 fragments
    └── test/java/                  # 4 test classes
```

---

## 🔌 API Endpoints

### Pages (Thymeleaf + HTMX)

| Method | Path | Description |
|---|---|---|
| `GET` | `/` | Redirect → `/list` |
| `GET` | `/parts` | Product catalog with search & filters |
| `GET` | `/parts/{id}` | Product detail page with specs & offers |
| `GET` | `/list` | Current session build |
| `POST` | `/builds/items` | Add product to build (HTMX partial) |
| `POST` | `/builds/items/remove` | Remove category from build |
| `GET` | `/builds/{publicId}` | Shared build (read-only) |
| `GET` | `/login` | Login form |
| `GET` | `/admin/imports` | Import console (ADMIN) |
| `POST` | `/admin/imports` | Trigger import run (ADMIN) |

### REST API (JSON)

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/parts?category=&q=&page=` | Paginated product search |
| `GET` | `/api/parts/{id}` | Product detail with specs & offers |
| `GET` | `/api/builds/{publicId}` | Build summary with compatibility issues |

---

## 🧪 Tests

```bash
mvn test
```

| Test | Covers |
|---|---|
| `PcBuildTest` | Build entity logic, total calculation |
| `CompatibilityServiceTest` | Socket/RAM/form-factor/PSU compatibility rules |
| `MoneyParserTest` | Bulgarian/European price string parsing |
| `PazaruvajAdapterTest` | HTML parsing of Pazaruvaj product cards |

Tests use **Testcontainers** with PostgreSQL for integration tests.

---

## 🎨 Frontend Stack

- **Thymeleaf** — Server-side HTML rendering with fragment support
- **HTMX 2.0** — Partial page swaps via `hx-get`, `hx-post`, `hx-target`, `hx-swap`
- **Tailwind CSS 3** — Utility-first CSS with custom theme colors:
  - `ink` (#172026) — dark text
  - `mint` (#0f766e) — primary accent
  - `signal` (#dc2626) — errors/alerts
  - `gold` (#b7791f) — warnings

### Rebuilding CSS

```bash
npm install              # first time only
npm run build:css        # one-time build
npm run watch:css        # live rebuild during development
```

---

## 📊 Price Data & Import Pipeline

The app uses an **adapter pattern** for importing prices from external sources:

1. **`SourceAdapter`** — interface with `supports()` and `fetch()` methods
2. **`PazaruvajAdapter`** — scrapes product listings from pazaruvaj.com using Jsoup
3. **`PlasicoAdapter`** / **`JarComputersAdapter`** — stub adapters ready for implementation
4. **`ImportService`** — orchestrates imports, deduplicates products, creates price snapshots, and logs `ImportRun` results

Each import creates audit records so you can trace what was imported, when, and any failures.

> **Note:** If a source blocks automated requests or changes their HTML, the seeded demo catalog keeps the app fully usable while you update the parser.

---

## 🐳 Docker

The included `docker-compose.yml` runs **PostgreSQL 17 Alpine** with:
- Database: `pcpartpicker_bg`
- User/Password: `pcpartpicker` / `pcpartpicker`
- Port: `5432`
- Health checks enabled
- Persistent volume: `pcpartpicker_pgdata`

---

## 📜 License

This is a personal portfolio project.
