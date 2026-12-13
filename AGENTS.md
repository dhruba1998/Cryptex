# Repository Guidelines

Cryptex is a team credential vault for browser and REST automation. Start with [architecture and decisions](docs/ARCHITECTURE.md) and the [task tracker](TODO.md). Keep all coding agent instructions in this root `AGENTS.md` so every tool uses the same guidance.

## Start or Resume Work

- Check `git status --short --branch` and inspect relevant changes. Preserve others’ work. Leave unrelated files alone and stage only intended paths.
- Follow the user's requested scope. For implementation, use the assigned task or the first eligible unclaimed task in the current milestone. Review its prerequisites and exit check.
- Claim one task in [Active work](TODO.md#active-work) before editing. Record your identifier, files and next step. Coordinate shared migrations, build files and contracts before concurrent edits. Claims in separate checkouts need a shared issue or explicit coordination.
- Keep proposals and open decisions distinct from approved requirements. Record accepted changes in the local brief.

## Structure and Style

Use a single Maven module with Java 25, Spring Boot 4 and Spring Modulith verification. Group `src/main/java` by business capability. Keep repositories and entities internal. Share Java policy checks across UI and API.

Place Thymeleaf views in `src/main/resources/templates/`, static assets in `static/` alongside templates, and Flyway migrations in `db/migration/`. Add migrations without rewriting applied ones. Keep Hibernate on `validate`.

Follow the configured formatter. Until configured, use four spaces for Java, PascalCase types and camelCase methods.

## Build and Testing

Check [README.md](README.md) for current tooling. Once the wrapper exists, run `./mvnw verify` on Linux or `.\mvnw.cmd verify` in PowerShell. Report missing prerequisites and skipped checks.

Mirror packages under `src/test/java`. Name tests by behavior, such as `unknownResultHoldsSlot`. Exercise locking against PostgreSQL 18. Use synthetic credentials and stub external logins. Keep secrets out of logs, fixtures, screenshots and handoffs.

## Completion and Review

Check off only verified work. Remove its claim. For incomplete work, leave the box open and record changed paths, checks, blockers and the next action. Preserve other rows.

After verifying each task, create a separate local commit before starting the next task. Include the task changes and the corresponding `TODO.md` update. Use a short, meaningful commit message starting with the task ID when assigned, for example `M5-08 Reserve the final slot atomically`.

Reference task IDs in merge requests. Describe behavior, tests and permission changes. Include redacted screenshots for UI changes.
