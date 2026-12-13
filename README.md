# phive-rules-shared

<!-- ph-badge-start -->
[![Sonatype Central](https://maven-badges.sml.io/sonatype-central/com.helger.phive.rules/phive-rules-shared/badge.svg)](https://maven-badges.sml.io/sonatype-central/com.helger.phive.rules/phive-rules-shared/)
[![javadoc](https://javadoc.io/badge2/com.helger.phive.rules/phive-rules-shared/javadoc.svg)](https://javadoc.io/doc/com.helger.phive.rules/phive-rules-shared)

> If this project saved you some time or made your day a little easier, a star would mean a lot — it helps others find it too.
<!-- ph-badge-end -->

The shared base library for [PHIVE](https://github.com/phax/phive) (Philip Helger Integrative Validation Engine) validation rule modules - pronounced `[ˈfaɪv]`.

This project holds the **shared registration SPI and helper classes** used across the whole phive-rules ecosystem:

* `IValidationRulesRegistrarSPI` - the SPI every rule module implements to register its validation execution sets. All implementations are discovered from the classpath via the JDK `ServiceLoader` mechanism.
* `ValidationRulesRegistrar` - the discovery/registration engine that invokes every discovered SPI implementation, resolving cross-module prerequisite ordering automatically (deferring and retrying an implementation until its prerequisites are present).
* `DVRHelper` - creates `DVRCoordinate` instances with version parsing.
* `PhiveRulesInitializationException` - thrown when a prerequisite VES is missing.
* `PhiveRulesTestHelper` - test utilities (`isContentCorrect`) used by every rule module's tests.

The dependencies are deliberately minimal: `slf4j-api` + `phive-xml` (which transitively brings in ph-commons, ph-diver and ph-schematron).
This library has **no** dependency on any document-binding library.

This project is part of my Peppol solution stack. See https://github.com/phax/peppol for other components and libraries in that area.

The Java code in this project is licensed under the Apache 2 license.

# Maven usage

Add the following to your `pom.xml` to use this artifact, replacing `x.y.z` with the latest version:

```xml
<dependency>
  <groupId>com.helger.phive.rules</groupId>
  <artifactId>phive-rules-shared</artifactId>
  <version>x.y.z</version>
</dependency>
```

# News and noteworthy

v2.0.1 - work in progress
* Requires at least ph-commons 12.9.2
* Added the new class `CPhiveRulesSharedVersion` with the constants `BUILD_VERSION` and `BUILD_TIMESTAMP`, read from the build-time generated `phive-rules-shared-version.properties`

v2.0.0 - 2026-12-05
* Java 21 is now the minimum requirement
* Updated to phive 13.0.1 and ph-schematron 11.2.0
* `PhiveRulesTestHelper.isContentCorrect` supports all Schematron validation types of phive 13, checks the declared XSLT version, and uses the phase, parameters and XSLT processor of the executor (Saxon by default)
* Added `PhiveRulesHelper.createXslt1/2/3`, `PhiveRulesUBLHelper.createXslt2Ubl20` to `createXslt2Ubl25` and `PhiveRulesCIIHelper.createXslt2CiiD16B/D22B`, which take an XSLT processor and a time zone (both nullable: `null` means the phive default, Saxon, and the system time zone)
* Added `PhiveRulesXsltProcessor` with the shared, immutable XSLT processor instances `SAXON` and `PHOXTROT`, to be passed to the `createXslt…` methods
* Added the registry based test helpers `PhiveRulesTestHelper.getAllMissingRuleResources`, `getAllIncorrectRuleResources` and `getAllTestFileFailures` - they return lists of failure messages, so that no test framework dependency is needed
* Deprecated `PhiveRulesHelper.createXSLT`, `PhiveRulesUBLHelper.createXSLT_UBL20` to `createXSLT_UBL25` and `PhiveRulesCIIHelper.createXSLT_CII_D16B/D22B` for removal - they use the phive default XSLT processor and the system time zone implicitly

v1.0.0 - 2026-03-08
* Initial release
* Holds the shared registration SPI (`IValidationRulesRegistrarSPI`), the `ValidationRulesRegistrar` and the core helper classes (`DVRHelper`, `PhiveRulesInitializationException`, `PhiveRulesTestHelper`) in package `com.helger.phive.rules.shared`

---

My personal [Coding Styleguide](https://github.com/phax/meta/blob/master/CodingStyleguide.md) |
It is appreciated if you star the GitHub project if you like it.
