[![FINOS - Incubating](https://cdn.jsdelivr.net/gh/finos/contrib-toolbox@master/images/badge-incubating.svg)](https://finosfoundation.atlassian.net/wiki/display/FINOS/Incubating)
[![Build CI](https://github.com/finos/legend-engine/actions/workflows/build.yml/badge.svg?branch=master)](https://github.com/finos/legend-engine/actions/workflows/build.yml)
[![Maven Central](https://img.shields.io/maven-central/v/org.finos.legend.engine/legend-engine-server.svg)](https://central.sonatype.com/namespace/org.finos.legend.engine)

# Legend Engine

The execution engine for the [Legend](https://legend.finos.org/) data management platform. Legend Engine provides:

- **Pure Parser & Compiler** -- Parses and compiles the [Pure](https://legend.finos.org/docs/getting-started/legend-language) modeling language into an executable graph.
- **Execution Engine** -- Generates and executes execution plans given a Pure function, a Mapping, and a Runtime. Plans are cross-compiled to target runtimes such as relational databases, NoSQL stores, and external format processors.
- **Model Transformers** -- Applies transformations written in the Pure language to convert between model representations.

## Table of Contents

- [Project Structure](#project-structure)
- [Documentation](#documentation)
- [Development Setup](#development-setup)
  - [Prerequisites](#prerequisites)
  - [Building](#building)
  - [IDE Configuration](#ide-configuration)
  - [Running the Server](#running-the-server)
  - [Running memSQL Tests on Mac](#running-memsql-tests-on-mac)
  - [Starting Pure IDE](#starting-pure-ide)
  - [Debugging Pure Code](#debugging-pure-code)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [License](#license)

## Project Structure

The repository is organized into the following top-level modules:

| Module | Description |
|--------|-------------|
| `legend-engine-core` | Core engine functionality: language, compilation, execution planning, and shared infrastructure |
| `legend-engine-config` | Server configuration and HTTP server modules |
| `legend-engine-application-query` | Query application support |
| `legend-engine-xts-*` | Extension modules for stores, formats, analytics, and integrations (see below) |

Key extension modules (`legend-engine-xts-*`):

| Extension | Description |
|-----------|-------------|
| `legend-engine-xts-relationalStore` | Relational database connectivity and SQL generation |
| `legend-engine-xts-mongodb` | MongoDB store support |
| `legend-engine-xts-elasticsearch` | Elasticsearch store support |
| `legend-engine-xts-serviceStore` | REST/HTTP service store support |
| `legend-engine-xts-graphQL` | GraphQL integration (query and schema) |
| `legend-engine-xts-json` | JSON external format (serialization/deserialization) |
| `legend-engine-xts-xml` | XML external format |
| `legend-engine-xts-flatdata` | Flat data (CSV, fixed-width) external format |
| `legend-engine-xts-avro` | Avro external format |
| `legend-engine-xts-protobuf` | Protocol Buffers external format |
| `legend-engine-xts-authentication` | Authentication framework |
| `legend-engine-xts-identity` | Identity management |
| `legend-engine-xts-analytics` | Analytics (lineage, search) |
| `legend-engine-xts-data-space` | Data space support |
| `legend-engine-xts-dataquality` | Data quality validation |
| `legend-engine-xts-persistence` | Persistence framework |
| `legend-engine-xts-service` | Service definition and execution |
| `legend-engine-xts-java` | Java platform binding and code generation |
| `legend-engine-xts-snowflake` | Snowflake-specific extensions |
| `legend-engine-xts-diagram` | Diagram support |
| `legend-engine-xts-generation` | Code and artifact generation |

## Documentation

Detailed documentation lives in the [`docs/`](docs/) directory. See the [Documentation Index](docs/README.md) for a full listing covering topics such as:

- [Authentication](docs/authentication/README.md)
- [Compiler Extensions](docs/compiler/compiler-extension-processor.md)
- [Connection Framework](docs/connection/new-connection-framework.md)
- [Data Quality](docs/data-quality/data-quality-overview.md)
- [External Formats](docs/externalFormat/README.md)
- [GraphQL Integration](docs/graphQL/graphQL.md)
- [Java Code Generation](docs/java/codeGen.md)
- [Lineage Analytics](docs/analytics/lineage/lineage.md)
- [PCT (Pure Compatibility Testing)](docs/pct/overview.md)
- [Queries](docs/queries/queries.md)

## Development Setup

### Prerequisites

- **JDK 11** or later
- **Maven 3.6+**

### Building

```bash
mvn install
```

### IDE Configuration

Given the size of the project, developers should consider using parallelism to speed up build times, given enough RAM is provided.

**IntelliJ IDEA recommended settings:**

| Setting | Location | Suggested Value |
|---------|----------|-----------------|
| Thread Count | `Preferences > Build, Execution, Deployment > Build Tools > Maven` | `4` (adjust to your machine) |
| Shared build process heap size (Mbytes) | `Preferences > Build, Execution, Deployment > Compiler > Java Compiler` | `30000` (adjust to your machine) |
| Clear output directory on rebuild | `Preferences > Build, Execution, Deployment > Compiler` | **Disabled** |

> **Warning**
> Disabling `Clear output directory on rebuild` is important -- it prevents the removal of generated resources needed to run the servers from the IDE.

### Running the Server

1. Run the `Main` class `org.finos.legend.engine.server.Server` with the parameters:
   ```
   server legend-engine-config/legend-engine-server/legend-engine-server-http-server/src/test/resources/org/finos/legend/engine/server/test/userTestConfig.json
   ```
2. Open http://127.0.0.1:6300 in a browser to verify the server is running.
3. The Swagger UI is available at http://127.0.0.1:6300/api/swagger.

### Running memSQL Tests on Mac

Follow the [SingleStoreDB Docker guide for Apple Silicon](https://github.com/singlestore-labs/singlestoredb-dev-image?tab=readme-ov-file#how-to-run-the-docker-image-on-apple-silicon-m1m2-chips).

### Starting Pure IDE

If you are making changes to the Pure codebase, it is highly recommended to spin up the Pure IDE application:

1. Run the `Main` class `org.finos.legend.engine.ide.PureIDELight` with the parameters:
   ```
   server legend-engine-pure/legend-engine-pure-ide/legend-engine-pure-ide-light-http-server/src/main/resources/ideLightConfig.json
   ```
2. Open http://127.0.0.1:9200/ide in a browser.

### Debugging Pure Code

![Debugging](docs/debug.gif)

Use the `meta::pure::ide::debug()` function to set breakpoints in Pure code. Execute the `go` function with _F9_ -- execution pauses at the breakpoint and prints a **summary** containing the current stack and accessible variables.

**Debug commands** (entered in the Pure IDE terminal while paused):

| Command | Description |
|---------|-------------|
| `debug` or `debug summary` | Print the breakpoint summary |
| `debug <pure expression>` | Evaluate an expression with access to all in-scope variables (e.g. `debug $f->map(x \| $x->type())`) |
| `debug abort` | Stop the current execution |

Press _F9_ again to resume execution to the next breakpoint or to completion.

**Caveats:**
- Editing code while paused on a breakpoint will cause evaluation errors. Complete or abort the current execution first.
- `print` statements inside debug expressions do not appear on the console. Evaluate to a string value instead.

## Roadmap

Visit the [Legend roadmap](https://github.com/finos/legend#roadmap) to learn about upcoming features.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for repo-specific guidelines. For the broader Legend contribution process, visit the [Legend Contribution Guide](https://github.com/finos/legend/blob/master/CONTRIBUTING.md).

## License

Copyright 2020 Goldman Sachs

Distributed under the [Apache License, Version 2.0](http://www.apache.org/licenses/LICENSE-2.0).

SPDX-License-Identifier: [Apache-2.0](https://spdx.org/licenses/Apache-2.0)

