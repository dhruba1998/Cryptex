# Cryptex v1 architecture and decisions

Use this brief for project requirements, [TODO.md](../TODO.md) for progress and [AGENTS.md](../AGENTS.md) for development conventions. The [original planning document](https://chatgpt.com/space/page_64348a12ab3c81918436ee7c344e1525) provides optional background. No external account is needed to use this brief.

## Confirmed stack

| Area | Decision |
| --- | --- |
| Application | One Java 25 LTS, Spring Boot 4 application in one Maven module |
| Structure | Modular monolith with Spring Modulith verification |
| Web | Thymeleaf and Spring Security with server-side sessions |
| Automation | Direct opaque bearer keys for personal and service identities. No JWT exchange in v1 |
| Persistence | PostgreSQL 18, Spring Data JPA with Hibernate, native SQL where needed |
| Schema | Flyway owns migrations. Set `spring.jpa.hibernate.ddl-auto=validate` |
| Deployment | Internal Linux server first. Keep a future cloud move possible |

## Access rules

- Admins invite users through a single-use link. Users set a local password. Admins create teams, appoint the first owner and add members. Membership alone grants no access.
- Admins cannot serve as owners or backups. An independent owning Team Owner must approve temporary access to a specific credential. For passwords the team cannot change, disclosure also requires the account’s explicit opt-in.
- Existing owners appoint additional owners. A designated backup gains owner rights only when promoted after the last active owner leaves. Preserve suspensions and holds.
- Owners manage and retrieve their own team’s credentials subject to protection policies. They customize Developer, Tester and Support roles and assign members. Check metadata and full retrieval permissions separately for UI and API.
- One team owns each account. A receiving owner grants roles and service accounts access within the share. Keep one credential version history, failure count and slot pool across all consumers. Revoking a share removes access through that share.
- Support standard login, API key, OAuth, database, SSH and certificate templates plus custom fields. Resolve one permanent ID or alias. Never substitute another credential. Replacement preserves identity.

## Request and feedback contract

1. Authenticate the caller and check current permissions for the requested account and channel. Personal key scope can only narrow the member’s explicit API permissions. A service account has its own grants. Metadata reads consume no slot.
2. Apply template defaults and account overrides. Require feedback by default for password logins. Owners can allow API exceptions or set UI retrieval to required feedback, optional feedback or disabled. Optional UI feedback reserves no slot.
3. For required feedback, reserve a slot atomically before disclosing the value. Count pending and held attempts once each. Available slots are `max(0, min(concurrencyLimit, failureThreshold - countedFailures) - pending - held)`. Both limits default to one. Keep each application account independent.
4. Return immediate errors without a secret or new attempt. Check `CREDENTIAL_SUSPENDED` first. With no capacity, use `CREDENTIAL_HELD` when unresolved holds occupy all slots and `CREDENTIAL_BUSY` when active logins occupy remaining capacity.
5. The script logs in once per application, reports the result immediately, then reuses its session. Retry delivery of the same report without repeating the login. A later business error leaves the login outcome unchanged.

| Outcome | Required behavior |
| --- | --- |
| `SUCCESS` | Release the slot. Reset consecutive rejections. Rolling-window failures remain until they age out. |
| `PASSWORD_REJECTED` | Count one confirmed rejection. Suspend UI and API distribution at the threshold. |
| `UNKNOWN` or missing report | Hold immediately on unknown or at the missed deadline. Neither increments nor resets failures. Time alone never frees a hold. |

Only a reliable late outcome or an owning Team Owner can resolve a hold. An owner can release an unverified attempt with a reason. Only an owning Team Owner may manually reactivate after verifying the account and password. An update or late success cannot reactivate it.

Send suspension and recovery notices to affected teams’ configured in-app, email and webhook destinations. No direct owner escalation. Cryptex cannot control reuse of a copied password.

## Access keys

Require expiration for both key types. Admins set separate maximum lifetimes and cap rotation overlap. The old key stops working at the earliest of explicit revocation, original expiry or overlap end. Both keys use the same account limits. Recommend service accounts for GitLab CI/CD while permitting scoped personal keys. No environment classification is required.

## Application layout

The entry point is `com.cryptex.CryptexApplication`. Its six direct subpackages group code by capability. `identity` covers authentication, `access` permissions, `vault` credentials, `protection` login attempts, `audit` history and `notification` delivery.

`ApplicationModulesTest` checks that Spring Modulith discovers all six packages and rejects dependency cycles and references to other modules' internal types. Expose operations through each module's base package.

## Proposed implementation

These are starting points for review. The checklist identifies decisions that remain open.

- Keep repositories and JPA entities internal.
- Use the same Java services for API and UI with distinct channel checks. Keep secrets out of initial HTML, logs and browser storage. Recheck access on Reveal or Copy. Bind feedback to the caller, attempt ID and credential version. Apply a report once.
- Use short transactions for reservation and feedback. Commit the reservation before disclosure. Never hold database locks across external authentication. Persist an incident and pending notification together. Deliver messages after commit.
- Hash local passwords and store one-way verifiers for random access keys. For retrievable secrets, consider authenticated envelope encryption per credential version. Keep the wrapping key outside PostgreSQL. Test recovery before live use.
- Bootstrap, session storage, encryption provider, host type, containers, hardware key support and unattended reboot policy remain open. See [development decisions](../TODO.md) marked **Decide**.

## Decision record

Update the relevant section when a decision is approved. Append the date, task ID, decision, reason and affected tests here. Preserve earlier entries when superseding a decision. Record unresolved questions in the tracker.

- 2026-12-13 (M1-03) — Placed the feature packages under `com.cryptex` so Spring Boot can discover components with its default scan. `CryptexApplicationTest` verifies startup. Module boundary checks are tracked in M1-04.

## After v1

Defer enterprise SSO, GitLab OIDC, Cryptex login lockout protection and dedicated database and SSH login integrations. The initial vault still stores database and SSH credentials.
