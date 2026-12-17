package si.um.feri.backend.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import org.springframework.web.server.ResponseStatusException;
import si.um.feri.backend.dao.StrosekRepository;
import si.um.feri.backend.dto.KategorijaStatistike;
import si.um.feri.backend.dto.MesecStatistike;
import si.um.feri.backend.dto.StatistikaDto;
import si.um.feri.backend.vao.Kategorija;
import si.um.feri.backend.vao.Strosek;
import si.um.feri.backend.vao.Uporabnik;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Enotni testi za statistiko porabe (US-08, StatistikaController).
 * Testni podatki so podatki uporabnice Ana Novak iz specifikacije (docs/scrum_v1.md, razdelek 2).
 * Repozitorij je nadomeščen z Mockito, zato testi ne potrebujejo podatkovne baze.
 */
class StatistikaControllerTest {

    private static final double DELTA = 0.001;
    private static final String NAPAKA_MESEC = "Mesec mora biti v obliki LLLL-MM, npr. 2026-11.";

    private StrosekRepository strosekDao;
    private StatistikaController controller;
    private Uporabnik ana;
    private Kategorija hrana;
    private Kategorija prevoz;
    private Kategorija zabava;

    /** Pred vsakim testom ustvarimo nov prazen repozitorij, kontroler in uporabnico Ana. */
    @BeforeEach
    void priprava() {
        strosekDao = Mockito.mock(StrosekRepository.class);
        controller = new StatistikaController(strosekDao);
        ana = uporabnik(1);
        hrana = kategorija(1, "Hrana");
        prevoz = kategorija(2, "Prevoz");
        zabava = kategorija(3, "Zabava");
    }

    // ---------- pomožne metode ----------

    private Uporabnik uporabnik(int id) {
        Uporabnik u = new Uporabnik();
        u.setId(id);
        return u;
    }

    private Kategorija kategorija(int id, String naziv) {
        Kategorija k = new Kategorija();
        k.setId(id);
        k.setNaziv(naziv);
        return k;
    }

    private Strosek strosek(double znesek, int leto, int mesec, int dan, Kategorija kategorija) {
        Strosek s = new Strosek();
        s.setZnesek(znesek);
        s.setDatum(LocalDate.of(leto, mesec, dan));
        s.setKategorija(kategorija);
        return s;
    }

    /** Testni podatki Ane Novak: oktober 250 €, november 280 €, december 260 € (skupaj 790 €). */
    private List<Strosek> anaStroski() {
        return List.of(
                strosek(200, 2026, 10, 5, hrana),
                strosek(50, 2026, 10, 12, prevoz),
                strosek(180, 2026, 11, 3, hrana),
                strosek(40, 2026, 11, 15, prevoz),
                strosek(60, 2026, 11, 20, zabava),
                strosek(220, 2026, 12, 2, hrana),
                strosek(30, 2026, 12, 10, zabava),
                strosek(10, 2026, 12, 12, null));
    }

    private StatistikaDto statistikaOktoberDecember() {
        return StatistikaController.izracunaj(YearMonth.of(2026, 10), YearMonth.of(2026, 12), anaStroski());
    }

    private List<String> nazivi(StatistikaDto statistika) {
        return statistika.kategorije().stream().map(KategorijaStatistike::naziv).toList();
    }

    // ---------- AC-8.1, AC-8.2: poraba po mesecih ----------

    @Test
    @DisplayName("AC-8.1: poraba po mesecih, skupaj in povprečje na mesec")
    void porabaPoMesecih() {
        StatistikaDto s = statistikaOktoberDecember();

        assertEquals("2026-10", s.od());
        assertEquals("2026-12", s.doMeseca());
        assertEquals(3, s.meseci().size());
        assertEquals(250.0, s.meseci().get(0).skupaj(), DELTA);
        assertEquals(280.0, s.meseci().get(1).skupaj(), DELTA);
        assertEquals(260.0, s.meseci().get(2).skupaj(), DELTA);
        assertEquals(790.0, s.skupaj(), DELTA);
        assertEquals(263.33, s.povprecjeNaMesec(), DELTA);
    }

    @Test
    @DisplayName("AC-8.1: največ je novembra, najmanj oktobra")
    void najvecInNajmanjMesec() {
        StatistikaDto s = statistikaOktoberDecember();

        MesecStatistike najvec = Collections.max(s.meseci(), Comparator.comparingDouble(MesecStatistike::skupaj));
        MesecStatistike najmanj = Collections.min(s.meseci(), Comparator.comparingDouble(MesecStatistike::skupaj));

        assertEquals("2026-11", najvec.mesec());
        assertEquals("2026-10", najmanj.mesec());
    }

    @Test
    @DisplayName("AC-8.2: mesec brez stroškov je prikazan z 0 in se šteje v povprečje")
    void mesecBrezStroskov() {
        StatistikaDto s = StatistikaController.izracunaj(YearMonth.of(2026, 9), YearMonth.of(2026, 12), anaStroski());

        assertEquals(4, s.meseci().size());
        assertEquals("2026-09", s.meseci().get(0).mesec());
        assertEquals(0.0, s.meseci().get(0).skupaj(), DELTA);
        assertEquals(790.0, s.skupaj(), DELTA);
        // 790 / 4 mesece = 197,50
        assertEquals(197.5, s.povprecjeNaMesec(), DELTA);
    }

    @Test
    @DisplayName("Obdobje čez prelom leta vsebuje vse mesece po vrsti")
    void obdobjeCezPrelomLeta() {
        StatistikaDto s = StatistikaController.izracunaj(YearMonth.of(2026, 11), YearMonth.of(2027, 2), List.of());

        assertEquals(List.of("2026-11", "2026-12", "2027-01", "2027-02"),
                s.meseci().stream().map(MesecStatistike::mesec).toList());
    }

    // ---------- AC-8.3: poraba po kategorijah ----------

    @Test
    @DisplayName("AC-8.3: kategorije urejene po znesku padajoče, Brez kategorije je zadnja")
    void kategorijeUrejenePoZnesku() {
        StatistikaDto s = statistikaOktoberDecember();

        // Prevoz in Zabava imata enak znesek (90 €), zato sta urejeni po abecedi
        assertEquals(List.of("Hrana", "Prevoz", "Zabava", "Brez kategorije"), nazivi(s));
    }

    @Test
    @DisplayName("AC-8.3: zneski, deleži in povprečja kategorij")
    void zneskiDelezIInPovprecja() {
        List<KategorijaStatistike> k = statistikaOktoberDecember().kategorije();

        assertEquals(4, k.size());
        assertEquals(600.0, k.get(0).skupaj(), DELTA);
        assertEquals(75.9, k.get(0).delez(), DELTA);
        assertEquals(200.0, k.get(0).povprecjeNaMesec(), DELTA);
        assertEquals(90.0, k.get(1).skupaj(), DELTA);
        assertEquals(11.4, k.get(1).delez(), DELTA);
        assertEquals(90.0, k.get(2).skupaj(), DELTA);
        assertEquals(11.4, k.get(2).delez(), DELTA);
        assertEquals(10.0, k.get(3).skupaj(), DELTA);
        assertEquals(1.3, k.get(3).delez(), DELTA);
    }

    @Test
    @DisplayName("AC-8.3: Brez kategorije ima kategorijaId null in kategorija brez stroškov ni prikazana")
    void brezKategorijeInKategorijaBrezPorabe() {
        StatistikaDto s = statistikaOktoberDecember();

        KategorijaStatistike brez = s.kategorije().get(3);
        assertEquals(StatistikaController.BREZ_KATEGORIJE, brez.naziv());
        assertNull(brez.kategorijaId());
        // kategorija Šport nima stroškov, zato se v statistiki sploh ne pojavi
        assertTrue(s.kategorije().stream().noneMatch(k -> "Šport".equals(k.naziv())));
    }

    @Test
    @DisplayName("Brez kategorije je zadnja tudi, ko ima največji znesek")
    void brezKategorijeJeVednoZadnja() {
        List<Strosek> stroski = List.of(
                strosek(500, 2026, 11, 1, null),
                strosek(100, 2026, 11, 2, hrana));

        StatistikaDto s = StatistikaController.izracunaj(YearMonth.of(2026, 11), YearMonth.of(2026, 11), stroski);

        assertEquals(List.of("Hrana", "Brez kategorije"), nazivi(s));
    }

    @Test
    @DisplayName("Pri enakem znesku so kategorije urejene po abecedi")
    void enakZnesekPoAbecedi() {
        List<Strosek> stroski = List.of(
                strosek(50, 2026, 11, 1, zabava),
                strosek(50, 2026, 11, 2, prevoz));

        StatistikaDto s = StatistikaController.izracunaj(YearMonth.of(2026, 11), YearMonth.of(2026, 11), stroski);

        assertEquals(List.of("Prevoz", "Zabava"), nazivi(s));
    }

    // ---------- AC-8.6: obdobje brez stroškov ----------

    @Test
    @DisplayName("AC-8.6: obdobje brez stroškov ima skupaj 0, vse mesece z 0 in prazen seznam kategorij")
    void obdobjeBrezStroskov() {
        StatistikaDto s = StatistikaController.izracunaj(YearMonth.of(2025, 1), YearMonth.of(2025, 6), List.of());

        assertEquals(0.0, s.skupaj(), DELTA);
        assertEquals(0.0, s.povprecjeNaMesec(), DELTA);
        assertEquals(6, s.meseci().size());
        assertTrue(s.meseci().stream().allMatch(m -> m.skupaj() == 0.0));
        assertTrue(s.kategorije().isEmpty());
    }

    // ---------- pomožni izračuni ----------

    @Test
    @DisplayName("Zaokroževanje na dve decimalki")
    void zaokrozevanje() {
        assertEquals(263.33, StatistikaController.zaokrozi(263.3333), DELTA);
        assertEquals(0.3, StatistikaController.zaokrozi(0.1 + 0.2), DELTA);
    }

    @Test
    @DisplayName("Delež: na eno decimalko in 0, kadar je skupna poraba 0 (brez deljenja z ničlo)")
    void izracunDeleza() {
        assertEquals(33.3, StatistikaController.delez(1, 3), DELTA);
        assertEquals(0.0, StatistikaController.delez(0, 0), DELTA);
    }

    // ---------- AC-8.7: validacija obdobja ----------

    @Test
    @DisplayName("AC-8.7a: začetni mesec po končnem vrne 400")
    void zacetniMesecPoKoncnem() {
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> StatistikaController.preveriObdobje(YearMonth.of(2026, 12), YearMonth.of(2026, 10)));

        assertEquals(400, napaka.getStatusCode().value());
        assertEquals("Začetni mesec ne sme biti po končnem.", napaka.getReason());
    }

    @Test
    @DisplayName("AC-8.7b: obdobje 36 mesecev je predolgo")
    void obdobjePredolgo() {
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> StatistikaController.preveriObdobje(YearMonth.of(2024, 1), YearMonth.of(2026, 12)));

        assertEquals(400, napaka.getStatusCode().value());
        assertEquals("Obdobje je lahko dolgo največ 24 mesecev.", napaka.getReason());
    }

    @Test
    @DisplayName("AC-8.7b: mejni primeri, 24 mesecev je veljavno, 25 ni")
    void mejaStiriindvajsetMesecev() {
        assertEquals(24, StatistikaController.preveriObdobje(YearMonth.of(2025, 1), YearMonth.of(2026, 12)));
        assertThrows(ResponseStatusException.class,
                () -> StatistikaController.preveriObdobje(YearMonth.of(2025, 1), YearMonth.of(2027, 1)));
    }

    @Test
    @DisplayName("Obdobje enega meseca je veljavno")
    void obdobjeEnegaMeseca() {
        assertEquals(1, StatistikaController.preveriObdobje(YearMonth.of(2026, 11), YearMonth.of(2026, 11)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-13", "abc", "2026/11", "11-2026", "2026-1"})
    @DisplayName("AC-8.7c: neveljaven začetni mesec vrne 400")
    void neveljavenZacetniMesec(String od) {
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> controller.getStatistika(ana, od, "2026-12"));

        assertEquals(400, napaka.getStatusCode().value());
        assertEquals(NAPAKA_MESEC, napaka.getReason());
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-13", "abc", "2026/11", "11-2026", "2026-1"})
    @DisplayName("AC-8.7c: neveljaven končni mesec vrne 400")
    void neveljavenKoncniMesec(String doMeseca) {
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> controller.getStatistika(ana, "2026-10", doMeseca));

        assertEquals(400, napaka.getStatusCode().value());
        assertEquals(NAPAKA_MESEC, napaka.getReason());
    }

    // ---------- kontroler z repozitorijem (Mockito) ----------

    @Test
    @DisplayName("Kontroler prebere stroške od prvega do zadnjega dne obdobja")
    void stroskiSePreberejoZaCeleMesece() {
        LocalDate prviDan = LocalDate.of(2026, 10, 1);
        LocalDate zadnjiDan = LocalDate.of(2026, 12, 31);
        when(strosekDao.findByUporabnikIdAndDatumBetween(1, prviDan, zadnjiDan)).thenReturn(anaStroski());

        StatistikaDto s = controller.getStatistika(ana, "2026-10", "2026-12");

        assertEquals(790.0, s.skupaj(), DELTA);
        verify(strosekDao).findByUporabnikIdAndDatumBetween(1, prviDan, zadnjiDan);
    }

    @Test
    @DisplayName("AC-8.5: brez parametrov je izbrano zadnjih 6 mesecev, vključno s tekočim")
    void privzetoObdobje() {
        YearMonth zdaj = YearMonth.now();

        StatistikaDto s = controller.getStatistika(ana, null, null);

        assertEquals(zdaj.minusMonths(5).toString(), s.od());
        assertEquals(zdaj.toString(), s.doMeseca());
        assertEquals(6, s.meseci().size());
    }

    @Test
    @DisplayName("Če manjka samo začetni mesec, se uporabi 6 mesecev do končnega")
    void manjkaZacetniMesec() {
        StatistikaDto s = controller.getStatistika(ana, "", "2026-12");

        assertEquals("2026-07", s.od());
        assertEquals("2026-12", s.doMeseca());
    }

    @Test
    @DisplayName("AC-8.8: statistika vključuje samo stroške prijavljenega uporabnika")
    void statistikaJeZasebna() {
        Uporabnik bor = uporabnik(2);
        LocalDate prviDan = LocalDate.of(2026, 10, 1);
        LocalDate zadnjiDan = LocalDate.of(2026, 12, 31);
        when(strosekDao.findByUporabnikIdAndDatumBetween(1, prviDan, zadnjiDan)).thenReturn(anaStroski());
        when(strosekDao.findByUporabnikIdAndDatumBetween(2, prviDan, zadnjiDan))
                .thenReturn(List.of(strosek(40, 2026, 11, 5, null)));

        StatistikaDto borovaStatistika = controller.getStatistika(bor, "2026-10", "2026-12");

        assertEquals(40.0, borovaStatistika.skupaj(), DELTA);
        assertEquals(List.of("Brez kategorije"), nazivi(borovaStatistika));
    }
}