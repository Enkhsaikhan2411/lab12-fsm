# Лаб 12: Загварт суурилсан тест ба мини model checker

Энхсайхан /B242270097/

## Орчин

```
openjdk 26.0.2.1 2026-08-18
OpenJDK Runtime Environment Temurin-26.0.2.1+1 (build 26.0.2.1+1)
OpenJDK 64-Bit Server VM Temurin-26.0.2.1+1 (build 26.0.2.1+1, mixed mode, sharing)
```

```
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Maven home: C:\tools\apache-maven-3.9.9
Java version: 26.0.2.1, vendor: Eclipse Adoptium, runtime: C:\Program Files\Eclipse Adoptium\jdk-26.0.2.101-hotspot
Default locale: en_US, platform encoding: UTF-8
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## A. FSM диаграм

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin (false)
    IDLE --> IDLE : turnCrank (false)
    IDLE --> IDLE : refill(n > 0) / gumballs += n (true)

    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана (true)
    READY --> READY : refill(n > 0) / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin (false)
    SOLD_OUT --> SOLD_OUT : turnCrank (false)
    SOLD_OUT --> IDLE : refill(n > 0) / gumballs += n (true)

```
refill(n <= 0) нь төлөв, бохь аль алиныг нь өөрчлөхгүй (false буцаана).


## B. Шилжилтийн хүснэгт ба тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|----------|-------|-------|------------|-------------|
| 0a | [*] | new GumballMachine(n) | n > 0 | IDLE | init_positiveGumballs_IDLE |
| 0b | [*] | new GumballMachine(n) | n == 0 | SOLD_OUT | init_zeroGumballs_SOLD_OUT |
| 1 | IDLE | insertCoin | | READY | idle_insertCoin_toReady |
| 2 | IDLE | ejectCoin | | IDLE | idle_ejectCoin_ignored |
| 3 | IDLE | turnCrank | | IDLE | idle_turnCrank_ignored |
| 4 | IDLE | refill(n) | n > 0 | IDLE | idle_refill_staysIdle |
| 5 | READY | insertCoin | | READY | ready_insertCoin_ignored |
| 6 | READY | ejectCoin | | IDLE | ready_ejectCoin_toIdle |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | ready_turnCrank_manyLeft_toIdle |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | ready_turnCrank_lastOne_toSoldOut |
| 9 | READY | refill(n) | n > 0 | READY | ready_refill_staysReady |
| 10 | SOLD_OUT | insertCoin | | SOLD_OUT | soldOut_insertCoin_ignored |
| 11 | SOLD_OUT | ejectCoin | | SOLD_OUT | soldOut_ejectCoin_ignored |
| 12 | SOLD_OUT | turnCrank | | SOLD_OUT | soldOut_turnCrank_ignored |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE | soldOut_refill_toIdle |

refill(n <= 0) нь шилжилтийн хүснэгтэд тусдаа мөр биш, тест бичээгүй.

Ажиллуулалт (`results/mvn-test-B.txt`): `Tests run: 15, Failures: 1, Errors: 0, Skipped: 0`.

Унасан тест: `ready_turnCrank_lastOne_toSoldOut`, `GumballMachineTest.java:99`, `assertFalse(m.hasCoin())` нь `expected: <false> but was: <true>` гэж унасан. Энэ нь Хэсэг C-ийн checker-ээр дахин шалгагдана. Кодыг D хэсэг хүртэл засаагүй.

### Энэ юу батлав, юу батлаж чадсангүй

Шилжилт бүр нэг удаа туршигдаж, ихэнх шилжилтэд төлөв, буцаах утга, бохьны тоо зөв байгааг баталсан. Нэг тест hasCoin assert дээр унасан нь тухайн assert-ийг бичсэн учраас алдаа баригдсан гэсэн үг. Харин тест бүр ганц богино дараалал шалгадаг тул олон event дараалан дуудахад гарах алдааг, мөн I1-I3 инвариантуудыг бүх дараалал дээр шалгаж чадахгүй. Тест нь зөвхөн миний бичсэн assert-ээр хязгаарлагддаг тул тэр assert байхгүй бол алдаа ил гарахгүй байж магадгүй.

## C. Bounded model checker

`ExplorerTest.java` нь 4 event (insertCoin, ejectCoin, turnCrank, refill(2)), гүн 0-5, эхний бохь 0, 1, 3 дээр бүх дарааллыг шалгаж I1, I2, I3 инвариантыг тулгана. Гүнийг 0-ээс өсгөж хайдаг тул эхний олдсон зөрчил нь хамгийн богино.

Гаралт (`results/checker-bug.txt`): `TOTAL=4095 (without empty: 4092)`, `VIOLATIONS=196`, `BUILD FAILURE`.

Хамгийн богино сөрөг жишээ: эхний бохь 1, дараалал `insertCoin -> turnCrank`, зөрчигдсөн инвариант I3 (`hasCoin == (state == READY)`).

Хэсэг B-гийн `ready_turnCrank_lastOne_toSoldOut` тест яг энэ дарааллыг шалгасан ба `assertFalse(m.hasCoin())` assert нь барьсан. Төлөв, бохьны тоо, `dispensed` assert-ууд ногоон байсан тул hasCoin assert байхгүй бол энэ тест алдааг алдах байсан. Checker нь ямар assert бичихээ урьдчилж мэдэх шаардлагагүйгээр бүх богино дарааллыг инварианттай тулгадаг.

## D. Алдааг засах ба дахин баталгаажуулах

Алдаа: `turnCrank()` дотор `hasCoin = false;` нь зөвхөн `gumballs > 0` салаанд байсан. Сүүлчийн бохь гарахад (`else` салаа) зоосны тэмдэг арилахгүй, SOLD_OUT төлөвт `hasCoin` үнэн хэвээр үлддэг байсан.

Засвар (`git diff 011e7a1 -- src/main`):

```diff
         gumballs--;
         dispensed++;
+        hasCoin = false;
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
```

| Үе шат | Файл | Үр дүн |
|--------|------|--------|
| Регресс тест, засвар өмнө | `results/mvn-test-regression-red.txt` | `Tests run: 16, Failures: 2` |
| Checker, засвар өмнө | `results/checker-bug.txt` | `TOTAL=4095`, `VIOLATIONS=196`, BUILD FAILURE |
| Checker, засвар дараа | `results/checker-clean.txt` | `TOTAL=4095`, `VIOLATIONS=0`, BUILD SUCCESS |
| Бүх тест, засвар дараа | `results/mvn-test-final.txt` | `Tests run: 17, Failures: 0`, BUILD SUCCESS |

### "Гүн 5-д зөрчилгүй" нь баталгаа мөн үү

Үгүй, энэ нь алдаагүй гэсэн бүрэн баталгаа биш. Checker нь зөвхөн 4 event, гүн 5 хүртэл, эхний бохь 0, 1, 3 тохиолдолд, мөн зөвхөн I1-I3 инвариантуудыг шалгасан. Гүн 6 ба түүнээс урт дараалал, өөр эхний бохь, өөр refill хэмжээ, мөн I1-I3-д ороогүй шинж чанар (жишээ нь бохьны тоо зөв гарсан эсэх) шалгагдаагүй. Тиймээс энэ бол тухайн хязгаарын доторх баталгаа юм.

## Дүгнэлт

Загвараас тест гаргах нь шилжилт бүрийг нэг удаа шалгаж 15 тест өгсөн. Тэдгээр нь машины ердийн ажиллагааг баталсан бөгөөд нэг тест hasCoin assert дээр алдааг барьсан. Харин инвариант шалгах нь ямар assert бичихээ урьдчилж мэдэх шаардлагагүйгээр 4095 дарааллыг бүгдийг шалгаж алдааг автоматаар олсон. Тестийн сул тал нь миний санасан тохиолдол, assert-ээр хязгаарлагддаг явдал. Харин checker-ийн сул тал нь зөвхөн гүн 5 хүртэл шалгадаг явдал. TLA+ зэрэг багаж энэ лабын checker хэсгийг "том" болгодог. Энэ нь бүх төлөвийг шалгаж, давтагдсан төлөвийг хасаж, гүн хязгааргүй хайж, мөн зөвхөн инвариант биш "эцэст нь заавал болно" гэх мэт цаг хугацааны шинж чанарыг шалгадаг. Миний 30 мөрийн checker нь бүх дарааллыг шууд тоолдог тул гүн нэмэхэд тоо хурдан өсч (4^n), том машинд ажиллахаа больдог. Практикт хоёуланг нь хослуулах нь зөв: тест нь тодорхой ердийн ажиллагааг, checker нь санаанд оромгүй дарааллыг шалгана.