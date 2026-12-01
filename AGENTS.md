# mulesoft-patterns-examples: project context

Stack: Mule 4, MUnit, Maven, GitHub Actions
Delivery: E reference
Model: reference
Integration branch: `main`
Data: none
Article: none

- Build: `mvn -B clean package -DskipMunitTests` (what CI runs on every pull request, `.github/workflows/ci.yml`; no credentials needed)
- Test: `mvn clean test` (MUnit, fails below 80% application coverage; needs the MuleSoft Enterprise repository credentials in `~/.m2/settings.xml`, so it runs locally before each pull request, not in CI)
- Run locally: `mvn clean package`, run the app on a local Mule 4.9 runtime and call the endpoints in `requests.http`
- Deliver and verify: `nothing is deployed; CI green on the merge commit, and the paths and requests.http endpoints that brunosouzas-content: writing/solid-in-mulesoft/ and writing/integration-patterns-in-mulesoft/ cite still resolve on main`

## Purpose

A catalogue of runnable Mule 4 examples of design and integration patterns, one series per folder, each with MUnit tests and an accompanying article series.

- **SOLID** (`solid/`, complete): before-and-after examples of the five SOLID principles. Each principle has a **before** endpoint that breaks the principle and an **after** endpoint that follows it, and MUnit tests show where the two behave the same and where the "before" version causes problems.
- **Enterprise Integration Patterns** (`eip/`, in progress): one folder and one MUnit suite per runnable pattern, using HTTP, object stores and the Scheduler only (and the Aggregators module for the aggregator, and the File connector on the local disk for the file transfer), so the app runs with no external systems. Wave 1 (idempotent receiver, correlation identifier), wave 2 (content-based router, message filter, splitter, aggregator, recipient list, scatter-gather), wave 3 (message translator, canonical data model, content filter, claim check, content enricher) wave 4 (request-reply, return address, event-driven consumer, polling consumer, competing consumers, channel adapter) wave 5 (guaranteed delivery, transactional client, message expiration, invalid message channel), wave 6 (process manager) and wave 7 (wire tap, file transfer) are runnable; the patterns and their endpoints are listed in [README.md](README.md#enterprise-integration-patterns). Patterns that need a broker (publish-subscribe, dead letter channel, point-to-point channel) are documented with Anypoint MQ configuration in the wiki, not here; do not simulate a broker with VM queues. Object stores are in memory except the guaranteed delivery outbox and the process manager's process state and reply receipts, which are persistent by design; this app has no transactional connector, so the transactional client shows a compensation, not a rollback.

HTTP endpoint paths are referenced by published articles; do not change them when moving files.

EIP examples use Bruno's MuleSoft naming rules (BRU-NAME-1 to BRU-NAME-3, `packs/mulesoft-naming/pack.yaml` of `brunosouzas/smithy`); SOLID keeps the names its published articles quote.

## Technology declarations

- `app.runtime = 4.9.17` — [pom.xml](pom.xml).
- `mule.maven.plugin.version = 4.9.1` — [pom.xml](pom.xml).
- `munit.version = 3.7.1` — [pom.xml](pom.xml).
- `mule.http.connector.version = 1.11.3` — [pom.xml](pom.xml).
- `mule.objectstore.connector.version = 1.3.2` — [pom.xml](pom.xml).
- `mule.aggregators.module.version = 1.1.5` — [pom.xml](pom.xml).
- `mule.file.connector.version = 1.5.7` — [pom.xml](pom.xml).
- `Declared minimum Mule runtime 4.9.0` — [mule-artifact.json](mule-artifact.json).

These are source declarations, not evidence of installed runtimes. Maven properties may describe build/test dependencies rather than supported runtime minima; unresolved expressions remain inherited until verified.

## Layout and operation sources

Top-level source/documentation directories: `docs`, `src`.

- `src/main/mule/global.xml`: shared global configuration (HTTP listener, properties, error handler) for every series.
- `src/main/mule/eip/eip-global.xml`: configuration shared by the EIP examples only (HTTP requester to this app).
- `src/main/resources/dwl/<domain>/`: DataWeave modules (the canonical data model's translators, the message translator's code table).
- `src/main/mule/eip/<pattern>/`: one folder per EIP pattern, holding its flows and its own global elements (object stores); `src/test/munit/eip/<pattern>-test-suite.xml` is its suite.
- `src/main/mule/<series>/`, `src/test/munit/<series>/`, `docs/contracts/<series>/`: flows, MUnit suites and contracts of one series (`solid`, `eip`).
- [README.md](README.md).
- [docs/architecture.md](docs/architecture.md): keep it in step with a change of structure or CI.
- [mule-artifact.json](mule-artifact.json).
- [pom.xml](pom.xml).

GitHub default branch inspected on 2026-10-06: `main`. Release bases are defined by the project sources, separately from that setting. Build/publish commands mentioned by those sources are context, not authorization.

## Project rules

Before planning, reviewing or changing this project, read [the applicable project rules](rules/README.md).

- Tracker: Linear brunosouzas, team SW, label `mulesoft`.
- OpenSpec: no: every change takes the small path.
- Merges stay with Bruno (`rules/README.md`), stricter than level 1 of `delivery:merge-gates` on purpose.
- Releases: none. When an article cites a version, Bruno creates an `article-<slug>` tag (not `v*`).
- Articles cite this repository (`brunosouzas-content: writing/solid-in-mulesoft/`, `brunosouzas-content: writing/integration-patterns-in-mulesoft/`): keep the endpoints in `requests.http` and the paths they link answering after a merge.
