package si.um.feri.backend.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import si.um.feri.backend.dao.StrosekRepository;
import si.um.feri.backend.dto.PostavkaPrimerjave;
import si.um.feri.backend.dto.PrimerjavaMesecevDto;
import si.um.feri.backend.vao.Kategorija;
import si.um.feri.backend.vao.Strosek;
import si.um.feri.backend.vao.Uporabnik;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit testi za US-08-T2: primerjava dveh mesecev ({@code GET /statistika/primerjava}) v {@link StatistikaController}.
 *
 * Repozitorij je nadomeščen z Mockito objektom, zato testi ne potrebujejo baze. Testni podatki so iz sprejemnega
 * kriterija 4 (uporabnica Ana Novak: november in december 2026).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("StatistikaController – primerjava mesecev (US-08-T2)")
class StatistikaPrimerjavaTest {

    private static final int ID_UPORABNIKA = 7;

    private static final LocalDate NOV_OD = LocalDate.of(2026, 11, 1);
    private static final LocalDate NOV_DO = LocalDate.of(2026, 11, 30);
    private static final LocalDate DEC_OD = LocalDate.of(2026, 12, 1);
    private static final LocalDate DEC_DO = LocalDate.of(2026, 12, 31);

    private static final Kategorija HRANA = kategorija(1, "Hrana");
    private static final Kategorija PREVOZ = kategorija(2, "Prevoz");
    private static final Kategorija ZABAVA = kategorija(3, "Zabava");

    @Mock
    private StrosekRepository dao;

    private StatistikaController controller;
    private Uporabnik uporabnik;

    /** Pred vsakim testom: nov kontroler z lažnim repozitorijem in prijavljena uporabnica. */
    @BeforeEach
    void pripravi() {
        controller = new StatistikaController(dao);
        uporabnik = new Uporabnik();
        uporabnik.setId(ID_UPORABNIKA);
        uporabnik.setIme("Ana Novak");
    }

    // ------------------------------------------------------------------ pomožne metode

    private static Kategorija kategorija(int id, String naziv) {
        Kategorija k = new Kategorija();
        k.setId(id);
        k.setNaziv(naziv);
        return k;
    }

    // kategorija je lahko null (strošek brez kategorije)
    private static Strosek strosek(Kategorija kategorija, double znesek) {
        Strosek s = new Strosek();
        s.setKategorija(kategorija);
        s.setZnesek(znesek);
        s.setDatum(LocalDate.of(2026, 11, 15));
        return s;
    }

    private void stroskiNovembra(Strosek... stroski) {
        when(dao.findByUporabnikIdAndDatumBetween(ID_UPORABNIKA, NOV_OD, NOV_DO)).thenReturn(List.of(stroski));
    }

    private void stroskiDecembra(Strosek... stroski) {
        when(dao.findByUporabnikIdAndDatumBetween(ID_UPORABNIKA, DEC_OD, DEC_DO)).thenReturn(List.of(stroski));
    }

    private static PostavkaPrimerjave poNazivu(PrimerjavaMesecevDto odgovor, String naziv) {
        return odgovor.postavke().stream().filter(p -> p.naziv().equals(naziv)).findFirst().orElseThrow();
    }

    private static String sporociloZavrnitve(Runnable klic) {
        ResponseStatusException e = assertThrows(ResponseStatusException.class, klic::run);
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
        return e.getReason();
    }

    // ------------------------------------------------------- pozitivni scenariji

    @Test
    @DisplayName("Kriterij 4: november in december 2026 – zneski, razlike, odstotki in skupaj")
    void primerjavaNovemberDecember() {
        stroskiNovembra(strosek(HRANA, 180), strosek(PREVOZ, 40), strosek(ZABAVA, 60));
        stroskiDecembra(strosek(HRANA, 220), strosek(ZABAVA, 30), strosek(null, 10));

        PrimerjavaMesecevDto odgovor = controller.getPrimerjava(uporabnik, "2026-11", "2026-12");

        assertEquals("2026-11", odgovor.mesecA());
        assertEquals("2026-12", odgovor.mesecB());
        assertEquals(280.0, odgovor.skupajA());
        assertEquals(260.0, odgovor.skupajB());
        assertEquals(-20.0, odgovor.razlika());
        assertEquals(-7.1, odgovor.razlikaOdstotek());

        PostavkaPrimerjave hrana = poNazivu(odgovor, "Hrana");
        assertEquals(180.0, hrana.znesekA());
        assertEquals(220.0, hrana.znesekB());
        assertEquals(40.0, hrana.razlika());
        assertEquals(22.2, hrana.razlikaOdstotek());

        PostavkaPrimerjave prevoz = poNazivu(odgovor, "Prevoz");
        assertEquals(0.0, prevoz.znesekB());
        assertEquals(-40.0, prevoz.razlika());
        assertEquals(-100.0, prevoz.razlikaOdstotek());

        PostavkaPrimerjave zabava = poNazivu(odgovor, "Zabava");
        assertEquals(-30.0, zabava.razlika());
        assertEquals(-50.0, zabava.razlikaOdstotek());
    }

    @Test
    @DisplayName("Kategorija brez porabe v mesecu A: razlika v % je null (»nova poraba«)")
    void odstotekJeNullKadarJeAEnakNic() {
        stroskiNovembra(strosek(HRANA, 180));
        stroskiDecembra(strosek(HRANA, 180), strosek(null, 10));

        PostavkaPrimerjave brez = poNazivu(controller.getPrimerjava(uporabnik, "2026-11", "2026-12"),
                "Brez kategorije");

        assertNull(brez.kategorijaId());
        assertEquals(0.0, brez.znesekA());
        assertEquals(10.0, brez.znesekB());
        assertEquals(10.0, brez.razlika());
        assertNull(brez.razlikaOdstotek());
    }

    @Test
    @DisplayName("Kategorije so po abecedi, »Brez kategorije« je vedno zadnja")
    void vrstniRedKategorij() {
        stroskiNovembra(strosek(ZABAVA, 60), strosek(null, 5), strosek(HRANA, 10));
        stroskiDecembra(strosek(PREVOZ, 40));

        List<String> nazivi = controller.getPrimerjava(uporabnik, "2026-11", "2026-12").postavke().stream()
                .map(PostavkaPrimerjave::naziv).toList();

        assertEquals(List.of("Hrana", "Prevoz", "Zabava", "Brez kategorije"), nazivi);
    }

    @Test
    @DisplayName("Več stroškov iste kategorije v mesecu se sešteje in zaokroži na dve decimalki")
    void zneskiSeSestejejoInZaokrozijo() {
        stroskiNovembra(strosek(HRANA, 0.1), strosek(HRANA, 0.2), strosek(HRANA, 0.3));
        stroskiDecembra(strosek(HRANA, 0.7));

        PrimerjavaMesecevDto odgovor = controller.getPrimerjava(uporabnik, "2026-11", "2026-12");

        assertEquals(0.6, poNazivu(odgovor, "Hrana").znesekA());
        assertEquals(0.6, odgovor.skupajA());
        assertEquals(0.1, odgovor.razlika());
        assertEquals(16.7, odgovor.razlikaOdstotek());
    }

    @Test
    @DisplayName("Meseca brez stroškov: prazne postavke, skupaj 0 in odstotek null")
    void mesecaBrezStroskov() {
        stroskiNovembra();
        stroskiDecembra();

        PrimerjavaMesecevDto odgovor = controller.getPrimerjava(uporabnik, "2026-11", "2026-12");

        assertEquals(List.of(), odgovor.postavke());
        assertEquals(0.0, odgovor.skupajA());
        assertEquals(0.0, odgovor.skupajB());
        assertEquals(0.0, odgovor.razlika());
        assertNull(odgovor.razlikaOdstotek());
    }

    @Test
    @DisplayName("Isti mesec kot A in B: vse razlike so 0")
    void istiMesecDaNicelnoRazliko() {
        stroskiNovembra(strosek(HRANA, 180), strosek(PREVOZ, 40));

        PrimerjavaMesecevDto odgovor = controller.getPrimerjava(uporabnik, "2026-11", "2026-11");

        assertEquals(0.0, odgovor.razlika());
        assertEquals(0.0, odgovor.razlikaOdstotek());
        assertEquals(0.0, poNazivu(odgovor, "Hrana").razlika());
    }

    @Test
    @DisplayName("Stroški se berejo za prijavljenega uporabnika in celotna meseca (tudi februar v prestopnem letu)")
    void bereStroskeUporabnikaZaCelotnaMeseca() {
        controller.getPrimerjava(uporabnik, "2028-02", "2026-12");

        verify(dao).findByUporabnikIdAndDatumBetween(ID_UPORABNIKA, LocalDate.of(2028, 2, 1), LocalDate.of(2028, 2, 29));
        verify(dao).findByUporabnikIdAndDatumBetween(ID_UPORABNIKA, DEC_OD, DEC_DO);
    }

    // ------------------------------------------------------- negativni scenariji

    @Test
    @DisplayName("Manjka mesec A ali B: 400 »Izberite oba meseca.« in baza se ne pokliče")
    void manjkajociMesecJeZavrnjen() {
        assertEquals("Izberite oba meseca.", sporociloZavrnitve(() -> controller.getPrimerjava(uporabnik, null, "2026-12")));
        assertEquals("Izberite oba meseca.", sporociloZavrnitve(() -> controller.getPrimerjava(uporabnik, "2026-11", null)));
        assertEquals("Izberite oba meseca.", sporociloZavrnitve(() -> controller.getPrimerjava(uporabnik, "", "  ")));

        verifyNoInteractions(dao);
    }

    @ParameterizedTest(name = "mesec \"{0}\" je zavrnjen")
    @ValueSource(strings = {"2026-13", "november", "2026/11", "2026-1", "26-11"})
    @DisplayName("Mesec v napačni obliki: 400 z navodilom o obliki in baza se ne pokliče")
    void neveljavnaObrazecMeseca(String mesec) {
        String sporocilo = "Mesec mora biti v obliki LLLL-MM, npr. 2026-11.";

        assertEquals(sporocilo, sporociloZavrnitve(() -> controller.getPrimerjava(uporabnik, mesec, "2026-12")));
        assertEquals(sporocilo, sporociloZavrnitve(() -> controller.getPrimerjava(uporabnik, "2026-11", mesec)));

        verifyNoInteractions(dao);
    }

    // ---------------------------------------------------------- odstotek razlike

    @Test
    @DisplayName("Pri A = 0 odstotka ni (null), ne glede na B")
    void odstotekPriNicNiIzracunan() {
        assertNull(StatistikaController.odstotekRazlike(0, 0));
        assertNull(StatistikaController.odstotekRazlike(0, 10));
    }

    @Test
    @DisplayName("Odstotek razlike je zaokrožen na eno decimalko; povečanje je pozitivno, zmanjšanje negativno")
    void odstotekJeZaokrozen() {
        assertEquals(22.2, StatistikaController.odstotekRazlike(180, 220));
        assertEquals(-100.0, StatistikaController.odstotekRazlike(40, 0));
        assertEquals(-7.1, StatistikaController.odstotekRazlike(280, 260));
        assertEquals(0.0, StatistikaController.odstotekRazlike(50, 50));
    }
}
