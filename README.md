# ![fs](docs/logo/fs.svg) fs: A Lightweight, High-Performance, Zero-Dependency Tool Library for Java

[![Build Status](https://img.shields.io/github/actions/workflow/status/fredsuvn/fs/test.yml)](https://github.com/fredsuvn/fs/actions)
[![Coverage](https://img.shields.io/badge/coverage-100%25-orange)](https://fredsuvn.github.io/fj-docs/docs/fs/reports/jacoco/test/html/index.html)
[![License](https://img.shields.io/github/license/fredsuvn/fs)](LICENSE)
[![Maven Central](https://img.shields.io/maven-central/v/space.sunqian.fj/fj-all)](https://search.maven.org/artifact/space.sunqian.fj/fj-all)
[![Javadoc](https://img.shields.io/badge/javadoc-blue)](https://fredsuvn.github.io/fj-docs/docs/fs/docs/javadoc/index.html)
[![JMH Benchmarks](https://img.shields.io/badge/JMH%20Benchmarks-8A2BE2)](https://fredsuvn.github.io/fj-docs/tools/jmh-visualizer/jmh-visualizer.html?resultsPath=../../docs/fs/jmh/results.json)


---

## Overview

**fs** is a lightweight, multi-version JDK support, high-performance, zero-dependency tool library for Java. It provides comprehensive utilities for common development tasks with a focus on simplicity and performance.

✨ **Core Features:**
- **Zero Dependency**: No external dependencies, pure JDK implementation
- **Multi-Version JDK Support**: Automatic adaptation from JDK 8 to JDK 17+
- **High Performance**: Optimized implementations for critical operations
- **Comprehensive Utilities**: Covers I/O, networking, reflection, object manipulation, and more
- **Modern API**: Clean, fluent interfaces with null-safety annotations

---

## Why Choose fs?

- **No Bloat**: Minimal footprint, focused on essential utilities
- **Smart Adaptation**: Automatically selects optimal implementations based on runtime JDK version
- **Battle-Tested**: 100% test coverage across all modules
- **Production Ready**: Used in enterprise applications with strict quality requirements

---

## Quick Start

### Installation

#### Gradle
```kotlin
dependencies {
    implementation("space.sunqian.fj:fj-all:0.0.3-SNAPSHOT")
}
```

#### Maven
```xml
<dependency>
  <groupId>space.sunqian.fj</groupId>
  <artifactId>fj-all</artifactId>
  <version>0.0.3-SNAPSHOT</version>
</dependency>
```

### Basic Usage

```java
import space.sunqian.fj.Fj;
import space.sunqian.fj.collect.MapKit;
import space.sunqian.fj.object.convert.ObjectConverter;
import space.sunqian.fj.object.convert.ObjectCopier;
import space.sunqian.fj.object.bean.BeanType;

public class App {
    public static void main(String[] args) {
        // Null safety
        String value = Fj.nonnull(input, "default");

        // Create collections
        var list = Fj.list("a", "b", "c");
        var map = MapKit.toMap("key1", 1, "key2", 2);

        // Object conversion
        TargetType target = Fj.convert(source, TargetType.class);

        // Property copying
        Fj.copyProperties(source, target);

        // Object bean introspection
        BeanType beanType = BeanType.of(Person.class);
        System.out.println("Properties: " + beanType.properties().keySet());
    }
}
```

---

## Module Overview

| Module | Description |
|--------|-------------|
| `fj-core` | Core utilities including I/O, networking, reflection, object manipulation, DI |
| `fj-annotation` | Custom annotations for code analysis and null safety |
| `fj-jsr305` | JSR-305 annotations implementation (`@Nonnull`, `@Nullable`) |
| `fj-asm` | Embedded ASM framework for bytecode manipulation |
| `fj-all` | Aggregated JAR containing all modules |

---

## Core Functionality

### Base Utilities
```java
// String operations
StringKit.isEmpty(str);
StringView view = StringView.of("Hello");

// Date/time operations
DateKit.format(LocalDateTime.now());
DateKit.parse("2024-01-01", "yyyy-MM-dd");

// System utilities
SystemKit.getJavaVersion();
OSKit.isWindows();
```

### Object Manipulation
```java
// Object conversion
DataTo dataTo = ObjectConverter.defaultConverter()
    .convert(dataFrom, DataTo.class);

// Property copying
ObjectCopier.defaultCopier().copyProperties(source, target);

// Object bean introspection
BeanType beanType = BeanType.of(Person.class);
beanType.properties().forEach((name, prop) -> {
    System.out.println(name + ": " + prop.genericType());
});
```

### Dynamic Programming
```java
// Dynamic proxy using ASM
Hello proxy = ProxyMaker.byAsm()
    .make(Hello.class, Collections.emptyList(), proxyHandler)
    .newInstance(new Hello());

// Aspect-oriented programming through DI
DIContainer aspectContainer = DIContainer.newBuilder()
    .componentTypes(Hello.class, HelloAspectHandler.class)
    .build()
    .initialize();
Hello aspect = aspectContainer.getObject(Hello.class);
```

### Networking
```java
// TCP client
TcpClient tcpClient = TcpClient.newBuilder()
    .connect(new InetSocketAddress("127.0.0.1", 8080));
tcpClient.writeString("Hello");
tcpClient.close();

// HTTP client
HttpReq req = HttpReq.newBuilder()
    .url("https://api.example.com/endpoint")
    .method("GET")
    .build();
HttpResp resp = HttpCaller.newBuilder().build().request(req);
String response = resp.bodyString();
```

### I/O Operations
```java
// Byte/Char processing
ByteReader byteReader = ByteReader.from(inputStream);
CharReader charReader = CharReader.from(reader);

// Building data
BytesBuilder bytesBuilder = new BytesBuilder();
bytesBuilder.append("Hello".getBytes(StandardCharsets.UTF_8));
CharsBuilder charsBuilder = new CharsBuilder();
charsBuilder.append("Hello");
```

### Dependency Injection
```java
import space.sunqian.fj.di.DIContainer;
import space.sunqian.fj.di.DIAspectHandler;

// Create and configure DI container
DIContainer container = DIContainer.newBuilder()
    .componentTypes(MyController.class, MyServiceImpl.class, MyAspect.class)
    .componentAnnotation(MyResource.class)
    .postConstructAnnotation(MyPostConstruct.class)
    .preDestroyAnnotation(MyPreDestroy.class)
    .build()
    .initialize();

// Get component from container
MyService service = container.getObject(MyService.class);
String result = service.doService();

// Parent-child container relationship
DIContainer childContainer = DIContainer.newBuilder()
    .parentContainers(container)
    .componentTypes(AdditionalService.class)
    .build()
    .initialize();

// Shutdown containers
childContainer.shutdown();
container.shutdown();
```

---

## Breaking Changes

The refactor updates the following public contracts (`old` to `new`):

| Area | Old | New |
|------|-----|-----|
| Package and root class | `space.sunqian.fs.*`, `Fs` | `space.sunqian.fj.*`, `Fj` |
| Versioned loading | `FjLoader.loadImplByJvm(Class, int)` | `FjLoader.loadImplByJvm(Class, int...)` (binary incompatible) |
| Object metadata | `object.meta`; `ObjectMeta`, `DataMeta`, `PropertyMeta`, `PropertyMetaBase`, `MapMeta`, `MapMetaIntrospector`, `ObjectMetaBack`, `MetaKit`, `DataMetaException`, `type()` | `object.bean`; `BeanType`, `PropertyType`, `PropertyTypeBase`, `MapType`, `BeanIntrospector`, `BeanTypeBack`, `BeanKit`, `BeanException`, `genericType()`; `DataMeta` and `MapMetaIntrospector` removed |
| Conversion and pooling | `ConvertOption.mapMetaIntrospector`; `SimplePool.closeAll()`/`unreleasedObjects()`/`void close()` | bean introspector option; `Map<T, ? extends Throwable> close()` |
| Codec | `Base64Exception`/`HexException`; nested `Base64Kit.Encoder`/`Decoder` | `CodecException`; top-level `utils.codec.Encoder`/`Decoder` |
| Data and utils | mutable `JsonData.asMap()`/`asList()`; subscriber exceptions propagated; `SemVer.hashCode` with build metadata | unmodifiable views; subscriber exceptions swallowed; hash excludes build metadata |
| Proxy | `ProxySpec.newInstance()`; handler first parameter was the proxy; non-public methods proxiable | `newInstance(Object target)`; first parameter is `target`; only public methods proxiable |
| Aspects | `dynamic.aspect` (`AspectMaker`, `AspectHandler`, `AspectSpec`, `AspectException`, `AsmAspectMaker`) | DI `DIAspectHandler` through `ProxyMaker`; old types removed |
| I/O | `ready()`, `available([int])`, `availableTo*`; terminal `ByteProcessor.toString`; chunks `Cloneable`; `IOKit.close`/`flush` throws `IOException` | `available()`, `readAvailable*`, `drainTo*`, `asString*`; chunks no longer `Cloneable`; `IORuntimeException`; `ByteReader`/`CharReader.limit` abstract and `ChannelContext` is `RuntimeCloseable` |
| Array and Ret | `ArrayOperator`/`ByteArrayOperator`/`CharArrayOperator`; `Ret.of(Throwable)` | `ArrayOps`/`ByteArrayOps`/`CharArrayOps`; `Ret.ofThrowable(Throwable)` |

---

## Documentation

- [JavaDoc](https://fredsuvn.github.io/fj-docs/docs/fs/docs/javadoc/index.html)
- [Developer Guide](docs/dev/DEVELOPMENT.adoc)
- [JMH Benchmarks](https://fredsuvn.github.io/fj-docs/tools/jmh-visualizer/jmh-visualizer.html?resultsPath=../../docs/fs/jmh/results.json)
- [Test Coverage](https://fredsuvn.github.io/fj-docs/docs/fs/reports/jacoco/test/html/index.html)
<!-- [![Coverage](https://img.shields.io/codecov/c/github/fredsuvn/fs)](https://codecov.io/gh/fredsuvn/fs) -->

---

## Samples

Explore the [samples directory](fj-tests/src/samples) for detailed usage examples:

| Sample | Description |
|--------|-------------|
| `BaseSample` | Base utilities (string, date, system, thread) |
| `IOSample` | I/O operations (ByteReader, CharReader, builders) |
| `ObjectSamples` | Object conversion and property copying |
| `MetaSample` | Object bean introspection |
| `ProxySample` | Dynamic proxy creation |
| `AspectSample` | Aspect-oriented programming through DI |
| `DISample` | Dependency injection container |
| `TcpSample` / `UdpSample` | Network communication |
| `JsonSample` | JSON parsing and formatting |
| `CacheSample` | Lightweight caching utilities |
| `EventBusSample` | Event-driven communication |
| `SqlSample` | SQL and JDBC utilities |
| `CodecSample` | Base64, Hex encoding utilities |

---

## Build & Contribute & Contact

**Requirements:**
- JDK 8+ for compilation
- Gradle 9+

**Build Command:**
```bash
./gradlew clean build
```

**Run Tests:**
```bash
./gradlew test
```

**Run Benchmarks:**
```bash
./gradlew jmh
```

**Contributing:**
1. Fork the repository
2. Create a feature branch
3. Submit a pull request

**Contact**
* [https://github.com/fredsuvn/fs](https://github.com/fredsuvn/fs/)
* [QQ group: 566185308](https://qm.qq.com/q/wlkc2tmOaG)

---

## License

This project is licensed under the Apache 2.0 License - see the [LICENSE](LICENSE) file for details.

---

![fs](docs/logo/fs.svg)
