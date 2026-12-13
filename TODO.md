# Cryptex v1 task tracker

Use this checklist for progress, [the local design brief](docs/ARCHITECTURE.md) for requirements and [AGENTS.md](AGENTS.md) for working agreements. Start with [M1-01](#m1-foundation) on a fresh project.

## Active work

Use one row per active, blocked or paused task. Replace the empty row on the first claim. When handing off, mark the row paused and include enough information for another agent to resume.

| Task ID | Owner or branch | State | Files in scope | Checks and results | Blocker or next action |
| --- | --- | --- | --- | --- | --- |
| — | — | — | — | — | — |

## How to use this list

- Each contributor takes one unclaimed task at a time. Follow prerequisites and check for overlapping files. Coordinate assignments outside this file when using separate checkouts.
- On handoff, inspect the existing diff and confirm ownership before resuming. Preserve other contributors’ entries. Leave unfinished boxes open.
- Keep IDs stable and reference them in commits or merge requests. Split oversized tasks with suffixes such as `M5-08a`.
- Check a box after the behavior is demonstrated, relevant tests pass and affected docs are updated. Remove the completed row and include verification evidence in the handoff or review.
- Items marked **Decide** are open choices. Record accepted decisions in the [local brief](docs/ARCHITECTURE.md#decision-record) with the task ID. Adjust affected tasks as needed.
- Use synthetic secrets until the release review. Exercise external logins against test doubles. Cryptex can stop new retrievals but cannot prevent reuse of a copied password.

## Milestone index

| Milestone | Tasks | Checkpoint |
| --- | ---: | --- |
| [M1 Foundation](#m1-foundation) | 11 | Clean build and a race for the last slot |
| [M2 Identity and sessions](#m2-identity-and-sessions) | 11 | An invited user signs in and out |
| [M3 Teams and permissions](#m3-teams-and-permissions) | 14 | A team shares and revokes access |
| [M4 Credential vault](#m4-credential-vault) | 15 | A synthetic secret survives a version change |
| [M5 External account protection](#m5-external-account-protection) | 19 | A held slot survives restart |
| [M6 Access keys and automation API](#m6-access-keys-and-automation-api) | 16 | A local script and a GitLab job complete the flow |
| [M7 Audit, notifications and operations](#m7-audit-notifications-and-operations) | 11 | A team receives a redacted incident notice |
| [M8 Release readiness](#m8-release-readiness) | 14 | Recovery works without the original host |
| **Total** | **111** | Count checked boxes for progress. |

**First technical checkpoint** — M1-08 tests the hardest assumption early. Keep this experiment small. M5-19 and M6-12 verify the actual application behavior.

## M1 Foundation

**Prerequisite** — Start here.

**Exit check** — A fresh checkout builds, starts against PostgreSQL 18 and passes the architecture checks.

- [x] `M1-01` Create a single Maven project with the wrapper, Java 25 LTS and Spring Boot 4. Verify a clean build on a development machine.
- [x] `M1-02` Add a project `.gitignore` for build output, local config and secrets. Check the initial change list for unrelated workspace files.
- [ ] `M1-03` Create the root `CryptexApplication` and feature packages. Proposed names are `identity`, `access`, `vault`, `protection`, `audit` and `notification`.
- [ ] `M1-04` Add a Spring Modulith verification test. Temporarily introduce an illegal cross-package import, observe the failure, then remove the import.
- [ ] `M1-05` Configure local PostgreSQL 18 and an isolated integration test database. Document how to start and reset the test database with synthetic data.
- [ ] `M1-06` Connect Spring Data JPA and Flyway. Set `spring.jpa.hibernate.ddl-auto=validate` and test startup against an empty database.
- [ ] `M1-07` Add a migration test that upgrades a populated fixture and fails on an incompatible entity mapping.
- [ ] `M1-08` Run an early PostgreSQL experiment with two independent transactions competing for a single synthetic slot. Assert exactly one reservation commits. Keep this test separate from the production workflow in M5.
- [ ] `M1-09` Add a Thymeleaf page shell and shared error view. Confirm an error page shows no exception details or configuration values.
- [ ] `M1-10` Add a GitLab CI build and test job using the Maven wrapper. Keep live credentials out of the build.
- [ ] `M1-11` Write the verified build, test and local run commands in `README.md` and align `AGENTS.md` with the actual Maven paths and conventions.

## M2 Identity and sessions

**Prerequisite** — M1.

**Exit check** — An invited user can sign in and sign out. Disabling the user ends access.

- [ ] `M2-01` Add user and invitation migrations. Give users stable IDs independent of usernames and future SSO identities.
- [ ] `M2-02` Add Spring Security with a browser session chain and a separate API chain that denies unauthenticated calls. Test that browser cookies cannot authenticate API requests.
- [ ] `M2-03` Provide one-time setup for the first Admin. Confirm setup cannot be repeated and no default password ships.
- [ ] `M2-04` Build an Admin invitation form. Return a single-use activation link through a development mail sink and reject public registration.
- [ ] `M2-05` Build the activation form. Let the invitee set a username and password. Test expired, superseded and replayed links.
- [ ] `M2-06` Store only adaptive password hashes. Test correct and incorrect passwords and verify the stored record excludes the plaintext.
- [ ] `M2-07` Implement Thymeleaf sign-in and logout. Check session renewal on sign-in, invalidation on logout and CSRF rejection for unsafe browser requests.
- [ ] `M2-08` **Decide** the session store, idle and absolute lifetimes and sensitive actions requiring fresh sign-in. Record the chosen settings.
- [ ] `M2-09` Enforce the session settings and secure cookie attributes. Test expiry using a controllable clock.
- [ ] `M2-10` Add Admin user deactivation. Deny subsequent requests from an already open session and preserve the user's audit identity.
- [ ] `M2-11` Add a minimal audit writer for sign-in and user administration events. Test that invitation links, passwords and session cookies never appear.

## M3 Teams and permissions

**Prerequisite** — M2.

**Exit check** — A new member starts with no access. Owners can delegate only within their team's rights.

- [ ] `M3-01` Create teams and memberships with a Flyway migration. Give Admins a page to create teams and add existing users.
- [ ] `M3-02` Support first-owner appointment by an Admin at team creation. Allow only current owners to promote other members afterward.
- [ ] `M3-03` Enforce Admin and owner or backup incompatibility in both directions. Test self-appointment and indirect role changes.
- [ ] `M3-04` Let an owner designate an eligible backup. Show the designation without granting owner rights early.
- [ ] `M3-05` Promote the eligible backup exactly once when the last active owner leaves. Test that a remaining active owner prevents promotion.
- [ ] `M3-06` **Decide** the recovery procedure when no eligible backup remains. Document who acts and how the action is audited.
- [ ] `M3-07` Seed independent Developer, Tester and Support templates per team. Editing one team's role must leave other teams unchanged.
- [ ] `M3-08` Build role creation, customization and assignment screens. Verify an unassigned member cannot access credentials.
- [ ] `M3-09` **Decide** how multiple roles combine and which management actions can be delegated. Write a permission matrix with denial cases.
- [ ] `M3-10` Implement one permission evaluator for the UI and API with denied, metadata and complete access. Test each channel independently using sample resource IDs.
- [ ] `M3-11` Allow an owning team to cap a receiving team's permissions. Test that a receiving owner cannot change policies or reshare the account.
- [ ] `M3-12` Let receiving owners assign shared access to their roles within the cap. Verify narrowing or revoking the share takes effect on the next request.
- [ ] `M3-13` Support temporary Admin access requests for a credential ID. Require independent owner approval, a reason and expiration. Reject self-approval.
- [ ] `M3-14` Enforce per-account disclosure settings for externally managed passwords. Confirm that approval alone cannot override disabled disclosure.

## M4 Credential vault

**Prerequisite** — M3.

**Exit check** — An owner can save a synthetic secret, find its metadata and replace its value without changing its identity.

- [ ] `M4-01` **Decide** the encryption library, key-provider interface and field classification rules. Review a storage diagram before writing any secret data.
- [ ] `M4-02` Create application, account, alias and version tables. Enforce one owning team per account and separate protected values from metadata.
- [ ] `M4-03` **Decide** duplicate-account detection, alias changes and retirement. Define how to prevent a retired alias silently pointing at a different account.
- [ ] `M4-04` Resolve exact IDs and aliases. Test missing, ambiguous and unauthorized references and independent applications with matching usernames.
- [ ] `M4-05` Add a development key provider for synthetic records. Reject missing keys without silently generating replacements.
- [ ] `M4-06` Implement the proposed authenticated encryption flow with a fresh data key per version. Verify tampered data and ciphertext copied to another record fail.
- [ ] `M4-07` Store the encrypted payload, wrapped data key and wrapping key ID. Inspect test rows and logs for accidental plaintext.
- [ ] `M4-08` Create the username/password template and validate required fields. Add the owner create and edit forms.
- [ ] `M4-09` Add external API key, OAuth client and database templates. Test round trips with synthetic values.
- [ ] `M4-10` Add SSH key and certificate templates. Check multiline values survive storage without formatting changes.
- [ ] `M4-11` Add custom fields and key-value templates. Verify a protected field cannot appear in a metadata response.
- [ ] `M4-12` Build the credential list and detail pages. Render only authorized metadata and test the raw HTML for hidden secrets.
- [ ] `M4-13` Save a new credential version without changing ID or alias. Test that a replacement alone never reactivates a suspended account.
- [ ] `M4-14` Connect the M3 sharing, temporary approval and disclosure screens to real credential records. Test owner, recipient and Admin views.
- [ ] `M4-15` Add resumable rewrapping for routine master key rotation. Interrupt a batch, resume it and verify records protected by both versions are readable.

## M5 External account protection

**Prerequisite** — M4.

**Exit check** — A protected UI login works end to end. A race for the last slot never discloses two credentials.

- [ ] `M5-01` Persist account policies and attempts linked to the caller, account, credential version and deadline. Preserve state across restarts.
- [ ] `M5-02` Apply template defaults with per-account overrides. Default protected password accounts to one slot, one confirmed rejection and mandatory feedback.
- [ ] `M5-03` Add an owner policy screen for concurrency, failure threshold, counting mode, rolling window, API exceptions and UI retrieval mode.
- [ ] `M5-04` **Decide** feedback deadlines, voluntary reports, out-of-order results and stale versions. Define expiry rules for external tokens and certificates separately from password rejection.
- [ ] `M5-05` Implement consecutive counting. Test rejection, success and rejection leaves one counted failure before suspension.
- [ ] `M5-06` Implement rolling-window counting. Test the same sequence inside and outside the configured window.
- [ ] `M5-07` Compute capacity from the lower of configured concurrency and remaining failures. Subtract pending and held attempts and clamp free slots to zero.
- [ ] `M5-08` Reserve capacity atomically for an authorized caller. Commit the attempt before disclosure and release database locks before the external login.
- [ ] `M5-09` Return immediate `CREDENTIAL_BUSY`, `CREDENTIAL_HELD` or `CREDENTIAL_SUSPENDED` errors without a secret or new attempt. Test mixed holds and active attempts.
- [ ] `M5-10` Decrypt only the authorized version after reservation. Recheck access and suspension before disclosure. Simulate a revoked grant and a proven pre-disclosure failure.
- [ ] `M5-11` Record `SUCCESS` once and release its slot immediately. Replaying a report must leave all counters unchanged.
- [ ] `M5-12` Record `PASSWORD_REJECTED` once. Suspend at the threshold across all teams and both channels. Verify a later success cannot reopen access.
- [ ] `M5-13` Hold an explicit `UNKNOWN` immediately. Convert missing feedback to a hold at the deadline. Neither case changes the failure count.
- [ ] `M5-14` Accept reliable late feedback for the same attempt. Test late and duplicated results racing with an owner resolution.
- [ ] `M5-15` Build the held-attempt review page. Permit only an owning Team Owner to release one hold with a required reason and an audit entry.
- [ ] `M5-16` Build manual reactivation with owner confirmation of external access and password validity. Reject actions by receiving teams.
- [ ] `M5-17` Implement Reveal and Copy with server-side checks, no-store responses and a feedback form. Test required, optional and disabled modes plus metadata-only views.
- [ ] `M5-18` Test a stale browser tab after access is revoked. Reveal must return no secret and consume no slot.
- [ ] `M5-19` Run the real reservation race on two app instances. Restart with a held slot and verify it remains occupied while a different account stays available.

## M6 Access keys and automation API

**Prerequisite** — M5.

**Exit check** — Local and GitLab clients can acquire and report once using scoped keys, without a separate login request.

- [ ] `M6-01` Add personal and service account key records with public IDs, one-way verifiers, expiry, scope and revocation state. Show each secret once.
- [ ] `M6-02` Build the personal key form. Offer only credentials with explicit API access. Test that later role expansion cannot enlarge existing key scope.
- [ ] `M6-03` Add team-owned service accounts with per-credential grants and no interactive login. Support multiple applications and receiving-team assignments within sharing limits.
- [ ] `M6-04` Authenticate direct opaque bearer keys on API routes. Reject invalid keys, browser-only sessions and use of API keys for UI sign-in.
- [ ] `M6-05` Recheck identity, active membership, key scope, roles and shares on each request. Test revocation, deactivation and team removal with existing keys.
- [ ] `M6-06` **Decide** initial key lifetimes, overlap limits and the effect of reducing a maximum on issued keys. Record separate personal and service account settings.
- [ ] `M6-07` Build Admin key policy controls. Enforce mandatory expiry, separate configurable maxima and shorter creator-selected lifetimes for both types.
- [ ] `M6-08` Add key revocation and rotation with configurable overlap. End old-key access at the earliest of expiry, overlap end and revocation. Test each cutoff.
- [ ] `M6-09` **Decide** whether an authorized replacement key can report a predecessor's pending attempt. Document expiry, revocation and rotation cases.
- [ ] `M6-10` Implement credential acquisition by ID or alias through the same workflow as the UI. Verify immediate errors and per-account reporting exemptions.
- [ ] `M6-11` Implement feedback by attempt ID. Reject unrelated callers, avoid duplicate counts and test the replacement-key decision.
- [ ] `M6-12` Test a simultaneous UI and API request for the last slot of a shared credential. Both keys during rotation must share the same limits.
- [ ] `M6-13` Publish an API contract and sanitized examples for metadata, acquisition, feedback and error handling. Include an example that retries only a lost report.
- [ ] `M6-14` Run a browser automation example against a synthetic portal. Sign in once, report promptly and reuse the session even if a later task fails.
- [ ] `M6-15` Run a REST example against a stub. Distinguish confirmed rejection from ambiguous responses and keep session tokens out of feedback.
- [ ] `M6-16` Run a synthetic GitLab job with a team key. Verify a scoped personal key also works and a departed developer's key loses access without breaking the team identity.

## M7 Audit, notifications and operations

**Prerequisite** — M6.

**Exit check** — Teams can investigate and resolve an incident without exposing credentials in messages or logs.

- [ ] `M7-01` Extend audit coverage to grants, retrieval, key changes, policy edits, holds and reactivation. Record actor, time, IDs, reason and result.
- [ ] `M7-02` Build a team-scoped audit history with filters for time, credential and attempt ID. Test that unrelated teams cannot see events.
- [ ] `M7-03` **Decide** who configures destinations, which additional events warrant alerts and how long operational records are retained.
- [ ] `M7-04` Add team destination settings for in-app notices, email groups and webhooks. Test who may edit each team's settings.
- [ ] `M7-05` Persist a pending notification alongside suspension or reactivation in the same transaction. Verify that a failed commit produces no notice.
- [ ] `M7-06` Deliver in-app notices to owning and currently authorized receiving teams. Check team membership and incident access on open.
- [ ] `M7-07` Deliver group email and verify that no separate personal owner alert or escalation is generated.
- [ ] `M7-08` Deliver webhooks to approved destinations. Use an event ID and test rejection of disallowed destinations.
- [ ] `M7-09` Retry failed deliveries after commit. Verify receiver outages cannot reverse a suspension and revoked teams receive no queued notices.
- [ ] `M7-10` Add operational health checks and metrics for pending attempts, held slots and failed deliveries. Keep labels free of account details and secrets.
- [ ] `M7-11` Scan test logs, audit views, job output, email and webhook payloads for synthetic secret markers. Fail the test on any leak.

## M8 Release readiness

**Prerequisite** — M7 for release. Start infrastructure decisions during M1.

**Exit check** — An isolated on-premises rehearsal passes security, upgrade and recovery checks before any live secrets are onboarded.

- [ ] `M8-01` **Decide** physical host or VM, standalone JAR or container, runtime ownership and who patches Linux and Java. Record the deployment choice.
- [ ] `M8-02` **Decide** master key storage, reboot unlock policy and recovery custodians. Document the procedure when the original host is lost.
- [ ] `M8-03` Connect the selected production key provider using test keys. Fail closed on missing keys and ensure the development provider cannot activate in production.
- [ ] `M8-04` Configure the internal HTTPS endpoint and restricted application and database identities. Test access from an approved client and denial from an unauthorized one.
- [ ] `M8-05` Create independent encrypted backups of PostgreSQL and recovery material. Record which key versions each retained backup requires.
- [ ] `M8-06` Restore snapshots from before and after rotation on a clean host. Verify synthetic decryption and reconcile revocations, suspensions and holds before enabling reads.
- [ ] `M8-07` Test reboot, unavailable key storage and restart. Document operator steps and verify the service never issues an unreadable or fallback credential.
- [ ] `M8-08` Exercise the compromise response on synthetic data. Include escalation to external owners for passwords the team cannot replace.
- [ ] `M8-09` Run all migrations on an empty database and a prior-release fixture. Verify `validate`, encrypted records, grants and unresolved attempts after upgrade.
- [ ] `M8-10` Run concurrent UI and API tests under load and simulate interrupted responses. Verify unrelated accounts continue and no duplicate login slots are issued.
- [ ] `M8-11` Review permissions and secret handling across the UI, API, database, logs and backups. Resolve blocking findings and retain sanitized test evidence.
- [ ] `M8-12` Rehearse deployment and rollback on internal Linux. Record migration compatibility, recovery steps and a smoke test using a synthetic account.
- [ ] `M8-13` Publish the operator and integration guides. Include invitation, ownership recovery, key rotation, failed login investigation and manual reactivation.
- [ ] `M8-14` Review the v1 acceptance scenarios against the brief. Record remaining risks, recovery test results and a go or no-go decision before using real credentials.

## After v1

Keep these items outside the v1 task count. Revisit enterprise SSO, GitLab OIDC, protection against lockouts of Cryptex's own users, and dedicated database and SSH login integrations. Storage of database and SSH credentials is included in M4.
