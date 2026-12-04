# Hibernate Processor for KSP

Runs the **unmodified** [Hibernate Processor](https://docs.hibernate.org/orm/current/introduction/html_single/#generator)
(`org.hibernate.orm:hibernate-processor`, formerly `hibernate-jpamodelgen`) under
[KSP](https://kotlinlang.org/docs/ksp-overview.html) instead of kapt, so Kotlin projects get the
JPA static metamodel, Jakarta Data repositories, `@HQL`/`@Find` query methods and compile-time
HQL validation without kapt.

> Prototype, not an official Hibernate project. The goal is to contribute it to
> [hibernate-orm](https://github.com/hibernate/hibernate-orm) as `tooling/metamodel-generator-ksp`.

## Why

kapt is in maintenance mode and slow: it generates Java stubs for all Kotlin sources and runs javac
on them before the actual compilation. KSP2 is the supported way to run
code generators for Kotlin. Hibernate Processor is a JSR 269 annotation processor, so until now it
could only run under kapt.

## How it works

Hibernate Processor only talks to `javax.lang.model` (`Element`, `TypeMirror`, `Elements`, `Types`,
`Filer`, `Messager`, ...). This project implements those interfaces on top of the KSP API and drives
`HibernateProcessor` from a `SymbolProcessor`, so no line of the processor itself had to change.

The adapter presents Kotlin declarations exactly the way javac sees the class files the Kotlin
compiler produces, because that is what kapt hands to the processor, too:

* properties become a private backing field plus getter/setter (`@JvmField`, `lateinit` and `const`
  expose the field instead; `isX` and `@JvmName` naming rules apply),
* Kotlin types map to Java types (`Int` → `int` or `java.lang.Integer` depending on nullability and
  position, `List<T>` → `java.util.List<T>`, `IntArray` → `int[]`, `vararg`, type aliases, ...),
* declaration-site variance becomes the wildcards Kotlin writes into class files
  (`fun add(books: List<Book>)` → `add(List<? extends Book>)` unless `Book` is final),
* annotations land where Kotlin puts them (field, getter, setter parameter, ...), and kapt's
  `@NotNull`/`@Nullable` annotations are reproduced,
* diagnostics are reported through `KSPLogger` at the corresponding Kotlin declaration.

| Class | Role |
|---|---|
| `HibernateSymbolProcessor(Provider)` | KSP entry point, runs `HibernateProcessor` round by round |
| `KspProcessingEnvironment`, `KspRoundEnvironment` | JSR 269 environment |
| `KspElements`, `KspTypes` | `javax.lang.model.util` on top of KSP |
| `KspModel` | central mapping from KSP declarations/types to elements/type mirrors |
| `MemberCollector` | the class-file view of a Kotlin class's members |
| `KspFiler`, `KspMessager` | generated files and diagnostics through KSP |

## Usage

Not yet published to a public repository. Build it into your local Maven repository:

```shell
./gradlew :processor:publishToMavenLocal
```

and use it in a Kotlin project:

```kotlin
plugins {
    kotlin("jvm") version "2.4.21"
    kotlin("plugin.jpa") version "2.4.21"
    kotlin("plugin.allopen") version "2.4.21"
    id("com.google.devtools.ksp") version "2.3.15"
}

repositories {
    mavenLocal()
    mavenCentral()
}

allOpen {
    annotations("jakarta.persistence.Entity", "jakarta.persistence.MappedSuperclass", "jakarta.persistence.Embeddable")
}

ksp {
    // KSP does not see what compiler plugins do: repeat the allopen annotations here
    arg("allOpenAnnotations", "jakarta.persistence.Entity,jakarta.persistence.MappedSuperclass,jakarta.persistence.Embeddable")
}

dependencies {
    ksp("io.github.ppuetsch.hibernate-processor-ksp:hibernate-processor-ksp:0.1.0-SNAPSHOT")
    implementation("org.hibernate.orm:hibernate-core:8.0.0.CR2")
    implementation("jakarta.data:jakarta.data-api:1.1.0-M4") // only for Jakarta Data repositories
}
```

The generated Java sources end up in `build/generated/ksp/main/java` and are compiled together with
the Kotlin code, just like kapt's output.

### Options

All [Hibernate Processor options](https://docs.hibernate.org/orm/current/introduction/html_single/#generator)
(`debug`, `addGeneratedAnnotation`, `suppressJakartaDataMetamodel`, ...) can be passed with
`ksp { arg(...) }`. In addition:

| Option | Meaning |
|---|---|
| `allOpenAnnotations` | Comma-separated annotations the Kotlin allopen plugin is configured with (including those of presets such as `plugin.spring`). KSP sees classes as the Kotlin source declares them, but the plugin makes them `open` in the class file, which changes the Java signatures Kotlin generates (`List<? extends Book>` vs. `List<Book>`). Without this option, generated repository implementations may not compile. |

## Verification

* `integration-tests/with-ksp` and `integration-tests/with-kapt` compile the same Kotlin sources
  (`integration-tests/fixtures`) once with KSP and once with kapt, and run the same runtime tests
  against H2 (static metamodel, criteria queries, named queries, `@HQL` methods, Jakarta Data
  repositories with `@Insert`/`@Find`/`@Query`/paging/ordering, inheritance, embeddables, `@IdClass`,
  nested entities, ...).
* `compareWithKapt` (part of `check`) fails unless KSP produces **byte-identical** Java sources to
  kapt. It currently compares 30 generated files.
* `processor/src/test` runs KSP2 in-process: type mapping checked against `javap` output of the
  Kotlin compiler, wildcard rules, diagnostics (HQL errors and warnings at the right Kotlin
  declaration).

```shell
./gradlew check
```

Requires JDK 25 for the build (Gradle toolchain); the output targets Java 17.

## Limitations

* KSP cannot read resources through the `Filer`, so `persistence.xml`/`orm.xml` passed via the
  `persistenceXml`/`ormXml` options are not taken into account; mappings must be annotations.
* `suspend` functions and extension functions/properties are not visible to the processor (their
  JVM signatures are not meaningful for Hibernate's repository generation).
* Entities from other Gradle modules (precompiled Kotlin libraries) are untested.
* The allopen plugin's configuration has to be repeated as a processor option (see above).
* Generated files are declared as aggregating outputs, so any change re-runs the processor.

## License

Apache License 2.0, see [LICENSE.txt](LICENSE.txt), like Hibernate ORM.
