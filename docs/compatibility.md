# Compatibility

Every Atlas artifact is built and tested against this matrix.

| Platform | Targets | Minimum |
| --- | --- | --- |
| JVM | `jvm` | Java 21 |
| Android | `android` | API 23, compiled against API 37 |
| iOS | `iosArm64`, `iosSimulatorArm64` | |
| JavaScript | `js` (browser and Node.js) | |
| WebAssembly | `wasmJs` (browser and Node.js) | |

| Toolchain | Version |
| --- | --- |
| Kotlin | 2.4.21 |
| Android Gradle Plugin | 9.3.0 |
| Gradle | 9.5.0 |

`atlas-spring-boot-starter` is JVM only. It is built and tested against Spring Boot 4.2.0 and
requires Spring Boot 4.2 or later on Java 21 or later.

Before a change merges, `samples/consumer` builds against the staged publications as an
application would: JVM and Spring Boot applications run their tests, and a multiplatform module
compiles for Android, JVM, iOS, JS and Wasm and links an iOS simulator framework.
