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

_(дараагийн алхам)_

## Хэсэг B: Тестүүдийг хүчтэй болгох

_(дараагийн алхам)_

## Хэсэг C: Гараар нэг мутант

_(дараагийн алхам)_

## Дүгнэлт

_(дараагийн алхам)_
