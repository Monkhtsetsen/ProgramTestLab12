# Лаборатори 12 — Загварт суурилсан тест ба мини model checker

**Нэр:** Түмэннасан Мөнхцэцэн  
**Оюутны код:** B232270025

## Орчин

Төслийг **WSL2 (Ubuntu)** дээр ажиллуулсан (`/mnt/d/projects/ProgramTestLab12`). WSL-д JDK 17 ба 25 хоёулаа суусан тул `JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64` болгож JDK 17-оор ажиллуулсан. `pom.xml`-д `maven.compiler.release=17`, JUnit 5.10.2.

```
$ java -version
openjdk version "17.0.21.1" 2026-11-17
OpenJDK Runtime Environment (build 17.0.21.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.21.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)

$ mvn -version
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Maven home: /mnt/c/Program Files/apache-maven-3.9.9-bin/apache-maven-3.9.9
Java version: 17.0.21.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.6.114.1-microsoft-standard-wsl2", arch: "amd64", family: "unix"
```

---

## Хэсэг A: FSM (Mermaid)

`GumballMachine.java`-ийн толгойн спецификациас зурсан. 3 төлөв × 4 event = 12, үүн дээр `READY + turnCrank` нь guard-аараа хоёр өөр шилжилт болох тул нийт **13 шилжилт** (IDLE 4, READY 5, SOLD_OUT 4) + эхлэлийн 2. Өөр рүүгээ буцах (үл тоомсорлогдох) шилжилтүүдийг ч оруулсан, хаалтанд буцаах утгыг бичсэн.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs += n (true)

    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана, hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана, hasCoin=false (true)
    READY --> READY : refill(n) [n > 0] / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs += n (true)
```

`refill(n)` [n <= 0] нь аль ч төлөвт `false` буцааж юу ч өөрчлөхгүй — диаграмыг бөөгнүүлэхгүйн тулд шилжилтийн хүснэгтэд нэг мөрөөр тэмдэглэнэ.
