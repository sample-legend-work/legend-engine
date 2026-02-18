# Legend Engine Documentation

This directory contains detailed documentation for Legend Engine subsystems and features.

## Table of Contents

### Analytics
- [Lineage](analytics/lineage/lineage.md) -- Model and store lineage analysis for traceability and impact assessment
- [Search](analytics/search/search.md) -- Summary document generation for packageable elements to power search solutions

### Authentication
- [Overview](authentication/README.md) -- Authentication framework overview and navigation
- [Concepts](authentication/concepts.md) -- Core concepts: Identity, Credential, AuthenticationSpecification, CredentialProvider
- [Model Examples](authentication/model-examples.md) -- Pure grammar examples for authentication specifications
- [AWS Model Examples](authentication/aws-model-examples.md) -- AWS Secrets Manager integration examples
- [Code Examples](authentication/code-examples.md) -- Java code examples for configuring vaults and building credentials
- [Code Organization](authentication/code-organization.md) -- Module layout for authentication code

### Compiler
- [Compiler Extension Processor](compiler/compiler-extension-processor.md) -- How to define multi-pass compiler extension processors

### Connection
- [New Connection Framework](connection/new-connection-framework.md) -- PoC for the extensible connection acquisition framework

### Data Quality
- [Data Quality Overview](data-quality/data-quality-overview.md) -- Structural validations, model constraints, and service post validations
- [Service Post Validations](data-quality/service-post-validations.md) -- Defining and executing validation assertions against service output

### External Formats
- [Overview](externalFormat/README.md) -- ExternalFormat concepts, SchemaSet, and Binding metamodel
- [Bindings](externalFormat/bindings/README.md) -- Linking external format schemas to Pure models
- [Adding a New External Format](externalFormat/steps-to-add-new-external-format.md) -- Step-by-step guide to contributing a new format

### Generation
- [Artifact Generation](generation/ArtifactGeneration.md) -- Defining ArtifactGenerationExtension and the SDLC pipeline

### GraphQL
- [GraphQL Integration](graphQL/graphQL.md) -- End-to-end GraphQL support: metamodel, grammar, compiler, transpiler, and execution

### Java
- [Java Code Generation](java/codeGen.md) -- Pure-to-Java code generation framework: factories, projects, serialization, and expression generation

### PCT (Pure Compatibility Testing)
- [Overview](pct/overview.md) -- Getting started with PCT
- [Conventions](pct/conventions.md) -- Style and practice guidelines for PCT functions and tests
- [Taxonomy](pct/taxonomy.md) -- Grammar, Essential, Standard, and Relation function categories
- [Concepts & Glossary](pct/concepts-glossary.md) -- Key concepts: Pure Runtime, Target Runtime, Native Functions, Routing
- [Pure Function How-To](pct/purefunction-howto.md) -- Adding a Pure platform function
- [Native Function How-To](pct/native-howto.md) -- Adding a Java-native platform function
- [Wiring How-To](pct/wiring-howto.md) -- Wiring functions to target databases
- [Expected Failures How-To](pct/expected-failures-howto.md) -- Running database-specific PCT tests and logging expected failures

### Queries
- [Queries](queries/queries.md) -- Comprehensive query specification: routing, query elements, graph fetch trees, serialization

### Store Extensions
- [Relational](store/extensions/Relational/) -- Relational store extension documentation
- [Service Store](store/extensions/ServiceStore/) -- Service store extension documentation
