# Contributing to Legend Engine

For the general Legend contribution process (CLA, code of conduct, etc.), visit the [Legend Contribution Guide](https://github.com/finos/legend/blob/master/CONTRIBUTING.md).

The sections below cover guidelines specific to this repository.

## Development Environment

- **JDK 11** or later and **Maven 3.6+** are required.
- Run `mvn install` from the repository root to build the full project.
- See the [Development Setup](README.md#development-setup) section in the README for IDE configuration tips and instructions on running the server and Pure IDE.

## Repository Layout

Legend Engine follows a modular Maven structure:

- `legend-engine-core/` -- Core language, compilation, and execution planning.
- `legend-engine-config/` -- Server configuration and HTTP server modules.
- `legend-engine-xts-*/` -- Extension modules. Each extension is self-contained with its own sub-modules for Pure code, protocol, grammar, compilation, and execution.

When adding a new extension, follow the module naming convention `legend-engine-xts-{name}` and mirror the sub-module structure of an existing extension (e.g. `legend-engine-xts-json`).

## Making Changes

1. Fork the repository and create a feature branch from `master`.
2. Keep commits focused -- one logical change per commit.
3. Follow the existing code style and conventions of the module you are editing.
4. Add or update tests for any behavioral changes.
5. Run `mvn install` (or at least `mvn install -pl <your-module> -am`) to verify your changes compile and tests pass.
6. Open a pull request against `master` with a clear description of the change and its motivation.

## Extension Development

Most contributions involve adding or modifying an extension module. Useful references:

- [Compiler Extension Processor](docs/compiler/compiler-extension-processor.md) -- How to define a multi-pass compiler processor for a new element type.
- [Adding a New External Format](docs/externalFormat/steps-to-add-new-external-format.md) -- End-to-end guide for contributing a new external format.
- [Artifact Generation](docs/generation/ArtifactGeneration.md) -- How to define an `ArtifactGenerationExtension`.
- [PCT (Pure Compatibility Testing)](docs/pct/overview.md) -- How to add and test Pure platform functions.

## Code Conventions

- Java source follows the project's [Checkstyle configuration](checkstyle.xml).
- Pure files follow the conventions described in the [PCT Conventions guide](docs/pct/conventions.md): one file per PCT function, `camelCase` function names, lowercase package names, and mandatory docstrings.
- Use existing libraries and utilities rather than introducing new dependencies.

## Reporting Issues

Open an issue on GitHub with a clear title and reproduction steps. Include the Legend Engine version (or commit SHA) and any relevant logs or stack traces.
