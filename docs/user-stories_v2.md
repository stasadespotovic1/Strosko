# 📋 Uporabniške zgodbe – 2. iteracija

Dokument vsebuje uporabniške zgodbe za novo iteracijo projekta, v kateri implementiramo primere uporabe, ki v [prvi iteraciji](user-stories.md) še niso bili implementirani. Vsaka zgodba ustreza primeru uporabe iz [`primeri_uporabe.md`](../primeri_uporabe.md) in razredom iz [razrednega diagrama](../README.md#-razredni-diagram). Vsaka zgodba je vnesena tudi kot GitHub Issue z vsaj dvema sub-issues (nalogama).

| ID | Uporabniška zgodba | Primer uporabe | Odgovoren | Prioriteta | Ocena (SP) | GitHub |
|---|---|---|---|---|---|---|
| US-05 | Upravljanje uporabniških računov (administrator) | PU10 | Staša Despotović | visoka | 5 | [_issue_](https://github.com/stasadespotovic1/Strosko/issues/21) |
| US-06 | Vnos prihodka | PU4 | Nikola Mojsov | visoka | 5 | _issue_ |
| US-07 | _(dopolni)_ | | Lea Bogoevska | | | _issue_ |

<sub>Ocena zahtevnosti je v *story points* (Fibonaccijevo zaporedje 1, 2, 3, 5, 8).</sub>

**Definition of Ready** – z implementacijo začnemo, ko:

- [x] je uporabniška zgodba jasno definirana (oblika *Kot … želim … da …*),
- [x] so sprejemni kriteriji jasni, merljivi in vključujejo scenarij napake,
- [x] ekipa razume namen in kontekst (povezava s PU in razrednim diagramom),
- [x] so zapisane podrobnosti implementacije.

Po implementaciji vsak član preveri, ali funkcionalnost deluje v skladu s sprejemnimi kriteriji svoje zgodbe.

---

## US-05 – Upravljanje uporabniških računov

| ID | Odgovoren | Prioriteta | Ocena | Primer uporabe | GitHub Issue |
|---|---|---|---|---|---|
| US-05 | Staša Despotović ([@stasadespotovic1](https://github.com/stasadespotovic1)) | visoka | 5 SP | [PU10 Upravljanje uporabnikov](../primeri_uporabe.md#pu10--upravljanje-uporabnikov) | _issue_ |

> **Kot** administrator **želim** pregledovati uporabniške račune ter jih blokirati, odblokirati ali izbrisati, **da** lahko ukrepam ob zlorabi aplikacije ali na željo uporabnika, ne da bi pri tem videl njegove finančne podatke.

**Pravila:**
- stran *Uporabniki* je dostopna samo računom z vlogo *administrator*; administrator ima poleg tega vse možnosti registriranega uporabnika (svoj pregled stroškov),
- administrator vidi samo podatke o računu (ime, e-poštni naslov, datum registracije, vloga, stanje) – **nikoli** stroškov, kategorij, budgetov ali opozoril uporabnikov,
- blokiran račun ostane shranjen z vsemi podatki, a se z njim ni mogoče prijaviti; ob blokiranju je uporabnik odjavljen z vseh naprav,
- izbris računa je trajen in izbriše tudi vse podatke uporabnika,
- administrator ne more blokirati ali izbrisati svojega računa,
- **izven obsega:** urejanje podatkov uporabnika, ponastavitev gesla, dodeljevanje vloge administratorja prek aplikacije, vpogled v podatke uporabnika (imitiranje).

### Sprejemni kriteriji

1. **Pregled uporabniških računov**
   - **Given:** administrator je prijavljen; v sistemu sta tudi računa *Ana Novak* (`ana@primer.si`) in *Bor Kos* (`bor@primer.si`), Ana ima vnesene stroške.
   - **When:** v glavi klikne *Uporabniki*.
   - **Then:** sistem prikaže tabelo vseh računov, urejeno po imenu, s stolpci *Ime*, *E-pošta*, *Registriran*, *Vloga* in *Stanje* (*Aktiven*/*Blokiran*); stroški, kategorije in zneski uporabnikov niso prikazani.

2. **Iskanje po imenu ali e-pošti**
   - **Given:** administrator je na strani *Uporabniki*.
   - **When:** v iskalno polje vpiše `ANA`.
   - **Then:** sistem prikaže samo račune, katerih ime ali e-poštni naslov vsebuje »ana« (ne glede na velike in male črke) – med njimi *Ana Novak*, ne pa *Bor Kos*.

3. **Iskanje brez zadetkov** *(neveljaven vnos)*
   - **Given:** noben račun v imenu ali e-pošti ne vsebuje besedila `xyz123`.
   - **When:** administrator vpiše `xyz123`.
   - **Then:** sistem izpiše *»Ni najdenih uporabnikov.«*

4. **Blokiranje računa**
   - **Given:** račun *Bor Kos* je aktiven in Bor je prijavljen na drugem računalniku.
   - **When:** administrator pri računu *Bor Kos* klikne *blokiraj* in potrdi.
   - **Then:** stanje računa se spremeni v *Blokiran*; Bor ob naslednjem dejanju v aplikaciji vidi obrazec *Prijava*, ob poskusu prijave pa sistem izpiše *»Račun je blokiran.«*; njegovi stroški in kategorije ostanejo shranjeni.

5. **Preklic dejanja**
   - **Given:** administrator je pri računu *Bor Kos* kliknil *blokiraj* ali *izbriši*.
   - **When:** v oknu za potrditev izbere *Prekliči*.
   - **Then:** stanje računa se ne spremeni in račun ostane na seznamu.

6. **Odblokiranje računa**
   - **Given:** račun *Bor Kos* je blokiran.
   - **When:** administrator klikne *odblokiraj* in potrdi.
   - **Then:** stanje računa se spremeni v *Aktiven* in Bor se lahko ponovno prijavi s svojim geslom.

7. **Izbris računa**
   - **Given:** račun *Ana Novak* ima kategorije in stroške.
   - **When:** administrator klikne *izbriši* in potrdi opozorilo, da bodo izbrisani tudi vsi podatki uporabnika.
   - **Then:** račun izgine s seznama; ob poskusu prijave z `ana@primer.si` sistem izpiše *»Napačen e-poštni naslov ali geslo.«*; njeni stroški in kategorije ne obstajajo več.

8. **Lastnega računa ni mogoče blokirati ali izbrisati** *(napaka)*
   - **Given:** administrator je na strani *Uporabniki*.
   - **When:** poišče svoj račun ali poskusi svoj račun blokirati ali izbrisati (npr. z neposrednim klicem na strežnik).
   - **Then:** pri lastnem računu sta namesto gumbov prikazana »(vi)«; strežnik dejanje zavrne s sporočilom *»Svojega računa ne morete blokirati ali izbrisati.«*; stanje računa se ne spremeni.

9. **Dostop brez vloge administratorja** *(napaka)*
   - **Given:** prijavljen je navaden uporabnik.
   - **When:** odpre aplikacijo ali neposredno zahteva seznam uporabnikov.
   - **Then:** v glavi ni gumba *Uporabniki*; strežnik zahtevo zavrne s sporočilom *»Do te strani nimate dostopa.«* in ne vrne nobenih podatkov o računih.

10. **Strežnik ni dosegljiv** *(napaka)*
    - **Given:** strežnik ali baza nista dosegljiva.
    - **When:** administrator išče, blokira, odblokira ali izbriše račun.
    - **Then:** sistem izpiše *»Strežnik trenutno ni dosegljiv. Poskusite znova.«*; stanje računov se ne spremeni.

### Podrobnosti implementacije

- **Administratorski račun**
  - Vloga je enum `Vloga` (`UPORABNIK` / `ADMINISTRATOR`) na entiteti `Uporabnik`; razred `Administrator` z razrednega diagrama (generalizacija) je v kodi predstavljen z vlogo, ne z JPA dedovanjem.
  - Registracija vedno ustvari navadnega uporabnika. Administrator se ustvari ob zagonu v `config/AdminInicializacija.java` (`ApplicationRunner`) iz nastavitev `ADMIN_EMAIL`, `ADMIN_GESLO` in `ADMIN_IME` v `backend/.env` (predloga v `backend/.env.example`):
    - če račun s to e-pošto ne obstaja, ga ustvari z vlogo `ADMINISTRATOR` in BCrypt geslom,
    - če obstaja kot navaden uporabnik, mu dodeli vlogo administratorja, nastavi geslo iz `ADMIN_GESLO` in ga odblokira (da si račun, ki ga je kdo prej registriral sam, ne more prilastiti administratorskih pravic s svojim geslom).
- **Backend**
  - `vao/Uporabnik.java`: novo polje `datumRegistracije: LocalDate`, ki ga nastavi `UporabnikController.registracija` (starejši računi ga nimajo → v tabeli »–«).
  - `rest/AdminController.java` (`/api/v1/admin/uporabniki`, prijava obvezna prek `AuthInterceptor`):

    | Metoda | Pot | Opis | Odgovori |
    |---|---|---|---|
    | `GET` | `/admin/uporabniki?iskanje=` | Seznam računov, urejen po imenu; z `iskanje` samo zadetki po imenu ali e-pošti | `200`, `403` |
    | `PUT` | `/admin/uporabniki/{id}/blokiraj` | Blokira račun in izbriše vse njegove seje | `200`, `400`, `403`, `404` |
    | `PUT` | `/admin/uporabniki/{id}/odblokiraj` | Ponovno aktivira račun | `200`, `403`, `404` |
    | `DELETE` | `/admin/uporabniki/{id}` | Trajno izbriše račun in vse podatke | `204`, `400`, `403`, `404` |

    - `preveriAdmina(uporabnik)` vrne `403` »Do te strani nimate dostopa.« za vse, ki nimajo vloge `ADMINISTRATOR`,
    - `preveriNiSam(admin, id)` vrne `400` »Svojega računa ne morete blokirati ali izbrisati.«.
  - `dto/AdminUporabnikDto(id, ime, email, datumRegistracije, vloga, blokiran)` – namerno brez gesla in finančnih podatkov.
  - `dao/UporabnikRepository`: `findAllByOrderByImeAsc()` in `isci(q)` (`LOWER … LIKE … ESCAPE '!'`; `escapeLike` poskrbi, da se `%` in `_` iščeta dobesedno).
  - `dao/SejaRepository.izbrisiVseZaUporabnika(uid)` (`@Modifying @Transactional` JPQL `DELETE`) – odjava z vseh naprav ob blokiranju. Blokiran uporabnik ima tudi brez tega zavrnjen dostop (`AuthInterceptor`) in prijavo (`403 »Račun je blokiran.«`).
  - Izbris računa: `uporabnikDao.delete(u)`; stroški, kategorije, seje in opozorila se izbrišejo v bazi prek obstoječih `@OnDelete(CASCADE)` na `Strosek`, `Kategorija`, `Seja` in `Opozorilo`.
- **Frontend**
  - `types.ts`: tip `AdminUporabnik`; `api.ts`: `getUporabniki(iskanje)`, `blokirajUporabnika(id)`, `odblokirajUporabnika(id)`, `izbrisiUporabnika(id)`.
  - `components/Uporabniki.tsx`: iskalno polje (zamik 300 ms), tabela računov, gumbi *blokiraj*/*odblokiraj*/*izbriši* s potrditvijo (`window.confirm`), »(vi)« pri lastnem računu, prazen rezultat »Ni najdenih uporabnikov.«, ob `403` vrnitev na pregled.
  - `App.tsx`: stanje `stran` (`"pregled"` / `"uporabniki"`); stran *Uporabniki* se prikaže samo administratorju, ob odjavi ali potekli seji se ponastavi na pregled.
  - `components/Pregled.tsx`: gumb *Uporabniki* v glavi samo za administratorja.
- **Povezava s PU10:** koraki 1–7 ter alternativni tokovi 3a, 4a, 4b, 4c in 6a ter obe izjemi so pokriti s kriteriji 1–10.

### Naloge (sub-issues)

| Naloga | Opis | Odgovoren |
|---|---|---|
| US-05-T1 Backend: REST API za upravljanje uporabnikov | `AdminController` (seznam, iskanje, blokiranje, odblokiranje, brisanje), preverjanje vloge in lastnega računa, `AdminUporabnikDto`, iskanje v `UporabnikRepository`, brisanje sej v `SejaRepository`, `datumRegistracije` pri `Uporabnik`. | Staša Despotović |
| US-05-T2 Backend: ustvarjanje administratorja ob zagonu | `AdminInicializacija` (ustvari ali dodeli vlogo iz `ADMIN_EMAIL` / `ADMIN_GESLO`), dopolnitev `backend/.env.example` in navodil v README. | Staša Despotović |
| US-05-T3 Frontend: stran Uporabniki | `Uporabniki.tsx` (iskanje, tabela, potrditve, sporočila), klici v `api.ts`, tip v `types.ts`, gumb v `Pregled.tsx` in preklop strani v `App.tsx`. | Staša Despotović |

### Preverjanje po implementaciji

| Kriterij | Kako preveriti |
|---|---|
| 1, 2, 3 | Prijava kot administrator, odpri *Uporabniki*, išči po delu imena, e-pošte in po besedilu brez zadetkov. |
| 4, 6 | Blokiraj račun, s katerim je nekdo prijavljen (njegov žeton dobi `401`, prijava `403 »Račun je blokiran.«`), nato ga odblokiraj in se prijavi. |
| 5 | Pri *blokiraj* in *izbriši* izberi *Prekliči*. |
| 7 | Izbriši račun s stroškom; prijava s tem računom ne uspe, račun ni več na seznamu. |
| 8 | Pri lastnem računu ni gumbov; neposreden klic `PUT /admin/uporabniki/{lastni id}/blokiraj` vrne `400`. |
| 9 | Kot navaden uporabnik pokliči `GET /admin/uporabniki` → `403`. |
| 10 | Ustavi backend in poskusi blokirati račun. |

---

## US-06 – Vnos prihodka

| ID | Odgovoren | Prioriteta | Ocena | Primer uporabe | GitHub Issue |
|---|---|---|---|---|---|
| US-06 | Nikola Mojsov ([@mojsov](https://github.com/mojsov)) | visoka | 5 SP | [PU4 Vnos prihodka](../primeri_uporabe.md#pu4--vnos-prihodka) | _issue_ |

> **Kot** registriran uporabnik **želim** vnesti prihodek (štipendijo, plačilo študentskega dela, žepnino …) z zneskom, datumom, virom in opisom, **da** imam pregled nad tem, koliko denarja sem prejel v posameznem mesecu.

**Pravila:**
- prihodek ima znesek (> 0), datum, vir (*štipendija*, *študentsko delo*, *žepnina*, *drugo*) in neobvezen opis (največ 255 znakov),
- datum je v obrazcu privzeto današnji,
- uporabnik vidi samo svoje prihodke; ob izbrisu računa se izbrišejo tudi vsi njegovi prihodki,
- stran *Prihodki* prikazuje prihodke izbranega meseca (privzeto tekočega) in njihovo vsoto,
- **izven obsega:** urejanje in brisanje prihodkov ter prikaz prihodkov in preostanka na strani *Pregled* (PU5 – korak 3–4), saj ju PU4 ne vključuje.

### Sprejemni kriteriji

1. **Uspešen vnos prihodka**
   - **Given:** uporabnik je prijavljen in je na strani *Prihodki*; v novembru 2026 še nima prihodkov.
   - **When:** klikne *Dodaj prihodek*, vnese znesek `250,00`, datum `5. 11. 2026`, izbere vir *Štipendija*, vpiše opis `Štipendija za november` in klikne *Dodaj*.
   - **Then:** obrazec se zapre, prihodek se prikaže v seznamu za november 2026 (datum, vir, opis, znesek `250,00 €`), vrstica *Skupni prihodki* pa prikaže `250,00 €`.

2. **Vsota prihodkov v mesecu**
   - **Given:** uporabnik ima v novembru 2026 prihodka `250,00 €` (štipendija) in `120,50 €` (študentsko delo) ter prihodek `80,00 €` v oktobru.
   - **When:** na strani *Prihodki* izbere mesec november 2026.
   - **Then:** sistem prikaže oba novembrska prihodka, najnovejšega prvega, in *Skupni prihodki* `370,50 €`; oktobrski prihodek ni prikazan.

3. **Privzeti datum in neobvezen opis**
   - **Given:** uporabnik je odprl obrazec *Nov prihodek*.
   - **When:** pogleda polje *Datum* in vnese samo znesek `30` ter vir *Žepnina* (opisa ne vpiše).
   - **Then:** v polju *Datum* je današnji datum; po potrditvi je prihodek shranjen z današnjim datumom, v stolpcu *Opis* pa je prikazano »—«.

4. **Znesek je prazen, 0 ali negativen** *(neveljaven vnos)*
   - **Given:** uporabnik je odprl obrazec *Nov prihodek*.
   - **When:** pusti polje *Znesek* prazno ali vnese `0` ali `-10` in klikne *Dodaj*.
   - **Then:** pod poljem se izpiše *»Znesek mora biti večji od 0.«*; prihodek se ne shrani, obrazec ostane odprt z vnesenimi podatki.

5. **Datum manjka** *(neveljaven vnos)*
   - **Given:** uporabnik je odprl obrazec in izbrisal datum.
   - **When:** vnese veljaven znesek in vir ter klikne *Dodaj*.
   - **Then:** pod poljem se izpiše *»Datum je obvezen.«*; prihodek se ne shrani.

6. **Vir ni izbran** *(neveljaven vnos)*
   - **Given:** uporabnik je odprl obrazec in vnesel veljaven znesek in datum.
   - **When:** pusti vir na *– izberi –* in klikne *Dodaj*.
   - **Then:** pod poljem se izpiše *»Izberite vir prihodka.«*; prihodek se ne shrani.

7. **Preklic vnosa**
   - **Given:** uporabnik je v obrazcu vpisal znesek in opis.
   - **When:** klikne *Prekliči*.
   - **Then:** obrazec se zapre in nič se ne shrani; seznam prihodkov in vsota ostaneta nespremenjena.

8. **Strežnik ni dosegljiv** *(napaka)*
   - **Given:** strežnik ali baza nista dosegljiva.
   - **When:** uporabnik izpolni veljaven obrazec in klikne *Dodaj*.
   - **Then:** sistem izpiše *»Prihodka ni bilo mogoče shraniti. Poskusite znova.«*; obrazec ostane odprt z vnesenimi podatki.

9. **Neveljaven zahtevek na strežnik** *(napaka)*
   - **Given:** uporabnik je prijavljen.
   - **When:** neposredno pokliče `POST /prihodki` z zneskom `0`, brez datuma, brez vira ali z neznanim virom (npr. `"vir": "LOTO"`).
   - **Then:** strežnik odgovori `400` s sporočilom *»Znesek mora biti večji od 0.«*, *»Datum je obvezen.«*, *»Vir prihodka je obvezen.«* oziroma *»Neveljavni podatki.«*; nič se ne shrani.

10. **Prihodki so zasebni** 
    - **Given:** *Ana Novak* in *Bor Kos* imata vsak vnesen prihodek v istem mesecu.
    - **When:** Ana odpre stran *Prihodki* ali pokliče `GET /prihodki`.
    - **Then:** vidi in šteje samo svoje prihodke; Borovi niso vključeni v seznam ali vsoto.

11. **Dostop brez prijave ali s potekle seje** *(napaka)*
    - **Given:** uporabnik ni prijavljen ali je njegova seja potekla.
    - **When:** pokliče `GET /prihodki` ali `POST /prihodki`, oziroma v aplikaciji shrani prihodek s potekle seje.
    - **Then:** strežnik odgovori `401`; aplikacija uporabnika preusmeri na prijavo; nič se ne shrani.

### Podrobnosti implementacije

- **Razredni diagram:** razreda `Prihodek` in `VirPrihodka`. `Transakcija` (nadrazred) je tako kot pri `Strosek` v kodi izpuščena – brez JPA dedovanja.
- **Backend** (`si.um.feri.backend`)
  - `vao/VirPrihodka.java`: enum `STIPENDIJA`, `STUDENTSKO_DELO`, `ZEPNINA`, `DRUGO`.
  - `vao/Prihodek.java`: entiteta (`id`, `znesek`, `datum`, `vir`, `opis`, `uporabnik`); `uporabnik` je `@JsonIgnore` in `@OnDelete(CASCADE)`, zato se prihodki izbrišejo skupaj z računom (PU10).
  - `dao/PrihodekRepository.java`: `findByUporabnikIdAndDatumBetweenOrderByDatumDescIdDesc(uid, od, do)`.
  - `dto/PrihodkiDto(mesec, skupaj, prihodki)`.
  - `rest/PrihodekController.java` (`/api/v1/prihodki`, prijava obvezna prek `AuthInterceptor`):

    | Metoda | Pot | Opis | Odgovori |
    |---|---|---|---|
    | `POST` | `/prihodki` | Shrani nov prihodek prijavljenega uporabnika | `201`, `400`, `401` |
    | `GET` | `/prihodki?mesec=LLLL-MM` | Prihodki v mesecu (privzeto tekoči), najnovejši prvi, in njihova vsota | `200`, `400`, `401` |

    - `preveriVnos` zavrne znesek ≤ 0 (tudi `NaN`), manjkajoč datum ali vir in opis, daljši od 255 znakov (`400`),
    - znesek se pred shranjevanjem zaokroži na dve decimalki, opis pa se obreže (`trim`); `id` in lastnik se vedno nastavita na strežniku,
    - vsota meseca je zaokrožena na dve decimalki.
  - `rest/NapakaHandler.java`: nov handler za `HttpMessageNotReadableException` (neznan vir, datum v napačni obliki) → `400 »Neveljavni podatki.«` v obliki `{ message }`.
- **Frontend** (`frontend/src`)
  - `types.ts`: `VirPrihodka`, `Prihodek`, `PrihodekInput`, `PrihodkiOdgovor`; `api.ts`: `getPrihodki(mesec)`, `createPrihodek(p)`; `format.ts`: `VIRI_PRIHODKA`, `nazivVira`.
  - `components/PrihodekForm.tsx`: obrazec (datum privzeto danes, vir, opis, znesek) z odjemalsko validacijo po kriterijih 4–6; obrazec ob napaki shranjevanja ohrani vnos.
  - `components/Prihodki.tsx`: stran z gumbom *Dodaj prihodek*, izbiro meseca, seznamom in vrstico *Skupni prihodki*; ob nedosegljivem strežniku izpiše sporočilo iz PU4.
  - `App.tsx`: stran `prihodki`; `components/Pregled.tsx`: gumb *Prihodki* v glavi.
- **Testi:** `PrihodekControllerTest` (preverjanje vnosa, meja dolžine opisa, zaokroževanje vsote).
- **Povezava s PU4:** koraki 1–5 in 6 (skupni prihodki meseca na strani *Prihodki*), tokova 3a, 4a in 4b ter obe izjemi so pokriti s kriteriji 1–8 in 11; prikaz v *Pregledu* ostaja za PU5.

### Naloge (sub-issues)

| Naloga | Opis | Odgovoren |
|---|---|---|
| US-06-T1 Backend: entiteta in REST API za prihodke | `VirPrihodka`, `Prihodek`, `PrihodekRepository`, `PrihodkiDto`, `PrihodekController` (`POST`, `GET` po mesecih), validacija vnosa, handler za neberljiv JSON v `NapakaHandler`. | Nikola Mojsov |
| US-06-T2 Frontend: stran Prihodki z obrazcem | `PrihodekForm.tsx`, `Prihodki.tsx`, tipi, klici v `api.ts`, `format.ts`, gumb v `Pregled.tsx` in stran v `App.tsx`. | Nikola Mojsov |
| US-06-T3 Testi in dokumentacija | `PrihodekControllerTest`, dopolnitev README (tabela API-ja, status PU4), `primeri_uporabe.md` in tega dokumenta. | Nikola Mojsov |

### Preverjanje po implementaciji

| Kriterij | Kako preveriti |
|---|---|
| 1, 2, 3 | Prijava, *Prihodki* → *Dodaj prihodek*; dodaj prihodke v dveh mesecih in preveri seznam, vsoto in izbiro meseca. |
| 4, 5, 6 | Pusti znesek prazen / `0` / `-10`, izbriši datum, ne izberi vira – pri vsakem se pokaže sporočilo in nič se ne shrani. |
| 7 | Vpiši podatke in klikni *Prekliči*. |
| 8 | Ustavi backend in poskusi shraniti veljaven prihodek; vnos ostane v obrazcu. |
| 9 | `POST /api/v1/prihodki` (npr. v Swaggerju ali Postmanu) z zneskom 0, brez datuma, brez vira in z virom `LOTO`. |
| 10 | Prijavi se z dvema računoma in primerjaj seznama. |
| 11 | Klic `GET /api/v1/prihodki` brez žetona → `401`. |
| testi | `cd backend && ./mvnw test` |
