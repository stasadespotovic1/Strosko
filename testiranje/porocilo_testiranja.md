# 🧪 Poročilo o unit testiranju zaledja

Projekt: **$troško** · Predmet: RIS · Datum: 8. 12. 2026

Dokument opisuje unit teste za zaledje (Spring Boot) – kaj preizkušajo, kdo jih je napisal in kaj so testi pokazali.

## Kazalo

1. [Pregled](#1-pregled)
2. [Člani skupine in odgovornosti](#2-člani-skupine-in-odgovornosti)
3. [Kje so testi in kako jih zaženemo](#3-kje-so-testi-in-kako-jih-zaženemo)
4. [Opis testov: US-06 Vnos prihodka (Nikola Mojsov)](#4-opis-testov-us-06-vnos-prihodka-nikola-mojsov)
5. [Uporabljene anotacije](#5-uporabljene-anotacije)
6. [Analiza uspešnosti: odkrite napake in popravki](#6-analiza-uspešnosti-odkrite-napake-in-popravki)
7. [Rezultat zagona](#7-rezultat-zagona)

---

## 1. Pregled

Cilj vaje je, da so implementirane funkcionalnosti zaledja preverjene z avtomatskimi unit testi. Testi so napisani z **JUnit 5** in **Mockito** (ogrodji iz `spring-boot-starter-test`). Pri testih kontrolerjev je repozitorij (baza) nadomeščen z Mockito objektom, zato testi ne potrebujejo PostgreSQL in tečejo v sekundi.

Vsak test preverja eno stvar, ima opisno ime in `@DisplayName` ter komentar. Pokriti so **pozitivni** scenariji (veljaven vnos, pravilen izračun) in **negativni** (neveljaven vnos, napačen mesec, mejne vrednosti).

## 2. Člani skupine in odgovornosti

| Član | Funkcionalnost | Testni razred | Št. testnih metod |
|---|---|---|---|
| **Nikola Mojsov** (@mojsov) | US-06 Vnos prihodka (PU4) | `rest/PrihodekControllerTest` | 22 (42 izvedb s parametriziranimi) |
| Staša Despotović (@stasadespotovic1) | US-05 Upravljanje uporabniških računov (PU10) | _dopolni: ime testnega razreda_ | _dopolni_ |
| Lea Bogoevska (@leabogoevska26) | US-07 Ponavljajoči se stroški (PU8) | `service/PonavljajociStrosekTest` | _Lea dopolni: število testov in kratek opis_ |

Že obstoječi test `service/PreverjanjeBudgetaServiceTest` (preverjanje budgeta in opozorila, PU6/PU7) ostaja v istem projektu in se izvaja skupaj z novimi testi.

## 3. Kje so testi in kako jih zaženemo

Testi so v standardni Maven mapi, kjer jih Maven samodejno poišče. V mapi `testiranje/` je samo to poročilo.

```
backend/src/test/java/si/um/feri/backend/
├── BackendApplicationTests.java              # zagon Spring konteksta (potrebuje bazo)
├── rest/
│   └── PrihodekControllerTest.java           # US-06 Vnos prihodka
└── service/
    └── PreverjanjeBudgetaServiceTest.java    # PU6/PU7 Preverjanje budgeta
testiranje/
└── porocilo_testiranja.md                    # to poročilo
```

Zagon vseh testov (baza mora teči, ker `BackendApplicationTests` odpre Spring kontekst):

```bash
cd backend
./mvnw test
```

Zagon samo unit testov za prihodke (brez baze):

```bash
./mvnw test -Dtest=PrihodekControllerTest
```

V IntelliJ: desni klik na `PrihodekControllerTest` → **Run 'PrihodekControllerTest'**.

## 4. Opis testov: US-06 Vnos prihodka (Nikola Mojsov)

Testira se razred `PrihodekController` (`POST /prihodki`, `GET /prihodki?mesec=`), ki skrbi, da je vnesen prihodek veljaven in da uporabnik vidi pravilne prihodke in vsoto za mesec. Napake pri denarju so za uporabnika zelo opazne, zato so mejni primeri posebej pomembni.

### 4.1 Preverjanje vnosa

| Test | Kaj preverja | Zakaj je pomemben |
|---|---|---|
| `veljavenVnosJeSprejet` | Veljaven prihodek (250 €, datum, vir, opis) je sprejet. | Osnovni uspešni scenarij. |
| `opisJeNeobvezen` | Prihodek brez opisa (`null`) je veljaven. | Opis je po PU4 neobvezen. |
| `neveljavenZnesekJeZavrnjen` (6 izvedb) | Znesek 0, −5, −0,01, `NaN`, ±∞ → »Znesek mora biti večji od 0.« | Prepreči nesmiselne vrednosti. |
| `znesekPodEnimCentomJeZavrnjen` (3) | 0,001 / 0,004 / 0,0049 → »Znesek mora biti vsaj 0,01 €.« | Brez tega se je shranil prihodek 0 € (glej razdelek 6). |
| `najmanjsiZnesekJeSprejet` | 0,01 € je še sprejet. | Mejna vrednost. |
| `previsokZnesekJeZavrnjen` (3) | 1 000 000 001, 1e17, `Double.MAX_VALUE` → »Znesek je prevelik.« | Brez tega se je shranil napačen znesek (razdelek 6). |
| `znesekNaZgornjiMejiJeSprejet` | 1 000 000 000 € je še sprejet. | Mejna vrednost. |
| `manjkajociDatumJeZavrnjen` | Brez datuma → »Datum je obvezen.« | Sprejemni kriterij 5. |
| `manjkajociVirJeZavrnjen` | Brez vira → »Vir prihodka je obvezen.« | Sprejemni kriterij 6/9. |
| `dolzinaOpisaJeOmejena` | 256 znakov zavrnjeno, 255 sprejeto. | Meja ustreza stolpcu v bazi. |

### 4.2 Pomožne metode

| Test | Kaj preverja | Zakaj je pomemben |
|---|---|---|
| `zneskiSeZaokrozijoNaDveDecimalki` (5) | 19,999 → 20,0; 19,994 → 19,99; 0,004 → 0,0 … | Zneski v evrih imajo največ dve decimalki. |
| `prazenOpisPostaneNull` (3) | `""`, `"   "`, `"\t "` → `null`. | Prazen opis mora biti enak kot brez opisa. |
| `opisSeObreze` | `"  Plača  "` → `"Plača"`, `null` ostane `null`. | Čisti podatki v bazi. |

### 4.3 `POST /prihodki` (z Mockito repozitorijem)

| Test | Kaj preverja | Zakaj je pomemben |
|---|---|---|
| `prihodekSeShraniPravilno` | Status 201; shranjen prihodek ima prijavljenega uporabnika, `id` = 0, znesek zaokrožen (19,999 → 20,0), opis obrezan. | Uporabnik ne more vplivati na `id` in lastnika. |
| `opisIzPresledkovSeShraniKotNull` | Opis `"   "` se shrani kot `null`. | Skladnost podatkov. |
| `neveljavenVnosSeNeShrani` | Znesek 0 → izjema 400; `verifyNoInteractions(dao)`. | Neveljaven vnos nikoli ne doseže baze. |

### 4.4 `GET /prihodki`

| Test | Kaj preverja | Zakaj je pomemben |
|---|---|---|
| `vrneMesecnePrihodkeInVsoto` | Prihodka 250 € in 120,50 € → vsota 370,50 €. | Sprejemni kriterij 2. |
| `mesecBrezPrihodkovImaVsotoNic` | Prazen mesec → vsota 0, prazen seznam. | Prazno stanje. |
| `vsotaSeZaokrozi` | 0,1 + 0,2 + 0,3 = 0,6 (brez decimalnih napak). | Pravilen izračun z `double`. |
| `februarVPrestopnemLetu` | Za `2024-02` se kliče baza z obdobjem 1.–29. 2. | Pravilne meje meseca. |
| `neveljavenMesecJeZavrnjen` (5) | `2026-13`, `november`, `2026/11`, `2026-1`, `26-11` → 400; baza se ne pokliče. | Obravnava napak. |
| `brezMesecaJeTekociMesec` (2) | `""` in `"   "` → tekoči mesec. | Privzeto vedenje. |

## 5. Uporabljene anotacije

| Anotacija | Kje | Za kaj |
|---|---|---|
| `@Test` | vse navadne metode | označi testno metodo |
| `@DisplayName` | razred in metode | berljiv opis testa v poročilu zagona |
| `@ParameterizedTest` + `@ValueSource` | neveljavni zneski, meseci, opisi | isti test z več vhodi |
| `@CsvSource` | zaokroževanje | pari (vhod, pričakovano) |
| `@BeforeEach` | `pripravi()` | pred vsakim testom nov kontroler in uporabnik |
| `@ExtendWith(MockitoExtension.class)` + `@Mock` | razred, polje `dao` | lažni repozitorij brez baze |

## 6. Analiza uspešnosti: odkrite napake in popravki

Pri načrtovanju mejnih primerov za teste so se v `PrihodekController` pokazale **tri napake**. Za vsako smo napisali test, ki ga stara koda ne bi prestala, in jo popravili.

| # | Napaka (stara koda) | Test, ki jo pokrije | Popravek |
|---|---|---|---|
| 1 | Znesek `0,004` je prestal preverjanje (`> 0`), nato pa se je zaokrožil na `0,00` in **shranil se je prihodek 0 €**. | `znesekPodEnimCentomJeZavrnjen` | `preveriVnos` zavrne znesek, ki se zaokroži na manj kot 0,01 € (»Znesek mora biti vsaj 0,01 €.«). |
| 2 | Pri zelo velikem znesku (npr. `1e17`) je zaokroževanje (`Math.round`) preseglo obseg tipa `long` in se je **tiho shranil napačen znesek** (`9,22e16`). | `previsokZnesekJeZavrnjen` | Uvedena zgornja meja `MAKS_ZNESEK` (1 000 000 000 €) in sporočilo »Znesek je prevelik.«. |
| 3 | Opis iz samih presledkov se je shranil kot **prazen niz**, medtem ko frontend za prazen opis pošlje `null`. | `prazenOpisPostaneNull`, `opisIzPresledkovSeShraniKotNull` | Nova metoda `ocistiOpis`: obreže opis, prazen rezultat postane `null`. |

Vedenje stare in nove kode smo primerjali tudi s kratkim ločenim Java programom (npr. `0,004` → `0,0`; `1e17` → `9,223372036854776E16`), da so razlogi za napake potrjeni.

Spremembe: `backend/src/main/java/si/um/feri/backend/rest/PrihodekController.java`. Dodan je tudi eksplicitni test starter v `backend/pom.xml` (`spring-boot-starter-test`), da sta Mockito in JUnit Params zagotovo na voljo.

## 7. Rezultat zagona

Testi so bili zagnani z ukazom `./mvnw test -Dtest=PrihodekControllerTest` (9. 12. 2026):

```
Tests run: 42, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Vseh 42 izvedb testov (22 testnih metod, med njimi parametrizirani) je uspešnih.
## Zaključek

Unit testi pokrivajo veljavne in neveljavne vnose, mejne vrednosti zneska in dolžine opisa, pravilen izračun vsote po mesecih in obravnavo napačnega meseca. Med pisanjem testov smo odkrili in odpravili tri napake pri obdelavi zneska in opisa.
