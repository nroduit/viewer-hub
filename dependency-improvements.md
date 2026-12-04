# Dependency improvements

This page proposes changes to the Maven dependencies of ViewerHub and to the images of its Docker development stack.
Each change was checked against the code on the `weasis5_package` branch (December 2026, Spring Boot 4.2.0, Hibernate 7.4.15, Vaadin 25.3.7).
Changing a dependency needs the maintainer's approval (see [AGENTS.md](AGENTS.md)), so nothing below is applied yet.

## Summary

| Change | Kind | Effort | Risk |
|---|---|---|---|
| Remove `aws-crt` | Unused dependency | Low | Low |
| Remove `grid-pagination` | Unused dependency | Low | Low |
| Remove the `liquibase.version` and `postgresql.version` properties | Properties that have no effect | Low | None |
| Remove declarations that starters already bring | Redundant dependencies | Low | Low |
| Import `resilience4j-bom` instead of 14 managed entries | Simplification | Low | Low |
| Update the H2 pin comment and the Dependabot `ignore` entry | Out-of-date configuration | Low | None |
| Replace `org.glassfish:jakarta.json` with Jackson | Old library | Medium | Low |
| Replace `org.vaadin.artur:spring-data-provider` with Vaadin's built-in lazy loading | Old add-on | Medium | Medium |
| Check whether `vaadin.node.version` is used | Possibly unused property | Low | None |

## Safe removals

### `software.amazon.awssdk.crt:aws-crt`

The only reference is a commented-out `crtBuilder()` TODO in `S3ClientConfiguration`.
The S3 client is built with `S3AsyncClient.builder()` on the Netty client, and `S3TransferManager` in `UploadResource` works on that client.
Removing it takes a large native library (about 20 MB) out of the application jar.
If the CRT client is wanted later for multipart transfers, it can be added back together with the code that uses it.

### `org.vaadin.klaudeta:grid-pagination`

No class of the add-on is referenced in `src/main/java` or `src/test/java`.

### `liquibase.version` and `postgresql.version`

The pom has no Spring Boot parent: it imports `spring-boot-dependencies` as a BOM.
Version properties of a BOM only take effect when the BOM is the parent, so these two properties are ignored and suggest a pin that does not exist.
Liquibase and the PostgreSQL driver come from the Spring Boot BOM.
To actually pin one of them, declare its version in `dependencyManagement` before the BOM import.

### Dependencies that starters already bring

| Declared dependency | Already brought by |
|---|---|
| `spring-cloud-context` | `spring-cloud-starter-config` |
| `spring-cloud-commons` | `spring-cloud-starter-config` |
| `spring-cloud-aws-starter` | `spring-cloud-aws-starter-s3` |
| `mockito-core` | `spring-boot-starter-test` |

Removing them changes nothing on the classpath; `mvn dependency:tree` confirms it before and after.

## Simplifications

### Resilience4j BOM

The `dependencyManagement` section lists 14 Resilience4j modules, each with `${resilience4j.version}`.
Resilience4j publishes a BOM (`io.github.resilience4j:resilience4j-bom:2.4.0` is on Maven Central) that replaces them:

```xml
<dependency>
    <groupId>io.github.resilience4j</groupId>
    <artifactId>resilience4j-bom</artifactId>
    <version>${resilience4j.version}</version>
    <type>pom</type>
    <scope>import</scope>
</dependency>
```

The `resilience4j-spring-boot4` dependency then needs no `<version>`, and Dependabot updates a single property.

### H2 pin

The comment above `<h2.version>` says H2 is pinned because 2.4.240 breaks CHECK constraints on enum columns ([h2database#4320](https://github.com/h2database/h2database/issues/4320)).
Dependabot has since moved the version to 2.5.252 and all tests pass, so the problem is fixed.

- Update the comment to explain why the version is declared, or drop the explicit version if the Spring Boot BOM manages 2.5.252 or later.
- Remove the `com.h2database:h2` `ignore` entry from `.github/dependabot.yml`, which only excludes 2.4.240.

## Replacements that need code changes

These are separate pull requests, each with its own tests.

### `org.glassfish:jakarta.json` 2.0.1

It is a 2021 implementation of Jakarta JSON Processing, used only in `JsonUtil`.
Jackson is already on the classpath, so `JsonUtil` can use it instead and the dependency and the `jakarta-json.version` property go away.
If Jakarta JSON Processing is kept, its maintained implementation is `org.eclipse.parsson:parsson`.

### `org.vaadin.artur:spring-data-provider` 2.1.0

The add-on is used in 4 views and is no longer maintained.
Vaadin provides lazy loading from Spring Data directly, through `grid.setItems(query -> …)` and `VaadinSpringDataHelpers.toSpringPageRequest(query)`.
The migration touches the admin UI, so each view needs a manual check of paging and sorting.

### `vaadin.node.version`

No part of the pom reads this property.
Check the Vaadin Maven plugin configuration; if the plugin does not use it, remove it so that it does not suggest a Node version that is not applied.

## Dependencies to keep

- `ojdbc11`: the Oracle driver of the DB connectors, loaded by name from the configuration, so no class refers to it.
- `spring-boot-starter-aspectj`: needed for the `@CircuitBreaker` annotation on `PackageVersionRefresher`.
- All the other declared dependencies are used in the code.

## Docker development stack

The images of `docker/` were updated to their latest releases, and MinIO was replaced with RustFS.
Two points remain:

- `taskbeez/eureka-server:master` dates from 2016.
  The alternatives found do not fit: `springcloud/eureka` dates from 2015, and `steeltoeoss/eureka-server` (2024) has no `curl`, so the healthcheck that the config server waits on cannot pass.
  A small Eureka server image built from Spring Cloud Netflix in this repository would remove the dependency on an unmaintained image.
- The root `Dockerfile` builds with `maven:3-eclipse-temurin-26-noble` and runs on `eclipse-temurin:25-jdk-noble`.
  Building with the JDK of `java-version` (25) keeps build and runtime aligned, and a JRE runtime image would make the published image smaller.

## How to verify

```bash
mvn -Punit-test dependency:tree > before.txt   # before the change
mvn -Punit-test dependency:tree > after.txt    # after the change
diff before.txt after.txt                      # only the intended artifacts disappear
mvn -Punit-test,coverage -B verify             # what CI runs
```

For the removal of `aws-crt`, also upload and download a Weasis package against the local RustFS of the Docker stack.
