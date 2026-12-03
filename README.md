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

---

## Хэсэг B: Шилжилтийн 100% хамралттай тестүүд

Шилжилт бүрд нэг тест — `src/test/java/mn/edu/must/sqat/GumballMachineTest.java`. Тест бүр тухайн төлөвт хүргэх богино бэлтгэл (`idle()`, `ready()`, `soldOut()` туслах метод) хийгээд event-ээ дуудаж очих төлөв, буцаах утга, үлдэгдэл/dispensed-ийг шалгана.

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| S1 | [*] | new GumballMachine(n) | n > 0 | IDLE | `start_positiveGumballs_toIdle` |
| S2 | [*] | new GumballMachine(n) | n == 0 | SOLD_OUT | `start_zeroGumballs_toSoldOut` |
| 1 | IDLE | insertCoin | — | READY | `idle_insertCoin_toReady` |
| 2 | IDLE | ejectCoin | — | IDLE (false) | `idle_ejectCoin_ignored` |
| 3 | IDLE | turnCrank | — | IDLE (false) | `idle_turnCrank_ignored` |
| 4 | IDLE | refill(n) | n > 0 | IDLE | `idle_refill_staysIdle` |
| 5 | READY | insertCoin | — | READY (false) | `ready_insertCoin_extraCoinReturned` |
| 6 | READY | ejectCoin | — | IDLE | `ready_ejectCoin_toIdle` |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | `ready_turnCrank_manyGumballs_toIdle` |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `ready_turnCrank_lastGumball_toSoldOut` |
| 9 | READY | refill(n) | n > 0 | READY | `ready_refill_staysReady` |
| 10 | SOLD_OUT | insertCoin | — | SOLD_OUT (false) | `soldOut_insertCoin_returned` |
| 11 | SOLD_OUT | ejectCoin | — | SOLD_OUT (false) | `soldOut_ejectCoin_ignored` |
| 12 | SOLD_OUT | turnCrank | — | SOLD_OUT (false) | `soldOut_turnCrank_ignored` |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE | `soldOut_refill_toIdle` |
| — | дурын | refill(n) | n <= 0 | өөрчлөлтгүй (false) | `any_refillNonPositive_ignored` |

```
$ mvn clean test 2>&1 | tee results/mvn-test-B.txt
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

`results/mvn-test-B.txt`: **Tests run: 16, Failures: 0** (2 эхлэл + 13 шилжилт + 1 `refill(n<=0)`), бүгд ногоон.

**Юу баталсан, юу баталж чадахгүй вэ?** Эдгээр тест нь загварын 13 шилжилт бүрийг дор хаяж нэг удаа гүйцэтгэж, тухайн нэг алхамын дараах төлөв, буцаах утга, бохины тоо спецификацитай таарч байгааг баталж байна. Гэхдээ тест бүр зөвхөн нэг шилжилтийг, нэг бэлтгэлийн нөхцөлөөс, зөвхөн бидний сонгосон assert-ээр шалгадаг — шилжилтийн дараа I1–I3 инвариант бүхэлдээ хадгалагдаж байгааг (жишээ нь `turnCrank`-ын дараа `hasCoin` зөв болсон эсэхийг) шалгаагүй. Мөн шилжилтүүдийг дараалуулан хийхэд (жишээ нь машин дуусаад дахин дүүргэгдсэний дараа) гарах төлөвийн хослолуудыг огт хамраагүй тул "шилжилтийн 100% хамралт" нь "алдаагүй" гэсэн үг биш.
