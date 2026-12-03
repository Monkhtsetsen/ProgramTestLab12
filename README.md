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

---

## Хэсэг C: Мини bounded model checker

`src/test/java/mn/edu/must/sqat/ExplorerTest.java` — JUnit тест. 4 event (`insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)`), эхний бохь {0, 1, 3}, гүнийг 0, 1, …, 5 гэж өсгөж (iterative deepening) БҮХ дарааллыг гүйцэтгээд I1–I3-ийг шалгана. Зөрчил олдсон ч хайлтыг зогсоохгүй, харин эхний олдсон (= хамгийн богино) зөрчлийг хадгална. Зөрчил > 0 бол `assertEquals(0, violations)` унана.

```
$ mvn test -Dtest=ExplorerTest 2>&1 | tee results/checker-bug.txt
Шалгасан дараалал (гүн 0..5, эхлэл 3): 4095
Зөрчилтэй дараалал: 196
Хамгийн богино сөрөг жишээ: gumballs=1 [insertCoin, turnCrank] -> I3: hasCoin <=> READY (state=SOLD_OUT, hasCoin=true, gumballs=0)
[ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

Нийт шалгасан: (4⁰ + 4¹ + … + 4⁵) × 3 = 1365 × 3 = **4095** (хоосон дарааллыг оруулсан тоо), үүнээс **196** нь инвариант зөрчсөн.

**Хамгийн богино сөрөг жишээ (2 алхам):** `new GumballMachine(1)` → `insertCoin()` → `turnCrank()`. Үр дүн: `state = SOLD_OUT`, `gumballs = 0`, гэхдээ `hasCoin = true` → **I3 (hasCoin ⇔ READY) зөрчигдсөн**. Сүүлчийн бохийг гаргахад машин SOLD_OUT болсон ч зоосыг "идээгүй" — зоос машин дотор үлдсэн мэт харагдана.

**Яагаад Хэсэг B-гийн тестүүд алдсан бэ?** Яг энэ шилжилтийг (№8 `READY --turnCrank [gumballs == 1]--> SOLD_OUT`) `ready_turnCrank_lastGumball_toSoldOut` тест гүйцэтгэсэн ч зөвхөн очих төлөв, буцаах утга, `gumballs`, `dispensed`-ийг шалгасан, `hasCoin`-ийг шалгаагүй. Өөрөөр хэлбэл шилжилтийн хамралт 100% байсан ч assert нь хангалтгүй байсан тул алдаа "харагдаагүй". Checker харин дараалал бүрийн дараа инвариантыг БҮХЭЛД нь шалгадаг тул ямар assert бичихээ "мартах" боломжгүй — тиймээс 2 алхамд л барьсан.

---

## Хэсэг D: Алдааг засах ба дахин баталгаажуулах

### D1 — Регресс тест (засварын өмнө УЛААН)

Сөрөг жишээг засахаасаа өмнө `GumballMachineTest`-д энгийн JUnit тест болгон нэмсэн:

```java
@Test
void regression_lastGumball_coinConsumed() {
    GumballMachine m = new GumballMachine(1);
    m.insertCoin();
    m.turnCrank();
    assertEquals(State.SOLD_OUT, m.getState());
    assertEquals(0, m.getGumballs());
    assertFalse(m.hasCoin(), "SOLD_OUT болсон ч зоос машинд үлдсэн (I3: hasCoin <=> READY)");
}
```

```
$ mvn test -Dtest=GumballMachineTest 2>&1 | tee results/mvn-test-regression-red.txt
[ERROR]   GumballMachineTest.regression_lastGumball_coinConsumed:191 SOLD_OUT болсон ч зоос машинд үлдсэн (I3: hasCoin <=> READY) ==> expected: <false> but was: <true>
[ERROR] Tests run: 17, Failures: 1, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

Регресс тест УЛААН — алдаа бодитоор байгааг баталлаа (17 тестээс 1 унасан).

### D2 — Засвар (src/main зөвхөн энэ commit-д өөрчлөгдсөн)

Сөрөг жишээнээс харахад `turnCrank()`-ийн `else` (SOLD_OUT) салбарт `hasCoin = false` "мартагдсан" байсан — зоос зөвхөн IDLE салбарт идэгдэж байсан. Засвар нь `hasCoin = false`-г хоёр салбарт хоёуланд нь хамаатай болгож `if`-ээс дээш гаргасан:

```diff
@@ -60,8 +60,8 @@ public class GumballMachine {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;   // зоос аль ч салбарт "идэгдэнэ" (өмнө нь SOLD_OUT салбарт мартагдсан)
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

Регресс тест УЛААН → НОГООН, checker дахин:

```
$ mvn test -Dtest=ExplorerTest 2>&1 | tee results/checker-clean.txt
Шалгасан дараалал (гүн 0..5, эхлэл 3): 4095
Зөрчилтэй дараалал: 0
Гүн 5 хүртэл зөрчилгүй.
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS

$ mvn clean test 2>&1 | tee results/mvn-test-final.txt
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.102 s -- in mn.edu.must.sqat.ExplorerTest
[INFO] Tests run: 17, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.036 s -- in mn.edu.must.sqat.GumballMachineTest
[INFO] Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Нийт 4095 дарааллаас зөрчил **0**; бүх 18 тест (16 шилжилтийн + 1 регресс + 1 checker) ногоон.

**"Гүн 5-д зөрчилгүй" нь "алдаагүй" гэсэн баталгаа мөн үү?** Үгүй. Энэ нь зөвхөн бидний сонгосон хязгаар дотор — 5 хүртэлх урттай дараалал, эхний бохь {0, 1, 3}, `refill`-ийн ганц утга (2) — I1–I3 зөрчигдөхгүйг бүрэн шалгасан гэсэн үг. 6 ба түүнээс урт дараалал, өөр эхлэл, `refill(n)`-ийн өөр n, мөн бидний бичээгүй шинж чанарыг (жишээ нь `dispensed`-ийн зөв байдал) огт шалгаагүй. Гэхдээ энэ машин цөөн төлөвтэй, алдаанууд ихэвчлэн богино дараалалд гардаг ("small scope hypothesis") тул итгэл маш их нэмэгддэг — баталгаа биш, хүчтэй нотолгоо.

---

## Дүгнэлт

Загвараас тест гаргах (Хэсэг B) нь FSM-ийн 13 шилжилт бүрийг ядаж нэг удаа гүйцэтгэх системтэй, хэмжигдэхүйц (шилжилтийн 100% хамралт) тестийн багцыг өгсөн бөгөөд тест бүр нэг шилжилтэд харгалзах тул унавал аль шилжилт эвдэрснийг шууд хэлдэг. Гэхдээ тест бүр бидний бичсэн assert-ийн хэмжээнд л үнэн — `READY → SOLD_OUT` шилжилтийг гүйцэтгэсэн ч `hasCoin`-ийг шалгаагүй тул алдаа ногоон тестийн дор нуугдсан. Инвариант шалгах (Хэсэг C) нь эсрэгээрээ "юуг шалгах вэ"-г нэг удаа, бүх төлөвт хамаатай шинж чанараар (I1–I3) тодорхойлж, түүнийг 4095 дараалал бүрийн дараа автоматаар шалгадаг тул тестийн зохиогчийн мартсан assert-аас хамааралгүйгээр алдааг 2 алхамтай хамгийн богино сөрөг жишээгээр олсон. Иймээс хоёулаа хоорондоо нөхдөг: загвараас гаргасан тест нь хүлээгдэж буй зан төлөвийг алхам алхмаар баримтжуулж, checker нь дарааллын хослол дахь нуугдмал алдааг олдог, олдсон сөрөг жишээ нь эцэст нь энгийн регресс тест болж B-гийн багцад нэмэгддэг. Манай checker бол 30 орчим мөр Java — гүн, эхлэл, event-ийн утгыг гараар хязгаарласан, төлөвийг дахин дахин тооцдог, зөвхөн safety инвариант шалгадаг жижиг хувилбар. TLA+ (TLC model checker) шиг багаж энэ лабын Хэсэг C-г "том" болгодог: системийг кодоос тусдаа математик спецификацаар бичиж, давхардсан төлөвийг хасах замаар хүрч болох БҮХ төлөвийн огторгуйг (гүнээр хязгаарлахгүйгээр) бүрэн хайдаг, `refill(n)` мэт параметрүүдийг олонлогоор нь шалгадаг, мөн "зоос хийсэн бол эцэст нь бохь эсвэл зоосоо авна" гэх мэт liveness/temporal шинж чанарыг шалгаж чаддаг. Бодит олон урсгалтай, тархсан системд (зэрэгцээ зоос хийх, сүлжээний мессеж) төлөвийн тоо асар ихэсдэг тул гараар бичсэн checker хангалтгүй болж TLA+ зэрэг хэрэгсэл зайлшгүй хэрэгтэй болно.

---

## Нэмэлт даалгавар: AI-ийн FSM ба инвариантуудыг харьцуулах

`GumballMachine.java`-ийн толгойн спецификацийг (кодыг биш) AI туслахад (Claude, шинэ контекст, файл уншуулаагүй) өгч хоёр асуулт тавьсан: "Mermaid stateDiagram гарга" ба "энэ машинд байж болох инвариантуудыг санал болго".

<details>
<summary>AI-ийн гаргасан диаграм (түүхий хариулт)</summary>

```text
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n), n > 0
    [*] --> SOLD_OUT : new GumballMachine(0)

    IDLE --> READY : insertCoin / hasCoin=true, return true
    IDLE --> IDLE : ejectCoin / ignored, return false
    IDLE --> IDLE : turnCrank / ignored, return false
    IDLE --> IDLE : refill(n>0) / gumballs+=n, return true

    READY --> READY : insertCoin / extra coin returned, return false
    READY --> IDLE : ejectCoin / coin returned, hasCoin=false, return true
    READY --> IDLE : turnCrank [gumballs-1 > 0] / gumballs--, dispensed++, hasCoin=false, return true
    READY --> SOLD_OUT : turnCrank [gumballs-1 == 0] / gumballs--, dispensed++, hasCoin=false, return true
    READY --> READY : refill(n>0) / gumballs+=n, return true

    SOLD_OUT --> SOLD_OUT : insertCoin / coin returned immediately, return false
    SOLD_OUT --> SOLD_OUT : ejectCoin / ignored, return false
    SOLD_OUT --> SOLD_OUT : turnCrank / ignored, return false
    SOLD_OUT --> IDLE : refill(n>0) / gumballs+=n, return true
```

AI-ийн санал болгосон инвариантууд (товчилсон): (1) `gumballs >= 0`; (2) `dispensed >= 0` ба хэзээ ч буурахгүй; (3) `hasCoin == (state == READY)`; (4) `SOLD_OUT ⇒ gumballs == 0`; (5) `READY ⇒ gumballs > 0`; (6) `IDLE ⇒ gumballs > 0`; (7) 4–6-аас `gumballs == 0 ⇔ SOLD_OUT`; (8) хадгалалт: `gumballs + dispensed == initialGumballs + амжилттай refill-ийн нийлбэр`; (9) `dispensed <= initialGumballs + refill-ийн нийлбэр`; (10) `state` нь null биш, 3 утгын нэг; (11) метод `true` буцаавал ямар нэг талбар өөрчлөгдсөн, `false` бол юу ч өөрчлөгдөөгүй. Мөн спецификацид `initialGumballs == 0` үед эхлэх төлөв, сөрөг `initialGumballs`, `refill(n<=0)` гурав тодорхойгүй гэж тэмдэглэсэн.
</details>

**Дүгнэлт.** (1) AI шилжилт алдаагүй, зохиогоогүй — эхлэлийн 2 + 13 шилжилт манай Хэсэг A-тай яг таарсан; `refill(n<=0)`-ийг манайх шиг диаграмд оруулаагүй ч спецификацид тодорхойгүй гэдгийг зөв анзаарсан. (2) Guard-ууд зөв боловч өөр хэлбэртэй: AI `turnCrank`-ийг `[gumballs-1 > 0]` / `[gumballs-1 == 0]` гэж бууруулсны дараах утгаар бичсэн нь манай `[gumballs > 1]` / `[gumballs == 1]`-тэй ижил утгатай, харин спецификацийн "үлдэгдэл >0 бол" гэсэн үгийг шууд дагасан. (3) Үл тоомсорлогдох 6 шилжилтийг бүгдийг нь өөр рүүгээ буцах сумаар санасан бөгөөд `READY → SOLD_OUT` дээр `hasCoin=false`-ийг тодорхой бичсэн — энэ нь яг Хэсэг C-ийн олсон алдаатай газар, өөрөөр хэлбэл AI спецификацийг зөв уншсан ч кодыг шалгаагүй тул алдааг өөрөө олоогүй. Инвариантуудаас I1 (= 1), I3 (= 3) шууд давхацсан, I2-ийг 4, 6, 7 гэж хэсэгчлэн задалсан бол 5 нь I2 ба I3-аас гардаг тул шинэ биш. ШИНЭ утгатай нь (8) хадгалалтын инвариант `gumballs + dispensed == эхний + refill`, (2) `dispensed`-ийн монотон байдал, (11) буцаах утга ба төлөвийн өөрчлөлтийн уялдаа — эдгээр нь `turnCrank` `dispensed++`-ийг мартах, эсвэл `false` буцаагаад төлөв өөрчлөх зэрэг манай I1–I3-ийн барихгүй өөр төрлийн алдааг илрүүлэх боломжтой. Гэхдээ энэ лабын алдааг (I3) барихад AI-ийн шинэ инвариантууд нэмэлт юм өгөхгүй — I3 аль хэдийн хангалттай байсан. Ер нь AI нь спецификацийн хоосон зайг (тодорхойгүй тохиолдлууд) олох, инвариантын санал гаргахад хурдан туслах боловч түүний хариуг checker-ээр бодитоор шалгаж байж л итгэж болно.
