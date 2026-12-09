# 🧪 Poročilo o unit testiranju zaledja

Projekt: **$troško** · Predmet: RIS · Datum: 8. 12. 2026

Dokument opisuje unit teste za zaledje (Spring Boot) – kaj preizkušajo, kdo jih je napisal in kaj so testi pokazali.

## Kazalo

1. [Pregled](#1-pregled)
2. [Člani skupine in odgovornosti](#2-člani-skupine-in-odgovornosti)
3. [Kje so testi in kako jih zaženemo](#3-kje-so-testi-in-kako-jih-zaženemo)
4. [Opis testov: US-06 Vnos prihodka (Nikola Mojsov)](#4-opis-testov-us-06-vnos-prihodka-nikola-mojsov)
5. [Opis testov: US-01 Registracija in US-05 Upravljanje uporabniških računov (Staša Despotović)](#5-opis-testov-us-01-registracija-in-us-05-upravljanje-uporabniških-računov-staša-despotović)
6. [Uporabljene anotacije](#6-uporabljene-anotacije)
7. [Analiza uspešnosti: odkrite napake in popravki](#7-analiza-uspešnosti-odkrite-napake-in-popravki)
8. [Rezultat zagona](#8-rezultat-zagona)

---

## 1. Pregled

Cilj vaje je, da so implementirane funkcionalnosti zaledja preverjene z avtomatskimi unit testi. Testi so napisani z **JUnit 5** in **Mockito** (ogrodji iz `spring-boot-starter-test`). Pri testih kontrolerjev je repozitorij (baza) nadomeščen z Mockito objektom, zato testi ne potrebujejo PostgreSQL in tečejo v sekundi.

Vsak test preverja eno stvar, ima opisno ime in `@DisplayName` ter komentar. Pokriti so **pozitivni** scenariji (veljaven vnos, pravilen izračun) in **negativni** (neveljaven vnos, napačen mesec, mejne vrednosti).

## 2. Člani skupine in odgovornosti

| Član | Funkcionalnost | Testni razred | Št. testnih metod |
|---|---|---|---|
| **Nikola Mojsov** (@mojsov) | US-06 Vnos prihodka (PU4) | `rest/PrihodekControllerTest` | 22 (42 izvedb s parametriziranimi) |
| **Staša Despotović** (@stasadespotovic1) | US-05 Upravljanje uporabniških računov (PU10) in US-01 Registracija (PU1) | `rest/AdminControllerTest`, `dto/AdminUporabnikDtoTest`, `dao/UporabnikRepositoryTest`, `dto/RegistracijaRequestTest` | 5 (8 izvedb s parametriziranim) |
| Lea Bogoevska (@leabogoevska26) | US-07 Ponavljajoči se stroški (PU8) | `service/PonavljajociStrosekTest` | _Lea dopolni: število testov in kratek opis_ |

Že obstoječi test `service/PreverjanjeBudgetaServiceTest` (preverjanje budgeta in opozorila, PU6/PU7) ostaja v istem projektu in se izvaja skupaj z novimi testi.

## 3. Kje so testi in kako jih zaženemo

Testi so v standardni Maven mapi, kjer jih Maven samodejno poišče. V mapi `testiranje/` je samo to poročilo.

```
backend/src/test/java/si/um/feri/backend/
├── BackendApplicationTests.java              # zagon Spring konteksta (potrebuje bazo)
├── dao/
│   └── UporabnikRepositoryTest.java          # US-05 iskanje uporabnikov
├── dto/
│   ├── AdminUporabnikDtoTest.java            # US-05 podatki o računu za administratorja
│   └── RegistracijaRequestTest.java          # US-01 Registracija
├── rest/
│   ├── AdminControllerTest.java              # US-05 Upravljanje uporabniških računov
│   └── PrihodekControllerTest.java           # US-06 Vnos prihodka
└── service/
    ├── PonavljajociStrosekTest.java          # US-07 Ponavljajoči se stroški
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

Zagon samo unit testov za registracijo in upravljanje uporabniških računov (brez baze):

```bash
./mvnw test -Dtest="AdminControllerTest,AdminUporabnikDtoTest,UporabnikRepositoryTest,RegistracijaRequestTest"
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

## 5. Opis testov: US-01 Registracija in US-05 Upravljanje uporabniških računov (Staša Despotović)

Testi pokrivajo dve funkcionalnosti: upravljanje uporabniških računov, ki ga izvaja administrator (US-05, PU10), in registracijo (US-01, PU1). Pri obeh gre predvsem za varnost. Administrator lahko blokira ali izbriše tuj račun, zato mora strežnik zanesljivo zavrniti vsakogar, ki do tega ni upravičen, v odgovorih pa ne sme razkriti gesla.

Testi uporabljajo samo JUnit, brez Mockita in brez baze:

- V `AdminControllerTest` je kontroler ustvarjen brez repozitorijev (`null`). Zahtevo mora zavrniti, še preden dostopa do baze. Če bi preverjanje manjkalo, bi koda poskušala uporabiti repozitorij in test bi padel.
- V `RegistracijaRequestTest` preveri podatke validator Jakarta Bean Validation. Ta upošteva anotacije `@Email`, `@NotBlank` in `@Size` v `RegistracijaRequest`, tako kot ob pravi zahtevi na strežnik.

### 5.1 Upravljanje uporabniških računov (US-05)

| Test | Kaj preverja | Zakaj je pomemben |
|---|---|---|
| `navadenUporabnikNimaDostopa` (`rest/AdminControllerTest`) | Uporabnik z vlogo `UPORABNIK` poskusi blokirati račun → 403 »Do te strani nimate dostopa.« | Sprejemni kriterij 9. Gumb *Uporabniki* je navadnemu uporabniku skrit, API pa lahko kdorkoli pokliče neposredno. *(negativen)* |
| `administratorNeMoreBlokiratiSvojegaRacuna` (`rest/AdminControllerTest`) | Administrator poskusi blokirati in izbrisati svoj račun → v obeh primerih 400 »Svojega računa ne morete blokirati ali izbrisati.« | Sprejemni kriterij 8: administrator ne sme ostati brez dostopa do aplikacije. *(negativen)* |
| `dtoVsebujePodatkeRacunaBrezGesla` (`dto/AdminUporabnikDtoTest`) | `AdminUporabnikDto.iz` prenese ID, ime, e-pošto, datum registracije, vlogo in stanje. Zgoščenega gesla v rezultatu ni. | Sprejemni kriterij 1 (stolpci tabele *Uporabniki*). Geslo nikoli ne sme priti v brskalnik. *(pozitiven)* |
| `posebniZnakiSeIscejoDobesedno` (`dao/UporabnikRepositoryTest`) | `escapeLike`: `100%` → `100!%`, `ana_novak` → `ana!_novak`, `pozor!` → `pozor!!`; navaden niz `ana` ostane enak. | Sprejemni kriterij 2. V poizvedbi `LIKE` sta `%` in `_` nadomestna znaka, zato bi iskanje `%` brez tega vrnilo vse račune. *(pozitiven)* |

### 5.2 Registracija (US-01)

| Test | Kaj preverja | Zakaj je pomemben |
|---|---|---|
| `neveljavenEmailJeZavrnjen` (`dto/RegistracijaRequestTest`, 4 izvedbe) | E-naslovi `ana.primer.si`, `ana@`, `@primer.si` in `ana novak@primer.si` → natanko ena napaka, pri polju `email`, s sporočilom »E-poštni naslov ni veljavne oblike.« | Sprejemni kriterij 3. Ker sta ime in geslo veljavna, test hkrati preveri, da se napaka pojavi samo pri e-naslovu. *(negativen)* |

## 6. Uporabljene anotacije

| Anotacija | Kje | Za kaj |
|---|---|---|
| `@Test` | vse navadne metode | označi testno metodo |
| `@DisplayName` | razred in metode | berljiv opis testa v poročilu zagona |
| `@ParameterizedTest` + `@ValueSource` | neveljavni zneski, meseci, opisi; neveljavni e-naslovi (`RegistracijaRequestTest`) | isti test z več vhodi |
| `@CsvSource` | zaokroževanje | pari (vhod, pričakovano) |
| `@BeforeEach` | `pripravi()` (tudi v `AdminControllerTest`) | pred vsakim testom nov kontroler in uporabnik |
| `@BeforeAll` + `@AfterAll` | `RegistracijaRequestTest` | validator se ustvari enkrat za vse izvedbe testa in se na koncu zapre |
| `@ExtendWith(MockitoExtension.class)` + `@Mock` | razred, polje `dao` | lažni repozitorij brez baze |

## 7. Analiza uspešnosti: odkrite napake in popravki

### 7.1 US-06 Vnos prihodka (Nikola Mojsov)

Pri načrtovanju mejnih primerov za teste so se v `PrihodekController` pokazale **tri napake**. Za vsako smo napisali test, ki ga stara koda ne bi prestala, in jo popravili.

| # | Napaka (stara koda) | Test, ki jo pokrije | Popravek |
|---|---|---|---|
| 1 | Znesek `0,004` je prestal preverjanje (`> 0`), nato pa se je zaokrožil na `0,00` in **shranil se je prihodek 0 €**. | `znesekPodEnimCentomJeZavrnjen` | `preveriVnos` zavrne znesek, ki se zaokroži na manj kot 0,01 € (»Znesek mora biti vsaj 0,01 €.«). |
| 2 | Pri zelo velikem znesku (npr. `1e17`) je zaokroževanje (`Math.round`) preseglo obseg tipa `long` in se je **tiho shranil napačen znesek** (`9,22e16`). | `previsokZnesekJeZavrnjen` | Uvedena zgornja meja `MAKS_ZNESEK` (1 000 000 000 €) in sporočilo »Znesek je prevelik.«. |
| 3 | Opis iz samih presledkov se je shranil kot **prazen niz**, medtem ko frontend za prazen opis pošlje `null`. | `prazenOpisPostaneNull`, `opisIzPresledkovSeShraniKotNull` | Nova metoda `ocistiOpis`: obreže opis, prazen rezultat postane `null`. |

Vedenje stare in nove kode smo primerjali tudi s kratkim ločenim Java programom (npr. `0,004` → `0,0`; `1e17` → `9,223372036854776E16`), da so razlogi za napake potrjeni.

Spremembe: `backend/src/main/java/si/um/feri/backend/rest/PrihodekController.java`. Dodan je tudi eksplicitni test starter v `backend/pom.xml` (`spring-boot-starter-test`), da sta Mockito in JUnit Params zagotovo na voljo.

### 7.2 US-01 Registracija in US-05 Upravljanje uporabniških računov (Staša Despotović)

Unit testi za US-01 in US-05 so bili ob prvem zagonu vsi uspešni in niso odkrili nove napake.

Da testi napako res zaznajo, smo v kopiji projekta začasno odstranili posamezna preverjanja iz kode in teste ponovno zagnali:

| Odstranjeno iz kode | Rezultat |
|---|---|
| `preveriAdmina(admin)` v metodi `blokiraj` | `navadenUporabnikNimaDostopa` pade |
| `preveriNiSam(admin, id)` v metodi `izbrisi` | `administratorNeMoreBlokiratiSvojegaRacuna` pade |
| `@Email` v `RegistracijaRequest` | padejo vse 4 izvedbe `neveljavenEmailJeZavrnjen` |

**Napaka, odkrita pri pregledu kode:** v `AdminInicializacija` je račun, ki ga je nekdo prej sam registriral z e-naslovom administratorja, ob zagonu dobil vlogo administratorja, njegove seje pa so ostale veljavne. Registrant je tako z obstoječim žetonom dobil administratorske pravice. Napako smo potrdili s testom na začasni bazi (stara seja je na `/admin/uporabniki` dobila odgovor 200) in jo odpravili v commitu `935b290`: ob dodelitvi vloge se zdaj izbrišejo vse seje tega računa (`sejaDao.izbrisiVseZaUporabnika`). Ta del kode potrebuje bazo, zato zanj ni unit testa.

## 8. Rezultat zagona

Testi so bili zagnani z ukazom `./mvnw test -Dtest=PrihodekControllerTest` (9. 12. 2026):

```
Tests run: 42, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Vseh 42 izvedb testov (22 testnih metod, med njimi parametrizirani) je uspešnih.

Testi za US-01 in US-05 so bili zagnani z ukazom `./mvnw test -Dtest="AdminControllerTest,AdminUporabnikDtoTest,UporabnikRepositoryTest,RegistracijaRequestTest"` (9. 12. 2026):

```
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Vseh 8 izvedb testov (5 testnih metod, ena od njih parametrizirana) je uspešnih.

## Zaključek

Unit testi pokrivajo veljavne in neveljavne vnose, mejne vrednosti zneska in dolžine opisa, pravilen izračun vsote po mesecih in obravnavo napačnega meseca. Med pisanjem testov smo odkrili in odpravili tri napake pri obdelavi zneska in opisa.

Testi za registracijo in upravljanje uporabniških računov preverjajo, da strežnik zavrne nepooblaščena administratorska dejanja in blokiranje ali brisanje lastnega računa, da podatki za administratorja ne vsebujejo gesla ter da sta iskanje uporabnikov in preverjanje e-naslova ob registraciji pravilna.
