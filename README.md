# Лаборатори №11: Mutation testing — PIT

**Овог нэр:** Д.Алтанбагана
**Оюутны код:** B222270827
**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

## Орчин

```
$ java -version
openjdk version "26.0.1" 2026-04-21
OpenJDK Runtime Environment (build 26.0.1+8-34)
OpenJDK 64-Bit Server VM (build 26.0.1+8-34, mixed mode, sharing)

$ mvn -version
Apache Maven 3.10.1 (3afd8084b5629f80b97750906a719879ed4cd283)
```

Хэрэгслүүд: JUnit 5 (Jupiter), JaCoCo 0.8.12, PIT (pitest) 1.16.1 — мутаторын багц `STRONGER`.

---

## Эхний хэмжилт: хамралт vs мутацийн оноо

Starter-ийн сул тестийн багцаар хоёр өөр хэмжилт хийв.

### JaCoCo (кодын хамралт)

| Үзүүлэлт | Утга |
|---|---|
| Line Coverage | **25/25 (100%)** |
| Branch Coverage | **38/41** |
| Тест | 6 ширхэг, бүгд тэнцсэн |

Гаралт: [results/mvn-verify-start.txt](results/mvn-verify-start.txt), [results/jacoco-start.csv](results/jacoco-start.csv)
Зураг: ![JaCoCo эхлэл](jacoco-start.png)

### PIT (мутацийн хамралт)

| Үзүүлэлт | Утга |
|---|---|
| Generated mutations | **63** |
| Killed | **17** |
| **Mutation Coverage** | **27%** |
| Test Strength | 27% |

Гаралт: [results/pit-start.txt](results/pit-start.txt) — доторх гол мөр:
```
>> Line Coverage (for mutated classes only): 25/25 (100%)
>> Generated 63 mutations Killed 17 (27%)
```
Зураг: ![PIT эхлэл](pit-start.png)

### Ажиглалт (зөрүү юуг хэлж байна вэ)

JaCoCo кодын мөрийг 100% хамарсан ч PIT-ийн 63 мутантаас ердөө 17 нь л үхэж, mutation coverage 27% гарлаа — 46 мутант амьд үлдэв. Хамралт нь зөвхөн "тест код дээр очсон эсэх"-ийг хэмждэг бол mutation testing нь "тест кодын алдааг **барьж чадах эсэх**"-ийг хэмждэг учир ийм том зөрүү үүсэв. Эндхийн assertion-ууд `assertNotNull`, `assertTrue(муж)` гэх мэт сул тул код өөрчлөгдсөн ч (мутант) буцах утга хэвээр "ямар нэг юм" байвал тест унадаггүй — тийм учраас хамралт өндөр ч чанар доогуур байна.

---

## Хэсэг A: Амьд мутантуудыг ангилах

PIT эхлэлийн хэмжилтэд **63 мутантаас 46 нь амьд үлдэв**. Бүрэн жагсаалт: [results/survived-start.txt](results/survived-start.txt). Доор мөр ба мутацийн төрлөөр нэгтгэн ангилав (ижил шалтгаантайг нэг мөрөнд нэгтгэсэн).

### letterGrade (мөр 20, 23–27)

| Мөр | Мутаци (PIT) | Тоо | Ангилал | Үндэслэл | Арга хэмжээ |
|---|---|---|---|---|---|
| 20 | changed conditional boundary (`<`/`>` → `<=`/`>=`) | 2 | Тест дутуу | Зааг 0 ба 100-г яг тествэл барина; одоо зөвхөн −1/101 шалгаж байна | B2: score=0, score=100 зааг |
| 23–26 | changed conditional boundary (`>=` → `>`) | 4 | Тест дутуу | 90/80/70/60 заагийг яг шалгаагүй | B2: 90/89.99, 80/79.99, 70/69.99, 60/59.99 |
| 23–26 | removed conditional (true/false) | 8 | Assertion сул | Салаа албадан авсан ч `assertNotNull` үргэлж тэнцдэг тул барихгүй | B1: яг үсгэн дүнг `assertEquals` |
| 23–27 | replaced return value with `""` | 5 | Assertion сул | `letterGrade(95)` нь `""` буцаасан ч `assertNotNull("")` тэнцэнэ | B1: `assertEquals("A", ...)` |

### gpa (мөр 36, 38, 40, 44)

| Мөр | Мутаци (PIT) | Тоо | Ангилал | Үндэслэл | Арга хэмжээ |
|---|---|---|---|---|---|
| 38, 40 | Replaced double addition with subtraction (`+=3`, `+=1`) | 2 | Assertion сул | B, D дүнгийн оноо сөрөг болсон ч голч муж [0,4]-д хэвээр тул `assertTrue(муж)` барихгүй | B1: голчийн яг утгыг `assertEquals` (жишээ {95,85}→3.5) |
| 44 | replaced double return with `0.0d` | 1 | Assertion сул | Голч 0.0 буцаасан ч муж шалгалт тэнцдэг | B1: голчийн яг утгыг шалгана |
| 36 | Changed switch default to be first case | 1 | Assertion сул | `default` (F дүн) салааг эхний case (`+4`) руу үсэргэдэг тул `{40}`→F оролтын голч 0 биш 4 болно — муж шалгалт үүнийг барьдаггүй (equivalent БИШ) | B1: F дүнтэй оролтын голчийг яг `assertEquals(0.0, ...)` |

### scholarship (мөр 48, 51–54)

| Мөр | Мутаци (PIT) | Тоо | Ангилал | Үндэслэл | Арга хэмжээ |
|---|---|---|---|---|---|
| 48 | changed conditional boundary (×2) | 2 | Тест дутуу | gpa=0, gpa=4, credits=0 заагийг яг шалгаагүй | B2: зааг дээрх зөв/буруу оролт |
| 48 | removed conditional (true) | 1 | Assertion сул | Оролтын шалгалтын салаа баригдаагүй | B1/B2: заагийн оролт |
| 51 | removed conditional — `hasViolation` (true/false) | 2 | Assertion сул | Зөрчлийг үл тоосон ч буцах утга [0,100]-д хэвээр тул муж шалгалт барихгүй | B1: зөрчилтэй үед `assertEquals(0, ...)` |
| 52–53 | changed conditional boundary (`>=` → `>`) | 4 | Тест дутуу | 3.8/3.4/3.0 ба credits 15/12 заагийг яг шалгаагүй | B2: 3.8/15, 3.4/12, 3.0 заагууд |
| 52–54 | removed conditional (true/false) | 6 | Assertion сул | Салаа албадан өөрчилсөн ч муж шалгалт барихгүй | B1: тэтгэлгийн яг дүн (100/70/50/0) `assertEquals` |
| 52–54 | replaced int return with 0 (`return 100/70/50` → `0`) | 3 | Assertion сул | 0 буцаасан ч муж шалгалт [0,100]-д тэнцэнэ | B1: `assertEquals(100/70/50, ...)` |

### Нэгтгэл

| Ангилал | Тоо | Засах арга |
|---|---|---|
| Тест дутуу (зааг) | 13 | B2 — зааг утгын тест |
| Assertion сул | 33 | B1 — яг утгын `assertEquals` |
| **Нийт амьд** | **46** | |

**Гол ажиглалт:** амьд мутантуудын дийлэнх (33) нь assertion сул (`assertNotNull`, муж шалгалт) учраас, 13 нь зааг утгын тест дутуугаас үүдэлтэй. Эхлэлийн 46 мутант бүгд барих боломжтой (equivalent биш) харагдсан. Гэвч B-д устгасны дараа мөр 48-ийн нэг мутант амьд үлдсэн нь bytecode түвшний жинхэнэ equivalent болох нь тогтоогдсон (доор Хэсэг B-г үз). Өөрөөр хэлбэл тестүүд код дээр очсон (хамралт 100%) ч юуг ч нарийн шалгаагүй байна.

## Хэсэг B: Тестүүдийг хүчтэй болгох

Хоёр төрлийн засвар: **B1** — сул assertion-уудыг яг утгын `assertEquals` болгох; **B2** — зааг утгын тестүүд нэмэх.

### B1 — Assertion-уудыг хүчтэй болгох

Гурван сул тестийг яг утгаар сольсон (src/main өөрчлөөгүй):
- `letterGrade`: `assertNotNull(...)` → `assertEquals("A", letterGrade(95))` гэх мэт үсгэн дүн
- `gpa`: `assertTrue(0..4)` → `assertEquals(3.5, gpa({95,85}))`, `1.5`, `0.0`
- `scholarship`: `assertTrue(0..100)` → `assertEquals(100/70/50/0, ...)`

Гаралт: [results/pit-B1.txt](results/pit-B1.txt)

### B2 — Зааг утгын тестүүд

Дөрвөн тест нэмэв (src/main өөрчлөөгүй):
- `letterGrade_boundaries`: 100, 90, 89.99, 80, 79.99, 70, 69.99, 60, 59.99, 0 — бүх заагийг яг шалгаж `changed conditional boundary` мутантуудыг унагана
- `gpa_eachLetterGrade`: {95},{85},{75},{65},{30} → 4.0/3.0/2.0/1.0/0.0 — switch-ийн бүх үсгэн дүн
- `scholarship_boundaries`: 3.8/15→100, 3.4/12→70, 3.0/0→50, оролтын хязгаар gpa=0, gpa=4, credits=0
- `scholarship_conditionCombos`: `&&` нөхцөлийн `removed conditional` мутантуудыг унагах хосолсон оролт (3.5/15→70, 3.9/10→50, 3.0/12→50, 3.5/5→50)

Гаралт: [results/pit-B2.txt](results/pit-B2.txt)
Эцсийн PIT тайлан: ![PIT эцсийн](pit-final.png)

### Хэмжилтийн явц

| Хэмжилт | Killed | Mutation Coverage | Тайлбар |
|---|---|---|---|
| Эхлэл | 17/63 | 27% | Сул assertion-ууд |
| B1 | 45/63 | 71% | Яг утгын `assertEquals` (+28) |
| **B2** | **62/63** | **98%** | Зааг утгын тестүүд (+17) |

**Зорилт хангагдсан:** Mutation Coverage 98% ≥ 85%. Нийт 10 тест, 62/63 мутант устсан.

### Үлдсэн 1 мутант — equivalent гэдгийг нотолсон

Мөр 48 (`if (gpa < 0 || gpa > 4 || credits < 0)`)-д `RemoveConditionalMutator_ORDER_IF` мутант амьд үлдэв (`removed conditional - replaced comparison check with true`). Энэ нь **equivalent мутант** болохыг туршилтаар баталлаа: гурван нөхцөл (`gpa < 0`, `gpa > 4`, `credits < 0`)-ийг тус бүрд нь эх кодод `true` болгож туршихад **гурвуулаа одоогийн тестээр баригдаж (унаж) байна**. Тэгэхээр PIT-ийн амьд үлдсэн bytecode-мутант нь эдгээр бодит өөрчлөлтийн аль нэгтэй ч тохирохгүй — `||` богино холболтын илүүдэл нөхцөлт үсрэлт учир ямар ч оролтод зан төлөв өөрчлөгддөггүй. Иймд equivalent (баригдах боломжгүй). Equivalent-ийг хассан **Test Strength бодитоор 100%**.

## Хэсэг C: Гараар нэг мутант

### Гар мутаци — PIT-гүйгээр

`ScholarshipCalculator.java`-ийн мөр 52-ын нөхцөлийг гараар өөрчлөв:

```java
// өмнө:  if (gpa >= 3.8 && credits >= 15) return 100;
// дараа: if (gpa >  3.8 && credits >= 15) return 100;
```

`mvn test` ажиллуулахад **1 тест унав** (B2-оо зөв хийсний баталгаа):

```
scholarship_boundaries(ScholarshipCalculatorTest.java:100)
expected: <100> but was: <70>
```

Шалтгаан: `gpa > 3.8` үед яг заагийн оролт `scholarship(3.8, 15, false)` нь 100 биш, доош унаж 70 буцаана. Зааг утгын тест (`assertEquals(100, scholarship(3.8, 15, false))`) үүнийг шууд барьлаа. Гаралт: [results/mvn-test-manual-mutant.txt](results/mvn-test-manual-mutant.txt). Дараа нь `git restore src/main`-ээр кодыг буцаасан (мутацитай кодыг commit хийгээгүй).

### Өөрийн equivalent мутант

`letterGrade`-ийн мөр 22-ын нөхцөлийг ингэж өөрчилье:

```java
// өмнө:  if (score >= 90) return "A";
// дараа: if (score >= 90.0) return "A";
```

`score` нь `double` тул `score >= 90` харьцуулалтад бүхэл тоон `90` автоматаар `90.0` болж өргөтгөгддөг — иймээс `90` ба `90.0` хувилбар хоёр bytecode-ийн хувьд ижилхэн ажиллана. Ямар ч оролт (`score`-ийн ямар ч утга) хоёр хувилбарын үр дүнг ялгаж чадахгүй тул энэ мутантыг барих тест бичих боломжгүй — энэ бол **жинхэнэ equivalent мутант**.

## Дүгнэлт

Энэ лабаар хамралт (coverage) ба mutation score хоёр огт өөр зүйл болохыг нүдээр үзлээ. Эхэнд тестийн багц JaCoCo-гоор Line 100%, Branch 38/41 өгч "төгс" харагдаж байсан ч PIT-ээр үзэхэд 63 мутантаас ердөө 17 нь л үхэж, mutation score 27% байв. Учир нь хамралт зөвхөн кодын мөр тест дээр **очсон эсэхийг** хэмждэг бол, mutation testing тест нь алдааг **барьж чадах эсэхийг** хэмждэг. Сул assertion-уудыг (`assertNotNull`, муж шалгалт) яг утгын `assertEquals` болгож, зааг утгын тестүүд нэмснээр score 27% → 71% → 98% болж өслөө. Үлдсэн 1 мутант нь bytecode түвшний equivalent мутант болохыг туршилтаар тогтоосон тул бодит Test Strength 100%. 

AI-гаар тест бичүүлбэл mutation score-оор заавал шалгах хэрэгтэй: AI ихэвчлэн хамралтыг өндөр гаргадаг ч assertion-ууд нь сул, зааг утгыг алгасдаг тул олон мутант амьд үлдэж болзошгүй. Өөрөөр хэлбэл "ногоон" хамралт тестийн чанарыг баталгаажуулдаггүй — жинхэнэ чанарыг mutation score л харуулдаг.
