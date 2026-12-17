# 🏃 Scrum – Statistične analize porabe (US-08)

Dokument opisuje uporabniško zgodbo, ki smo jo izbrali za Scrum vajo, in sicer zgodbo št. 4 s seznama za aplikacijo za spremljanje stroškov. Zgodba razširi obstoječi [PU5 Pregled porabe](../primeri_uporabe.md#pu5--pregled-porabe), ki prikazuje en mesec in primerjavo s prejšnjim, na poljubno časovno obdobje in primerjavo poljubnih mesecev.

| | |
|---|---|
| **Agilna tabla (GitHub Project)** | [@stasadespotovic1's SCRUM 1](https://github.com/users/stasadespotovic1/projects/2/views/1) |
| **Zgodba (GitHub Issue)** | [#38 US-08 – Statistične analize porabe](https://github.com/stasadespotovic1/Strosko/issues/38) |
| **Sprint** | 12. 12. 2026 – 17. 12. 2026 (do naslednjih vaj) |
| **Ekipa** | Staša Despotović ([@stasadespotovic1](https://github.com/stasadespotovic1)), Nikola Mojsov ([@mojsov](https://github.com/mojsov)), Lea Bogoevska ([@leabogoevska26](https://github.com/leabogoevska26)) |

---

## 1. Uporabniška zgodba

| ID | Prioriteta | Ocena (ure) | Povezan primer uporabe |
|---|---|---|---|
| US-08 | visoka | 23 | PU5 Pregled porabe |

Izvirno besedilo iz navodil:

> Kot uporabnik želim pregledovati statistične analize svoje porabe za različna časovna obdobja ter primerjati porabo med kategorijami in meseci, da lahko prepoznam svoje finančne navade.

Dopolnjena zgodba:

> **Kot** registriran uporabnik **želim** za izbrano obdobje videti porabo po mesecih in po kategorijah ter primerjati porabo dveh mesecev po kategorijah, **da** lahko prepoznam, za kaj in kdaj porabim največ, in temu prilagodim svoje navade.

**Pravila:**
- obdobje se izbere z začetnim in končnim mesecem (oba sta vključena); privzeto je izbranih zadnjih 6 mesecev, vključno s tekočim,
- hitre izbire: *Zadnji 3 meseci*, *Zadnjih 6 mesecev*, *Zadnjih 12 mesecev*, *Letos* (od januarja do tekočega meseca),
- obdobje je dolgo največ 24 mesecev,
- statistika upošteva vse stroške uporabnika v obdobju, tudi samodejno vnesene (PU8); stroški brez kategorije so prikazani kot *Brez kategorije*,
- mesec brez stroškov je v statistiki prikazan z `0,00 €` in se šteje v povprečje,
- kategorije brez porabe v obdobju niso prikazane,
- zneski so zaokroženi na dve decimalki, deleži in odstotki na eno (enako kot v PU5),
- uporabnik vidi samo svoje stroške,
- **izven obsega:** prihodki in prihranki v statistiki, izvoz (PDF, CSV), tedenska in dnevna statistika, napoved porabe.

**Predpostavke in odvisnosti:**
- *poraba* je vsota zneskov stroškov; prihodki niso vključeni,
- strošek spada v mesec svojega datuma, ne v mesec, ko je bil vnesen,
- vsi zneski so v evrih, pretvorbe valut ni,
- privzeto obdobje in hitre izbire se določijo po datumu v brskalniku; če `od` in `do` nista podana, strežnik uporabi zadnjih 6 mesecev po svojem datumu,
- zgodba je odvisna od obstoječe prijave, vnosa stroškov in kategorij ter samodejnih stroškov (PU8); pravila zaokroževanja prevzame iz PU5.

---

## 2. Sprejemni kriteriji

Kriteriji 1–4 uporabljajo te testne podatke uporabnice *Ana Novak*:

| Mesec | Hrana | Prevoz | Zabava | Brez kategorije | Skupaj |
|---|---|---|---|---|---|
| oktober 2026 | 200,00 € | 50,00 € | – | – | 250,00 € |
| november 2026 | 180,00 € | 40,00 € | 60,00 € | – | 280,00 € |
| december 2026 | 220,00 € | – | 30,00 € | 10,00 € | 260,00 € |

1. **Poraba po mesecih**
   - **Given:** Ana je prijavljena in ima zgornje stroške.
   - **When:** na strani *Statistika* izbere obdobje od 2026-10 do 2026-12.
   - **Then:** sistem za vsak mesec prikaže stolpec in znesek (oktober `250,00 €`, november `280,00 €`, december `260,00 €`) ter povzetek: *Skupaj* `790,00 €`, *Povprečje na mesec* `263,33 €`, *Največ* november (`280,00 €`), *Najmanj* oktober (`250,00 €`).

2. **Mesec brez stroškov**
   - **Given:** Ana v septembru 2026 nima stroškov.
   - **When:** izbere obdobje od 2026-09 do 2026-12.
   - **Then:** september je prikazan z `0,00 €` (ni izpuščen), *Povprečje na mesec* pa je `197,50 €` (790,00 € / 4 mesece).

3. **Poraba po kategorijah**
   - **Given:** Ana ima zgornje stroške in kategorijo *Šport* brez stroškov.
   - **When:** izbere obdobje od 2026-10 do 2026-12.
   - **Then:** tabela kategorij je urejena po znesku padajoče (pri enakem znesku po abecedi, *Brez kategorije* je vedno zadnja):
     - *Hrana* `600,00 €` (75,9 %, povprečje `200,00 €`/mesec),
     - *Prevoz* `90,00 €` (11,4 %),
     - *Zabava* `90,00 €` (11,4 %),
     - *Brez kategorije* `10,00 €` (1,3 %).

     *Šport* ni prikazan.

4. **Primerjava dveh mesecev**
   - **Given:** Ana ima zgornje stroške.
   - **When:** v razdelku *Primerjava mesecev* izbere mesec A november 2026 in mesec B december 2026.
   - **Then:** sistem za vsako kategorijo prikaže znesek v obeh mesecih in razliko:
     - *Hrana* `180,00 €` → `220,00 €` (`+40,00 €`, +22,2 %),
     - *Prevoz* `40,00 €` → `0,00 €` (`−40,00 €`, −100,0 %),
     - *Zabava* `60,00 €` → `30,00 €` (`−30,00 €`, −50,0 %),
     - *Brez kategorije* `0,00 €` → `10,00 €` (`+10,00 €`, »nova poraba«),
     - *Skupaj* `280,00 €` → `260,00 €` (`−20,00 €`, −7,1 %).

     Povečanja so označena rdeče.

5. **Privzeto obdobje in hitra izbira**
   - **Given:** današnji datum je 16. 12. 2026.
   - **When:** uporabnik odpre stran *Statistika*, nato klikne *Zadnji 3 meseci*.
   - **Then:** ob odprtju je izbrano obdobje od 2026-07 do 2026-12; po kliku se obdobje nastavi na od 2026-10 do 2026-12 in statistika se osveži.

6. **V obdobju ni stroškov**
   - **Given:** Ana v letu 2025 nima stroškov.
   - **When:** izbere obdobje od 2025-01 do 2025-06.
   - **Then:** sistem izpiše *»V izbranem obdobju ni stroškov.«*; graf in tabela nista prikazana.

7. **Neveljavno obdobje** *(napaka)*
   - **Given:** uporabnik je na strani *Statistika*.
   - **7a – When:** izbere začetni mesec 2026-12 in končni mesec 2026-10. **Then:** sistem izpiše *»Začetni mesec ne sme biti po končnem.«*; statistika se ne prikaže.
   - **7b – When:** izbere obdobje od 2024-01 do 2026-12 (36 mesecev). **Then:** sistem izpiše *»Obdobje je lahko dolgo največ 24 mesecev.«*; statistika se ne prikaže. Obdobje od 2025-01 do 2026-12 (točno 24 mesecev) je veljavno in se prikaže.
   - **7c – When:** neposredno pokliče `GET /statistika?od=2026-13`. **Then:** strežnik odgovori `400` *»Mesec mora biti v obliki LLLL-MM, npr. 2026-11.«*

8. **Statistika je zasebna**
   - **Given:** *Ana Novak* in *Bor Kos* imata vsak stroške v istem obdobju.
   - **When:** Ana odpre *Statistika* ali pokliče `GET /statistika`.
   - **Then:** zneski vključujejo samo Anine stroške in kategorije; Borovi niso vključeni.

9. **Strežnik ni dosegljiv** *(napaka)*
   - **Given:** strežnik ali baza nista dosegljiva.
   - **When:** uporabnik odpre *Statistika* ali spremeni obdobje.
   - **Then:** sistem izpiše *»Statistike ni bilo mogoče naložiti. Poskusite znova.«*; prejšnji podatki niso prikazani.

10. **Dostop brez prijave** *(napaka)*
    - **Given:** uporabnik ni prijavljen ali je njegova seja potekla.
    - **When:** pokliče `GET /statistika` ali `GET /statistika/primerjava`.
    - **Then:** strežnik odgovori `401`; aplikacija uporabnika preusmeri na prijavo.

---

## 3. Ocena specifikacije po okvirju EPIC

Lestvica: 1 – sploh se ne strinjam, 2 – ne strinjam se, 3 – niti se strinjam niti se ne strinjam, 4 – strinjam se, 5 – popolnoma se strinjam.

Izbrali smo dimenziji **E – Expressive** in **P – Precise**, ker ocenjujeta vsebino same zgodbe in sprejemnih kriterijev (jasnost, merljivost, popolnost). Dimenziji I in C se bolj nanašata na zgradbo celotne dokumentacije projekta.

Ocenili smo vse kriterije obeh dimenzij, in sicer na prvi različici specifikacije (razdelka 1 in 2 pred popravki). Kaj smo zaradi ocene popravili, je opisano v razdelku 3.3.

### 3.1 E – Expressive

| Kriterij | Ocena (1–5) | Utemeljitev |
|---|:-:|---|
| **E1 Unambiguous** | | |
| E1.1 Explicit Clarification-Seeking | 3 | Nejasnosti izvirne zgodbe (kaj je »različno časovno obdobje«, katere mesece primerjamo) smo razrešili s pravili, ni pa bilo zapisano, kaj smo predpostavili sami. |
| E1.2 Quantified / Measurable Requirements | 5 | Obdobje (privzeto 6, največ 24 mesecev), zaokroževanje in pričakovani zneski v kriterijih 1–4 so podani s številkami. |
| E1.3 Bounded Vocabulary & Enumerated Definitions | 4 | Hitre izbire, sporočila o napakah in oblika `LLLL-MM` so našteti dobesedno. Pojem »poraba« ni bil definiran; da ne vključuje prihodkov, je bilo razvidno le iz seznama »izven obsega«. |
| E1.4 Normative & Structural Consistency | 4 | Vsi kriteriji imajo obliko Given/When/Then. Pravila pa mešajo opisne in normativne izraze (»je prikazan«, »se šteje«). |
| E1.5 Explicit Scope & Verification Boundaries | 5 | Kaj je izven obsega, je našteto; razdelek 7 za vsak kriterij pove, kako ga preverimo. |
| **E2 Singular** | | |
| E2.1 Atomic Functional & Behavioral Statements | 3 | Večina kriterijev preverja eno obnašanje, kriterij 7 pa je v enem When/Then združeval tri različne napake. |
| E2.2 Singular Architecture & Design Facts | 4 | Vsaka odločitev v razdelku 6 je zapisana enkrat in z razlogom (graf brez knjižnice, združevanje v Javi). Pravila zaokroževanja se ponovijo v razdelkih 1 in 6. |
| E2.3 Isolated Risk, Assumption, Edge-Case & Constraint Entries | 3 | Robni primeri imajo svoje kriterije (2, 6, 7, 9), predpostavke pa so bile razpršene po pravilih in podrobnostih implementacije. |
| E2.4 Singular Definitional, Scenario & Relational Statements | 4 | Testni podatki so definirani enkrat in uporabljeni v kriterijih 1–4, vsak scenarij ima svoj kriterij. Kriterij 1 pa hkrati preverja graf in povzetek. |
| E2.5 Singular Security & Privacy Properties | 5 | Zasebnost (kriterij 8) in dostop brez prijave (kriterij 10) sta ločena kriterija, vsak z enim preverljivim izidom. |
| **E3 Verifiable** | | |
| E3.1 Verification Criteria & Measurable Outcomes | 5 | Vsak kriterij ima konkreten izid: znesek, odstotek, besedilo sporočila ali HTTP kodo. |
| E3.2 Verification Scenarios & Validation Methods | 4 | Ročno preverjanje je opisano v razdelku 7, enotni testi v razdelku 6. Ni pa označeno, kateri kriteriji so pokriti z avtomatskimi testi. |
| E3.3 Comprehensive Verification Coverage | 4 | Pokriti so osnovni scenariji, robni primeri in napake. Manjkal je mejni primer, da je obdobje s točno 24 meseci še veljavno. |
| E3.4 Verification Completion & Readiness | 4 | *Definition of Done* določa, kdaj je naloga končana, ni pa sledenja, kateri kriteriji so že preverjeni. |
| **Povprečje** | **4,1** | E1: 4,2 · E2: 3,8 · E3: 4,3 |

### 3.2 P – Precise

| Kriterij | Ocena (1–5) | Utemeljitev |
|---|:-:|---|
| **P1 Dependency Control** | | |
| P1.1 Declared Assumptions & Dependencies | 3 | Odvisnost od PU5, PU8 in obstoječih entitet je omenjena. Predpostavke (v kateri mesec spada strošek, valuta, po katerem datumu se določi tekoči mesec) pa niso bile zapisane. |
| P1.2 Explicit Constraint & Scope Boundaries | 5 | Omejitve (največ 24 mesecev, oblika meseca, samo lastni stroški) in kaj je izven obsega so izrecno našteti. |
| P1.3 Requirement/Task-Level Dependency & Risk Traceability | 2 | Naloge niso imele zapisanih odvisnosti (frontend potrebuje API iz T1 in T2), tveganja niso navedena. |
| P1.4 Dependency Verification & Failure-Mode Handling | 4 | Obnašanje ob nedosegljivem strežniku (kriterij 9) in poteku seje (kriterij 10) je določeno. Ni določeno, kaj uporabnik vidi med nalaganjem. |
| **P2 Complete** | | |
| P2.1 Functional and User Requirement Coverage | 5 | Vsi deli izvirne zgodbe (različna obdobja, primerjava med kategorijami, primerjava med meseci) so pokriti s pravili in kriteriji 1–5. |
| P2.2 Exceptional Behavior & Scope Definition | 5 | Prazno obdobje, neveljavno obdobje, nedosegljiv strežnik in dostop brez prijave imajo kriterije z natančnim sporočilom. |
| P2.3 Technical, Operational & Quality Constraints | 2 | Tehnični okvir je določen (obstoječe entitete, brez nove knjižnice, testi z Mockito), nefunkcijske zahteve (odzivni čas, prikaz na telefonu) pa ne. |
| P2.4 Dependency & Delivery Planning | 3 | Naloge so ocenjene in dodeljene, manjkala sta vrstni red izvedbe in datum konca sprinta. |
| P2.5 Specification Completeness Management | 3 | Kaj je izven obsega, je zapisano. Specifikacija nima zgodovine sprememb, te so razvidne le iz Gita. |
| **Povprečje** | **3,6** | P1: 3,5 · P2: 3,6 |

### 3.3 Ugotovitve

Specifikacija je močna pri merljivosti in preverljivosti (E1.2, E3.1, P2.2): kriteriji imajo konkretne testne podatke in pričakovane zneske, zato jih lahko preverimo brez dodatnih vprašanj. Šibkejša je pri predpostavkah in odvisnostih (E1.1, E2.3, P1.1, P1.3) ter pri nefunkcijskih zahtevah (P2.3). Dimenzija P (3,6) je dobila nižjo oceno kot E (4,1), ker zgodba dobro opiše, *kaj* sistem naredi, manj pa, *od česa* je odvisna.

Zaradi ocene smo v specifikaciji popravili:
- **Predpostavke in odvisnosti** (E1.1, E1.3, E2.3, P1.1): v razdelek 1 smo dodali seznam, ki definira porabo, mesec stroška, valuto in privzeto obdobje.
- **Kriterij 7** (E2.1, E3.3): razdeljen je na 7a–7c, vsak z eno napako; dodan je mejni primer obdobja s točno 24 meseci.
- **Odvisnosti nalog** (P1.3, P2.4): tabela v razdelku 5 ima stolpec *Odvisna od*.

Nismo popravili:
- **Nefunkcijske zahteve** (P2.3): v tem sprintu jih ne bi merili, zato jih ne zapisujemo kot sprejemne kriterije.
- **Zgodovina sprememb** (P2.5): spremembe dokumenta sledimo v Gitu.

---

## 4. Ocena zahtevnosti (planning poker)

- **Enota:** ure (idealne ure dela enega člana brez prekinitev). Ure smo izbrali namesto story pointov, ker je to naš prvi sprint in še nimamo izmerjene hitrosti ekipe (*velocity*), s katero bi točke pretvorili v čas. Sprint traja samo do naslednjih vaj, zato moramo neposredno videti, ali naloge ujamemo v čas, ki ga ima vsak član na voljo.
- **Karte:** as (1 ura), 2, 3, 5 in 8 ur ter kralj (K = več kot 8 ur, nalogo je treba razdeliti).
- **Referenčna naloga:** US-08-T6 Dokumentacija = 2 uri. Ocenili smo jo prvo in z njo nato primerjali ostale naloge, ker smo podobno dokumentacijo (README, primeri uporabe) že pisali in vsi vemo, koliko časa vzame.
- **Ocena vključuje** implementacijo in ročno preverjanje sprejemnih kriterijev naloge.
- **Datum ocenjevanja:** 13. 12. 2026
- **Udeleženci:** Staša, Nikola, Lea
- **Orodje:** [Planning Poker Online](https://planningpokeronline.com) (soba *SCRUM*)

**Postopek:** vsak član izbere karto, nato vsi karte razkrijejo hkrati. Če vsi pokažejo isto karto, je naloga ocenjena. Če soglasja ni, člana z najnižjo in najvišjo oceno utemeljita svojo izbiro, sledita pogovor in ponovno glasovanje.

![Planning poker v orodju Planning Poker Online](image.png)

<sub>1. krog glasovanja za US-08-T6 Dokumentacija v orodju Planning Poker Online: Staša 3, Nikola 2, Lea 2. Največ glasov je dobila karta 2, povprečje je 2,3.</sub>

| Naloga | 1. krog (S / N / L) | 2. krog (S / N / L) | 3. krog (S / N / L) | Končna ocena | Utemeljitev / razlog za razlike |
|---|---|---|---|---|---|
| US-08-T1 Backend: statistika za obdobje | 3 / 3 / 5 | 5 / 3 / 5 | 5 / 5 / 5 | **5 h** | Staša in Nikola sta v 1. krogu ocenila 3 ure, ker poizvedba `findByUporabnikIdAndDatumBetween` že obstaja, zaokroževanje in delež pa prevzamemo iz `PregledController`. Lea je opozorila na delo, ki ga PU5 nima: zapolnjevanje mesecev brez stroškov z `0` (kriterij 2), *Brez kategorije* s posebnim vrstnim redom (kriterij 3), tri nove DTO-je in validacijo obdobja (7a–7c). Staša se je strinjala v 2. krogu. Nikola je ostal pri 3 urah, ker je mislil, da validacijo prevzamemo iz `preberiMesec`. V 3. krogu se je strinjal, ko smo ugotovili, da PU5 bere en sam mesec, zato preverjanja vrstnega reda in dolžine obdobja (največ 24 mesecev) ni in ga je treba napisati na novo. |
| US-08-T2 Backend: primerjava dveh mesecev | 3 / 3 / 5 | 3 / 3 / 3 | — | **3 h** | Lea je v 1. krogu ocenila 5 ur zaradi odstotne razlike, primera `A = 0` in kategorij, ki imajo porabo samo v enem mesecu (npr. *Prevoz* samo v novembru). Po pogovoru smo se strinjali, da gre za združitev dveh seznamov po kategoriji in en pogoj, ki pri `A = 0` vrne `null`. Prikaz »nova poraba« je del T4, oba meseca pa se prebereta z obstoječo poizvedbo. Soglasje v 2. krogu. |
| US-08-T3 Frontend: stran Statistika | 3 / 5 / 5 | 5 / 5 / 5 | — | **5 h** | Staša je ocenila 3 ure, ker stran sledi obstoječim vzorcem: nova stran v `App.tsx` kot `"prihodki"`, nalaganje in napake kot v `PregledPorabe.tsx`, zneski s `formatZnesek`. Nikola in Lea sta poudarila, da moramo graf narediti sami brez knjižnice (stolpci iz `div`-ov in stili `.stat-*`), da hitre izbire računajo mesece čez prelom leta in da so potrebni odjemalska validacija (7a, 7b) ter stanji za prazno obdobje (6) in napako (9). Soglasje v 2. krogu. |
| US-08-T4 Frontend: primerjava mesecev | 5 / 5 / 5 | — | — | **5 h** | Soglasje že v 1. krogu. Vsi so ocenili več kot za T2, ker frontend prikaže predznak in odstotek razlike, barvno označi povečanja, prikaže »nova poraba« pri `A = 0`, preveri, da sta izbrana oba meseca, in komponento vključi v stran iz T3. |
| US-08-T5 Enotni testi | 3 / 3 / 3 | — | — | **3 h** | Soglasje že v 1. krogu. Testi uporabljajo Mockito enako kot `PrihodekControllerTest`, zato postavitev testa prevzamemo, pričakovane vrednosti pa so že izračunane v kriterijih 1–4. |
| US-08-T6 Dokumentacija | 3 / 2 / 2 | 2 / 2 / 2 | — | **2 h** | Staša je v 1. krogu ocenila 3 ure, ker je odgovorna za nalogo in je upoštevala, da je treba po implementaciji ta dokument dopolniti s povezavami in preveriti, da se tabela API-ja v README ujema s končnimi potmi. Nikola in Lea sta ocenila 2 uri, ker sta specifikacija in ocena EPIC napisani že pri načrtovanju sprinta, tabela API-ja v README ima le dve vrstici, posodobitev PU5 je kratka in naloga ne vključuje kode. Soglasje v 2. krogu. Naloga je nato služila kot referenca za ostale ocene (slika zgoraj). |
| **Skupaj** | | | | **23 h** | Staša 7 h (T1, T6), Nikola 8 h (T2, T4), Lea 8 h (T3, T5). |

---

## 5. GitHub Issues

Vsaka naloga je sub-issue zgodbe [#38](https://github.com/stasadespotovic1/Strosko/issues/38) in je na [agilni tabli](https://github.com/users/stasadespotovic1/projects/2/views/1).

| Issue | Naloga | Opis | Odvisna od | Odgovoren | Ocena (ure) |
|---|---|---|---|---|---|
| [#39](https://github.com/stasadespotovic1/Strosko/issues/39) | US-08-T1 Backend: statistika za obdobje | `StatistikaController` `GET /statistika`, DTO-ji, validacija obdobja, poraba po mesecih in kategorijah | – | Staša Despotović | 5 |
| [#40](https://github.com/stasadespotovic1/Strosko/issues/40) | US-08-T2 Backend: primerjava dveh mesecev | `GET /statistika/primerjava`, razlika v € in %, DTO-ji | – | Nikola Mojsov | 3 |
| [#41](https://github.com/stasadespotovic1/Strosko/issues/41) | US-08-T3 Frontend: stran Statistika | `Statistika.tsx`: izbira obdobja, hitre izbire, graf po mesecih, povzetek, tabela kategorij; gumb v glavi | T1 | Lea Bogoevska | 5 |
| [#42](https://github.com/stasadespotovic1/Strosko/issues/42) | US-08-T4 Frontend: primerjava mesecev | `PrimerjavaMesecev.tsx`: izbira dveh mesecev, tabela z razlikami in barvnim označevanjem | T2, T3 | Nikola Mojsov | 5 |
| [#43](https://github.com/stasadespotovic1/Strosko/issues/43) | US-08-T5 Enotni testi | `StatistikaControllerTest`: statistika za obdobje in primerjava mesecev (izračuni, robni primeri, validacija, zasebnost) | T1, T2 | Lea Bogoevska | 3 |
| [#44](https://github.com/stasadespotovic1/Strosko/issues/44) | US-08-T6 Dokumentacija | ta dokument, tabela API-ja v README, posodobitev PU5 v `primeri_uporabe.md` | T1–T4 | Staša Despotović | 2 |

<sub>Razdelitev nalog je predlog in jo ekipa lahko spremeni.</sub>

**Agilna tabla:** stolpci *To Do* → *In Progress* → *Done*. Kartico premakne odgovorni član, in sicer v *In Progress*, ko začne delati, ter v *Done*, ko je PR združen v `main` in issue zaprt.

**Definition of Done:**
- koda je v `main` prek PR, ki se sklicuje na issue (`Closes #N`),
- `./mvnw test` uspe in `npm run build` se izvede brez napak,
- sprejemni kriteriji naloge so ročno preverjeni (razdelek 7),
- issue je zaprt in kartica je v stolpcu *Done*.

---

## 6. Podrobnosti implementacije

Zgodba ne potrebuje nove entitete, ker uporablja obstoječi `Strosek` in `Kategorija`.

- **Backend** (`si.um.feri.backend`)
  - `dto/StatistikaDto(od, doMeseca, skupaj, povprecjeNaMesec, meseci, kategorije)`. Ker je `do` v Javi rezervirana beseda, se polje v Javi imenuje `doMeseca`, v JSON pa z `@JsonProperty("do")` ostane `do`.
    - `dto/MesecStatistike(mesec, skupaj)`,
    - `dto/KategorijaStatistike(kategorijaId, naziv, skupaj, delez, povprecjeNaMesec)`; `kategorijaId` je `null` pri *Brez kategorije*.
  - `dto/PrimerjavaMesecevDto(mesecA, mesecB, skupajA, skupajB, razlika, razlikaOdstotek, postavke)`:
    - `dto/PostavkaPrimerjave(kategorijaId, naziv, znesekA, znesekB, razlika, razlikaOdstotek)`; `razlikaOdstotek` je tipa `Double`, da je lahko `null`.
  - `rest/StatistikaController` (`/api/v1/statistika`). Prijavo že preverja `AuthInterceptor`, ki pokriva vse poti (`config/WebConfig.java`), zato sprememba konfiguracije ni potrebna:

    | Metoda | Pot | Opis | Odgovori |
    |---|---|---|---|
    | `GET` | `/statistika?od=LLLL-MM&do=LLLL-MM` | Poraba po mesecih in po kategorijah v obdobju, skupaj in povprečje na mesec | `200`, `400`, `401` |
    | `GET` | `/statistika/primerjava?mesecA=LLLL-MM&mesecB=LLLL-MM` | Poraba po kategorijah v dveh mesecih in razlika | `200`, `400`, `401` |

    - Če `do` ni podan, je to tekoči mesec. Če `od` ni podan, se uporabi 6 mesecev, ki se končajo z `do`. Brez parametrov je torej to zadnjih 6 mesecev, vključno s tekočim.
    - Stroški se preberejo z obstoječo poizvedbo `StrosekRepository.findByUporabnikIdAndDatumBetween`: pri statistiki enkrat za celo obdobje (`od.atDay(1)` do `do.atEndOfMonth()`), pri primerjavi enkrat za vsak mesec. Združevanje po mesecih (`YearMonth.from(datum)`) in kategorijah poteka v Javi, zato v poizvedbah niso potrebne datumske funkcije, odvisne od baze. Meseci brez stroškov se zapolnijo z `0`.
    - Povprečje na mesec je vsota, deljena s številom mesecev v obdobju (tudi pri vsaki kategoriji).
    - Vrstni red kategorij:
      - statistika (`VRSTNI_RED_KATEGORIJ`): po znesku padajoče, pri enakem znesku po slovenski abecedi (`Collator` za `sl`, da je *Š* za *S* in ne za *Z*), *Brez kategorije* je vedno zadnja,
      - primerjava (`VRSTNI_RED_PRIMERJAVE`): po abecedi, *Brez kategorije* je vedno zadnja.
    - Branje meseca, zaokroževanje in delež delujejo enako kot v `PregledController`. Metode `izracunaj`, `preveriObdobje`, `primerjaj`, `odstotekRazlike`, `zaokrozi` in `delez` so statične, zato jih testi kličejo neposredno.
    - Validacija (`400` z berljivim sporočilom; baza se pri napaki ne pokliče):
      - mesec v napačni obliki (*»Mesec mora biti v obliki LLLL-MM, npr. 2026-11.«*),
      - `od` po `do` (*»Začetni mesec ne sme biti po končnem.«*),
      - obdobje daljše od 24 mesecev (*»Obdobje je lahko dolgo največ 24 mesecev.«*),
      - pri primerjavi manjka eden od mesecev (*»Izberite oba meseca.«*).
    - `razlikaOdstotek = (B − A) / A × 100`, zaokroženo na eno decimalko. Če je `A = 0`, je vrednost `null`; to velja za vsako kategorijo in za skupni znesek.
- **Frontend** (`frontend/src`)
  - `types.ts`: `StatistikaOdgovor`, `MesecStatistike`, `KategorijaStatistike`, `PrimerjavaMesecev`, `PostavkaPrimerjave`. Tip za statistiko se imenuje `StatistikaOdgovor`, ker je `Statistika` ime komponente.
  - `api.ts`: `getStatistika(od, doMeseca)`, `getPrimerjavaMesecev(mesecA, mesecB)`.
  - `components/Statistika.tsx`:
    - dva `<input type="month">` (od, do), privzeto zadnjih 6 mesecev, in hitre izbire *Zadnji 3 meseci*, *Zadnjih 6 mesecev*, *Zadnjih 12 mesecev*, *Letos*,
    - odjemalska validacija: kriterija 7a in 7b ter *»Izberite začetni in končni mesec.«*, če je polje prazno,
    - povzetek (skupaj, povprečje, največ, najmanj), stolpični graf po mesecih in tabela kategorij z deležem in povprečjem,
    - med nalaganjem *»Nalaganje …«*; ob napaki sporočilo iz kriterija 9 in gumb *Poskusi znova*, prejšnji podatki se počistijo,
    - prikaže samo podatke, katerih `od` in `do` se ujemata s trenutno izbiro, zato pri hitrem menjavanju obdobja ne prikaže starih številk.
  - `components/PrimerjavaMesecev.tsx`, vključena na dnu strani *Statistika*:
    - privzeto je mesec A prejšnji, mesec B pa tekoči mesec; če eden manjka, *»Izberite oba meseca.«*,
    - tabela s stolpci za oba meseca, razliko s predznakom (`+40,00 €`, `−20,00 €`) in razliko v % ter vrstico *Skupaj*,
    - pri `A = 0` in `B > 0` prikaže »nova poraba«; povečanja so rdeča z obstoječim razredom `.over`,
    - če v obeh mesecih ni stroškov, *»V izbranih mesecih ni stroškov.«*; ob napaki *»Primerjave ni bilo mogoče naložiti. Poskusite znova.«* in gumb *Poskusi znova*.
  - Graf je narejen brez nove knjižnice: vsak stolpec je `div`, katerega višina je izražena v % največjega meseca. Stili `.stat-*` so v `App.css`. Frontend trenutno nima knjižnice za grafe in je zaradi enega grafa ne dodajamo.
  - `App.tsx`: nova stran `"statistika"` (enako kot `"prihodki"`); `components/Pregled.tsx`: gumb *Statistika* v glavi (prop `onStatistika`).
  - Zneski se oblikujejo z obstoječo funkcijo `formatZnesek` iz `format.ts`, deleži in odstotki pa na eno decimalko s slovensko vejico (`75,9 %`).
- **Testi** (Mockito, enako kot `PrihodekControllerTest`; baza ni potrebna):
  - `StatistikaPrimerjavaTest` (T2): kriterij 4, odstotek pri `A = 0`, vrstni red kategorij, seštevanje in zaokroževanje, meseca brez stroškov, isti mesec kot A in B, februar v prestopnem letu, manjkajoč mesec in napačna oblika meseca.
  - `StatistikaControllerTest` (T5), s testnimi podatki uporabnice Ana Novak iz razdelka 2:
    - statistika za obdobje: kriteriji 1, 2, 3, 5, 6 in 7a–7c, seštevki po mesecih in zapolnjevanje mesecev brez stroškov, povprečje, deleži in razvrščanje kategorij (tudi *Brez kategorije*), obdobje čez prelom leta, meja 24 oziroma 25 mesecev, manjkajoč začetni mesec,
    - primerjava mesecev: kriterij 4, kategorija s porabo samo v enem mesecu, mesec A poznejši od meseca B, manjkajoč ali neveljaven mesec,
    - zasebnost (kriterij 8) za statistiko in primerjavo: drug uporabnik dobi samo svoje stroške.
- **Povezava s PU5:** PU5 prikazuje en mesec in prejšnji mesec, US-08 pa doda poljubno obdobje, trend po mesecih in primerjavo poljubnih dveh mesecev.

---

## 7. Preverjanje po implementaciji

| Kriterij | Kako preveriti |
|---|---|
| 1, 2, 3 | Vnesi testne stroške iz tabele v razdelku 2 in izberi obdobje 2026-10 do 2026-12, nato 2026-09 do 2026-12; preveri zneske, povprečje in vrstni red kategorij. |
| 4 | Primerjava november 2026 in december 2026; preveri razlike in »nova poraba«. |
| 5 | Odpri stran (privzeto zadnjih 6 mesecev), nato klikni vsako hitro izbiro. |
| 6 | Izberi obdobje brez stroškov. |
| 7a, 7b, 7c | Začetni mesec po končnem (7a); obdobje 36 mesecev in nato točno 24 mesecev (7b); `GET /api/v1/statistika?od=2026-13` v Swaggerju → `400` (7c). |
| 8 | Prijavi se z dvema računoma in primerjaj zneske. |
| 9 | Ustavi backend in spremeni obdobje. |
| 10 | `GET /api/v1/statistika` brez žetona → `401`. |
| testi | `cd backend && ./mvnw test` |
