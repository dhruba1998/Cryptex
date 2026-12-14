# Cryptex

Cryptex will give teams controlled access to application credentials through a web UI and API. It will track reported login outcomes to reduce accidental lockouts of external accounts.

## Start here

1. Read [Repository Guidelines](AGENTS.md) for working agreements and safety rules.
2. Read [Architecture and decisions](docs/ARCHITECTURE.md) for the agreed v1 behavior, proposed design and open choices.
3. Check [Active work](TODO.md#active-work) before selecting a [milestone task](TODO.md#milestone-index). The checkboxes are the progress record.

## Build

Use JDK 25 and set `JAVA_HOME` to its installation directory. The Maven wrapper downloads Maven 3.9.16 on first use. The first build needs access to Maven Central.

Start the [PostgreSQL test service](#local-postgresql-18) with `docker compose up -d --wait db-test`. Run `.\mvnw.cmd clean verify` in PowerShell or `./mvnw clean verify` on Linux. The build checks module boundaries and starts the application against `cryptex_test` on port 55433.

`MigrationTest` uses a temporary schema in `cryptex_test` and [test-only migrations](src/test/resources/db/fixture/). It checks that Hibernate rejects the old schema and that Flyway upgrades an existing account without losing data. The test removes its schema after each run.

To run the executable JAR locally, start `docker compose up -d --wait db` and run `java "-Duser.timezone=UTC" -jar target/cryptex-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev` with JDK 25. Use UTC in the application JVM, as in the Maven tests, to avoid PostgreSQL connection failures from unsupported host time zone aliases. The application exits after startup because no web server is configured yet.

The `dev` profile selects the persistent Compose database. Outside local development, supply `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` through the runtime environment. Flyway manages the schema using migrations in `src/main/resources/db/migration/`. Hibernate validates mappings at startup with `spring.jpa.hibernate.ddl-auto=validate`.

## Local PostgreSQL 18

Start Docker with Linux containers and Compose v2 or newer. From the repository root, run `docker compose up -d --wait db db-test`. To start only the integration database, run `docker compose up -d --wait db-test`. Check both health and port mappings with `docker compose ps`.

| Service | Host | Database | User | Storage |
| --- | --- | --- | --- | --- |
| `db` | `127.0.0.1:55432` | `cryptex` | `cryptex_dev` | Named volume `dev-data` |
| `db-test` | `127.0.0.1:55433` | `cryptex_test` | `cryptex_test` | Memory only, cleared on stop |

Use only synthetic data. The two local administrator passwords in [compose.yaml](compose.yaml) are public development defaults. Never reuse them elsewhere.

### Reset the integration database

Run `docker compose up -d --wait --force-recreate --no-deps db-test`. This discards all test changes and reloads [two synthetic accounts](dev/postgres/test-seed.sql) in the separate `fixtures` schema. The `public` schema starts empty for Flyway. The development service keeps running.

Check the seed with the following command. Expect IDs 1 and 2 with addresses under `example.invalid`.

```sh
docker compose exec -T db-test psql -U cryptex_test -d cryptex_test -c "SELECT id, email FROM fixtures.accounts ORDER BY id"
```

Run `docker compose down` to stop both services and retain development data. Adding `-v` deletes the development volume.

## Coding agents

[AGENTS.md](AGENTS.md) is the single shared instruction file. If a tool needs an explicit starting point, use “Read AGENTS.md first, then work on M1-01.” Substitute the assigned task ID.
