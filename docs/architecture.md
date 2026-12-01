# Architecture

One Mule 4 application that holds runnable examples of design and integration patterns, one folder per series. External systems are simulated inside the application with synthetic data.

## Context

```mermaid
flowchart LR
    Client[requests.http, curl or MUnit] -->|HTTP, port 8081| App[Mule application]
    App --> Solid[SOLID flows]
    App --> Eip[Integration pattern flows]
    Solid --> Sim[Simulated systems inside the app]
    Eip --> Sim
    Eip --> Store[(Object stores)]
    Eip --> Dir[(Local directories, file transfer)]
    Config[config/app.yaml] -.-> App
    Articles[Articles on brunosouzas.com] -.->|cite paths and endpoints| App
```

## Main flow

Each SOLID principle has a `before` flow, which breaks it, and an `after` flow, which follows it, on separate paths (`/<principle>/before/...` and `/<principle>/after/...`). The dependency inversion example, `after` version, shows configuration choosing an implementation:

```mermaid
sequenceDiagram
    participant C as Client
    participant F as dip-after-get-order
    participant R as Repository sub-flow
    participant B as dip-after-apply-order-rules
    C->>F: GET /dip/after/orders/{orderId}
    F->>R: flow-ref named by orders.repository
    alt order found
        R-->>F: order in the canonical shape
        F->>B: apply the business rule
        B-->>F: order with canCancel
        F-->>C: 200
    else unknown order
        R-->>F: APP:NOT_FOUND
        F-->>C: 404 from the global error handler
    end
```

The open/closed example uses the same idea: `payment.flow.<method>` in `app.yaml` names the sub-flow of each payment method.

## Module map

| Path | Content |
|---|---|
| `src/main/mule/global.xml` | HTTP listener, configuration properties and the global error handler |
| `src/main/mule/solid/<principle>/` | `<principle>-before.xml` and `<principle>-after.xml` for `srp`, `ocp`, `lsp`, `isp` and `dip` |
| `src/main/mule/eip/` | One folder per runnable integration pattern, plus `eip-global.xml` (the requester that calls this same app) |
| `src/main/resources/config/app.yaml` | Port, OCP payment routing, DIP repository choice and the EIP settings |
| `src/main/resources/dwl/` | DataWeave modules of the translation examples |
| `src/test/munit/solid/`, `src/test/munit/eip/` | MUnit suites, one per principle or pattern |
| `src/test/java/` | A test-only helper that creates a symbolic link for the file transfer suite, which Mule has no operation for |
| `docs/contracts/solid/` | RAML types of the LSP and ISP examples; documentation, not loaded by the app |
| `requests.http` | Sample requests |

The global error handler answers `APP:BAD_REQUEST` with 400, `APP:NOT_FOUND` with 404, `APP:CONFLICT` with 409, `APP:SERVICE_UNAVAILABLE` with 503, `APP:GATEWAY_TIMEOUT` with 504, `APP:COMPENSATION_FAILED` and any other error with 500, as JSON.

The file transfer example is the only one that uses the file system: its producer and consumer share an inbox directory (`eip.fileTransfer.*` in `app.yaml`; the inbox must exist at startup and defaults to the OS temporary directory). MUnit points the three directories under `target/` through system properties in [`pom.xml`](../pom.xml).

What each pattern example does is described in the [README](../README.md).

## Build, test and CI

[`.github/workflows/ci.yml`](../.github/workflows/ci.yml) runs on every pull request and on pushes to `main`: Java 17 and a checksum-verified Maven 3.9.11, then `mvn -B -ntp clean package -DskipMunitTests`. It uses no secrets.

CI does not run MUnit, which needs the Mule Enterprise runtime and credentials of the MuleSoft Enterprise repository. Run `mvn clean test` locally; the POM fails the build below 80% application coverage.

Nothing is deployed.

## Decision records

None in this repository.
