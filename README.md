# Cryptex

Cryptex will give teams controlled access to application credentials through a web UI and API. It will track reported login outcomes to reduce accidental lockouts of external accounts.

## Start here

1. Read [Repository Guidelines](AGENTS.md) for working agreements and safety rules.
2. Read [Architecture and decisions](docs/ARCHITECTURE.md) for the agreed v1 behavior, proposed design and open choices.
3. Check [Active work](TODO.md#active-work) before selecting a [milestone task](TODO.md#milestone-index). The checkboxes are the progress record.

## Build

Use JDK 25 and set `JAVA_HOME` to its installation directory. The Maven wrapper downloads Maven 3.9.16 on first use. The first build needs access to Maven Central.

Run `.\mvnw.cmd clean verify` in PowerShell or `./mvnw clean verify` on Linux.

Cryptex currently has a single Spring Boot 4.2.0 Maven module. The build produces an empty JAR until application sources are added in [M1-03](TODO.md#m1-foundation). There are no tests yet.

## Coding agents

[AGENTS.md](AGENTS.md) is the single shared instruction file. If a tool needs an explicit starting point, use “Read AGENTS.md first, then work on M1-01.” Substitute the assigned task ID.
