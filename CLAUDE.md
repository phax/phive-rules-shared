# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**phive-rules-shared** is a single-artifact Java library providing the *shared base* used by all validation rule modules of [PHIVE](https://github.com/phax/phive) (Philip Helger Integrative Validation Engine): the registration SPI, the discovery/registration engine, and the small set of helper classes that every rule module (in `phive-rules-foundations` **and** in `phive-rules`) depends on.

It was extracted in 2026 from `phive-rules-foundations` (where it lived as the `phive-rules-foundation-api` module in package `com.helger.phive.rules.foundation`) into this standalone repository, and in the process the package was renamed to **`com.helger.phive.rules.shared`**. It is versioned independently: `1.0.x` is based on phive 12 / ph-schematron 10 (Java 17), **`2.0.0`** moved to phive 13 / ph-schematron 11 (Java 21).

Part of the Peppol solution stack: https://github.com/phax/peppol

The library version is available at runtime via `com.helger.phive.rules.shared.CPhiveRulesSharedVersion.BUILD_VERSION` (and `BUILD_TIMESTAMP`), read from `src/main/resources/phive-rules-shared-version.properties` via ph-commons `BuildVersionInfo.readFromClassPath` (needs ph-commons 12.9.2 or later). That file is filtered by Maven (`${project.version}`, `${maven.build.timestamp}`); `pom.xml` filters all `*.properties` resources of that module, so do not add `.properties` files there containing `${...}` that must stay literal.

## Build Commands

```bash
mvn clean install        # Build, test and install to the local repo
mvn test                 # Run the tests only
mvn test -Dtest=SPITest  # Run a single test class
```

Java 21 is the minimum (required by phive 13 and ph-schematron 11); `java.version` is set in the POM. CI builds/tests on 21 and 25 and deploys snapshots from 21. Use `j21 && mvn ...` locally.

### Relationship to the rest of the ecosystem

- The dependency direction is strictly `phive-rules` → `phive-rules-foundations` → **`phive-rules-shared`**. This library sits at the bottom and must **not** depend on any of them.
- Consumers depend on this artifact as `com.helger.phive.rules:phive-rules-shared`, so **this project must be installed/released before `phive-rules-foundations` (and therefore `phive-rules`) builds**. Locally: run `mvn install` here first.
- Because it is consumed as a `SNAPSHOT` until released, sibling projects that reference a `-SNAPSHOT` version (currently `2.0.0-SNAPSHOT`) need it present in the local `~/.m2` (or deployed) before they compile.

## Architecture

Single Maven module, single Java package `com.helger.phive.rules.shared`, plain JAR packaging.

```
phive-rules-shared/
├── src/main/java/com/helger/phive/rules/shared/
│   ├── IValidationRulesRegistrarSPI.java     # The SPI every rule module implements
│   ├── ValidationRulesRegistrar.java         # ServiceLoader-based discovery/registration engine
│   ├── DVRHelper.java                        # DVRCoordinate creation with version parsing
│   ├── PhiveRulesHelper.java                 # createXslt1/2/3 (prebuilt XSLT executors), requireVESID
│   ├── PhiveRulesCIIHelper.java              # createXslt2CiiD16B/D22B (CII namespace contexts)
│   ├── PhiveRulesUBLHelper.java              # createXslt2Ubl20..25, createUBL21NSContext
│   ├── PhiveRulesInitializationException.java # Thrown when a prerequisite VES is missing
│   ├── PhiveRulesXsltProcessor.java          # Shared XSLT processor instances SAXON and PHOXTROT
│   └── PhiveRulesTestHelper.java             # Test utilities (isContentCorrect, registry checks) used by rule modules
├── src/test/java/com/helger/phive/rules/shared/
│   ├── SPITest.java                          # Validates the META-INF/services declarations
│   └── PhiveRulesTestHelperTest.java         # isContentCorrect with in-memory SCH/XSLT resources
├── src/main/resources/{LICENSE,NOTICE}
└── src/etc/{javadoc.css,license-template.txt}
```

### Key types

- `IValidationRulesRegistrarSPI` — the SPI every rule module implements (annotated `@IsSPIInterface`). Each rule module ships a `{Format}ValidationSPI` implementation, listed in its own `src/main/resources/META-INF/services/com.helger.phive.rules.shared.IValidationRulesRegistrarSPI` file, and delegates `registerValidationRules` to its `init…` method(s). Implementations with cross-module dependencies declare them via `getAllPrerequisites()`; the default implementation returns an empty list.
- `ValidationRulesRegistrar` — `registerAllValidationRules (registry)` discovers all SPI implementations on the classpath via the JDK `ServiceLoader`, then registers them in rounds: an implementation is only invoked once every coordinate from its `getAllPrerequisites()` is present in the registry, otherwise it is deferred and retried in a later round. If a full round passes with no progress, the remaining prerequisites are considered unresolvable and an `IllegalStateException` is thrown.
- `DVRHelper` — `createCoordinate (…)` wraps `DVRCoordinate.create`, converting a checked `DVRVersionException` into an `IllegalArgumentException`.
- `PhiveRulesInitializationException` — runtime exception thrown when a prerequisite VES coordinate is missing.
- `PhiveRulesHelper` / `PhiveRulesCIIHelper` / `PhiveRulesUBLHelper` — build a `ValidationExecutorSchematron` for a prebuilt Schematron XSLT with the matching namespace context: `PhiveRulesHelper.createXslt1/2/3 (res, nsCtx, xsltProcessor, timeZone)` for XSLT 1.0/2.0/3.0 (`ValidationExecutorSchematronBuilder.xslt1/2/3`), `PhiveRulesUBLHelper.createXslt2Ubl20..25 (res, xsltProcessor, timeZone)` and `PhiveRulesCIIHelper.createXslt2CiiD16B/D22B (...)` for XSLT 2.0. XSLT processor and time zone are nullable (`null` means the phive default, Saxon, and the system time zone). The old `createXSLT (res, nsCtx)`, `createXSLT_UBL20..25 (res)` and `createXSLT_CII_D16B/D22B (res)` are deprecated for removal since 2.0.0.
- `PhiveRulesXsltProcessor` — the public constants `SAXON` and `PHOXTROT`: one immutable instance each, shared by all rule modules (since 2.0.0; the modules had package-private `CXsltProcessor` copies before). Rule modules pass them to the `createXslt…` methods.
- `PhiveRulesTestHelper` — registry based checks (since 2.0.0) used by every rule module's tests: `getAllMissingRuleResources (registry)`, `getAllIncorrectRuleResources (registry)` and `getAllTestFileFailures (registry, testFiles[, afterEachFile])`. Each validation executor is checked only once, even if it is part of several VES. They return lists of failure messages instead of asserting, so that this library has no JUnit dependency (JUnit and `jaxb-impl`, for the SVRL parsing, are test scope only). `isContentCorrect (executor)` verifies that the rule resource behind a validation executor is valid (XSD is skipped; each Schematron validation type of phive 13 is parsed via the matching `ph-schematron` resource type). It takes phase, parameters and XSLT processor from a `ValidationExecutorSchematron` and passes the XSLT version of the validation type, so prebuilt XSLTs are checked against their declared version. The XSLT processor must always be set explicitly (Saxon if the executor has none), because `phive-xml` puts both Saxon and phoxtrot on the class path and ph-schematron 11 then refuses to pick one.

### Dependencies

Deliberately minimal — document-binding libraries are only **optional** dependencies (needed only by the CII/UBL helpers):

| Dependency | Scope | Purpose |
|---|---|---|
| `slf4j-api` | compile | Logging facade |
| `phive-xml` | compile | PHIVE XML validation API (transitively brings ph-commons, ph-diver and ph-schematron incl. Saxon and phoxtrot) |
| `ph-cii-d16b`, `ph-cii-d22b` | compile, optional | Namespace contexts for `PhiveRulesCIIHelper` |
| `ph-ubl20` … `ph-ubl25` | compile, optional | Namespace contexts for `PhiveRulesUBLHelper` |
| `junit` | test | Test framework (JUnit 4) |
| `jaxb-impl` | test | JAXB implementation for the SVRL parsing in the `getAllTestFileFailures` test (version from the imported `jaxb-bom`) |
| `slf4j-simple` | test | Test logging |
| `ph-unittest-support-ext` | test | `SPITestHelper` and other test utilities |

The POM is **self-contained**: it inherits directly from `com.helger:parent-pom` and imports the BOMs (`ph-commons-bom`, `ph-schematron-bom` 11.x, `ph-diver-bom`, `phive-bom` 13.x, `ph-cii-bom`, `ph-ubl-bom`) itself, rather than inheriting a project-specific parent. Check `pom.xml` for the exact versions.

## Imports & Annotations

This codebase uses **ph-commons 12.x** (restructured packages) and **JSpecify** nullness annotations. When writing or editing Java:
- Nullness: `org.jspecify.annotations.{NonNull,Nullable}` — never `javax.annotation.*` or `jakarta.annotation.*`.
- Core utilities live under `com.helger.base.*`, `com.helger.annotation.*` and `com.helger.collection.commons.*` (e.g. `com.helger.annotation.Nonempty`, `com.helger.annotation.concurrent.Immutable`, `com.helger.base.enforce.ValueEnforcer`, `com.helger.collection.commons.ICommonsList`) — not the old monolithic `com.helger.commons.*`.
- SPI markers come from `com.helger.annotation.style` (`@IsSPIInterface`, `@IsSPIImplementation`, `@ReturnsMutableCopy`).

## Testing

- **Framework:** JUnit 4
- **Test logging:** SLF4J Simple
- `SPITest` calls `SPITestHelper.testIfAllSPIImplementationsAreValid ()` to validate the `META-INF/services` registration. This library ships the SPI *interface* only (no implementation of its own), so the test guards the declaration mechanics.
- `PhiveRulesTestHelperTest` runs `isContentCorrect` on in-memory Schematron and XSLT resources (use distinct resource IDs, ph-schematron caches by ID).

## Packaging

Plain JAR (`<packaging>jar</packaging>`).
