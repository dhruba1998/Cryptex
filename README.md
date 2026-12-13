# Cryptex

Cryptex will give teams controlled access to application credentials through a web UI and API. It will track reported login outcomes to reduce accidental lockouts of external accounts.

## Start here

1. Read [Repository Guidelines](AGENTS.md) for working agreements and safety rules.
2. Read [Architecture and decisions](docs/ARCHITECTURE.md) for the agreed v1 behavior, proposed design and open choices.
3. Check [Active work](TODO.md#active-work) before selecting a [milestone task](TODO.md#milestone-index). The checkboxes are the progress record.

## Build

Use JDK 25 and set `JAVA_HOME` to its installation directory. The Maven wrapper downloads Maven 3.9.16 on first use. The first build needs access to Maven Central.

Run `.\mvnw.cmd clean verify` in PowerShell or `./mvnw clean verify` on Linux.

The build checks application startup and module boundaries, then creates an executable JAR. With JDK 25 on your PATH, run `java -jar target/cryptex-0.0.1-SNAPSHOT.jar`. Cryptex starts the Spring context and exits because no web server is configured yet.

## Local PostgreSQL 18

Start Docker with Linux containers and Compose v2 or newer. From the repository root, run `docker compose up -d --wait db db-test`. To start only the integration database, run `docker compose up -d --wait db-test`. Check both health and port mappings with `docker compose ps`.

| Service | Host | Database | User | Storage |
| --- | --- | --- | --- | --- |
| `db` | `127.0.0.1:55432` | `cryptex` | `cryptex_dev` | Named volume `dev-data` |
| `db-test` | `127.0.0.1:55433` | `cryptex_test` | `cryptex_test` | Memory only, cleared on stop |

Use only synthetic data. The two local administrator passwords in [compose.yaml](compose.yaml) are public development defaults. Never reuse them elsewhere. The application does not yet connect to either database.

### Reset the integration database

Run `docker compose up -d --wait --force-recreate --no-deps db-test`. This discards all test changes and reloads [two synthetic accounts](dev/postgres/test-seed.sql) in the separate `fixtures` schema. The `public` schema stays empty for migrations. The development service keeps running.

Check the seed with the following command. Expect IDs 1 and 2 with addresses under `example.invalid`.

```sh
docker compose exec -T db-test psql -U cryptex_test -d cryptex_test -c "SELECT id, email FROM fixtures.accounts ORDER BY id"
```

Run `docker compose down` to stop both services and retain development data. Adding `-v` deletes the development volume.

## Coding agents

[AGENTS.md](AGENTS.md) is the single shared instruction file. If a tool needs an explicit starting point, use “Read AGENTS.md first, then work on M1-01.” Substitute the assigned task ID.
