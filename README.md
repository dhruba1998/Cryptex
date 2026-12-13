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

## Coding agents

[AGENTS.md](AGENTS.md) is the single shared instruction file. If a tool needs an explicit starting point, use “Read AGENTS.md first, then work on M1-01.” Substitute the assigned task ID.
