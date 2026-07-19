# PCPartPicker BG

A PC part picker for Bulgarian prices. Browse components, compare merchant offers in BGN (with EUR conversion), assemble a build with one slot per category, and get compatibility warnings as you go.

Built with Java 21, Spring Boot, PostgreSQL, Flyway, Thymeleaf, HTMX, and Tailwind CSS.

<p align="center">
  <img src="docs/builder.png" alt="System builder with selected CPU and motherboard" width="48%" />
  &nbsp;
  <img src="docs/parts.png" alt="CPU catalog with filters and build sidebar" width="48%" />
</p>

## Motivation

Building a PC in Bulgaria usually means opening five shop tabs, converting prices in your head, and hoping the CPU you liked actually fits the motherboard you almost bought. International pickers are polished, but their catalogs and pricing rarely match what you can actually order locally.

PCPartPicker BG started as a way to close that gap: one place to browse Bulgarian-priced parts, drop them into a build, and see socket, RAM, form-factor, and PSU issues before you pay. The goal is simple — spend less time reconciling spreadsheets and more time deciding what to buy.

## Quick Start

**Requirements:** Java 21+, Maven 3.9+, Docker & Docker Compose.

```bash
chmod +x start.sh
./start.sh
```

Then open [http://localhost:8080](http://localhost:8080).

Or start the pieces yourself:

```bash
docker compose up -d
mvn spring-boot:run
```

Useful pages once it is running:

- Catalog: [http://localhost:8080/parts](http://localhost:8080/parts)
- Your build: [http://localhost:8080/list](http://localhost:8080/list)

Stop PostgreSQL with `./start.sh --stop`.

## Usage

### Browse and build

1. Open `/parts` and filter by category, search, or sort (price, name, newest).
2. Open a product for specs and merchant offers.
3. Add parts to your session build — one item per category.
4. Check `/list` for the running total in BGN and EUR, plus compatibility warnings.

Share a build with its public link: `/builds/{publicId}`.

### Admin imports

Price imports live at `/admin/imports` and require an admin account. Set both variables before starting:

```bash
APP_ADMIN_USERNAME=myuser APP_ADMIN_PASSWORD=secret mvn spring-boot:run
```

From the console you can run imports against configured sources; each run records results and price snapshots.

### Configuration

Override defaults with environment variables:

| Variable | Default | Description |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/pcpartpicker_bg` | PostgreSQL JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | `pcpartpicker` | DB username |
| `SPRING_DATASOURCE_PASSWORD` | `pcpartpicker` | DB password |
| `APP_ADMIN_USERNAME` | empty | Admin username (pair with password) |
| `APP_ADMIN_PASSWORD` | empty | Admin password |
| `APP_SEED_ENABLED` | `true` | Load sample catalog on startup |

### REST API

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/parts?category=&q=&page=` | Paginated product search |
| `GET` | `/api/parts/{id}` | Product detail with specs and offers |
| `GET` | `/api/builds/{publicId}` | Build summary with compatibility issues |

### Frontend CSS

Rebuild Tailwind when you change styles:

```bash
./start.sh --build-css
# or
npm install
npm run build:css
npm run watch:css   # live rebuild while developing
```

### Tests

```bash
mvn test
```

## Contributing

Issues and pull requests are welcome.

1. Fork the repo and create a branch from `main`.
2. Keep changes focused; match the existing style and package layout.
3. Run `mvn test` before opening a PR.
4. Describe what changed and why in the PR description.

For local work, prefer `./start.sh` so Postgres and the app stay in sync. If you touch templates or CSS, rebuild with `npm run build:css` (or `--build-css`) so the UI matches what reviewers will see.
