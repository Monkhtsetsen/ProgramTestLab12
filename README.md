# Лаборатори 12 — Загварт суурилсан тест ба мини model checker

**Нэр:** Түмэннасан Мөнхцэцэн  
**Оюутны код:** _B232270025_

## Орчин

Төслийг **WSL2 (Ubuntu)** дээр ажиллуулсан (`/mnt/d/projects/ProgramTestLab11`). `pom.xml`-д `maven.compiler.release=17`, JUnit 5.10.2, JaCoCo 0.8.12, PIT (`pitest-maven` 1.16.1, `pitest-junit5-plugin` 1.2.1), мутаторын багц `STRONGER`.

```
$ java --version
openjdk 17.0.21.1 2026-11-17
OpenJDK Runtime Environment (build 17.0.21.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.21.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)

$ mvn --version
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Maven home: /mnt/c/Program Files/apache-maven-3.9.9-bin/apache-maven-3.9.9
Java version: 17.0.21.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.6.114.1-microsoft-standard-wsl2", arch: "amd64", family: "unix"
```

---
