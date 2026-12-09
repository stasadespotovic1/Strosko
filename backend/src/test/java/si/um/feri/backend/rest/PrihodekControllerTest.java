package si.um.feri.backend.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import si.um.feri.backend.dao.PrihodekRepository;
import si.um.feri.backend.dto.PrihodkiDto;
import si.um.feri.backend.vao.Prihodek;
import si.um.feri.backend.vao.Uporabnik;
import si.um.feri.backend.vao.VirPrihodka;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit testi za US-06 – Vnos prihodka (PU4): {@link PrihodekController}.
 *
 * Repozitorij (baza) je nadomeščen z Mockito objektom, zato testi ne potrebujejo
 * PostgreSQL in preverjajo samo logiko kontrolerja: validacijo vnosa, obdelavo podatkov
 * pred shranjevanjem ter izračun prihodkov in vsote za izbrani mesec.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PrihodekController (US-06 – Vnos prihodka)")
class PrihodekControllerTest {

    private static final int ID_UPORABNIKA = 7;

    @Mock
    private PrihodekRepository dao;

    private PrihodekController controller;
    private Uporabnik uporabnik;

    /** Pred vsakim testom: nov kontroler z lažnim repozitorijem in prijavljen uporabnik. */
    @BeforeEach
    void pripravi() {
        controller = new PrihodekController(dao);
        uporabnik = new Uporabnik();
        uporabnik.setId(ID_UPORABNIKA);
        uporabnik.setIme("Ana Novak");
    }

    // ------------------------------------------------------------------ pomožne metode

    /** Veljaven prihodek: štipendija 250 € z opisom. */
    private static Prihodek veljaven() {
        return prihodek(250.0, VirPrihodka.STIPENDIJA, "Štipendija za november");
    }

    private static Prihodek prihodek(double znesek, VirPrihodka vir, String opis) {
        Prihodek p = new Prihodek();
        p.setZnesek(znesek);
        p.setDatum(LocalDate.of(2026, 11, 5));
        p.setVir(vir);
        p.setOpis(opis);
        return p;
    }

    /** Preveri, da vnos zavrne z napako 400 in vrne sporočilo napake. */
    private static String sporociloZavrnitve(Prihodek p) {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> PrihodekController.preveriVnos(p));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
        return e.getReason();
    }

    // ------------------------------------------------------------ validacija vnosa

    @Test
    @DisplayName("Veljaven vnos je sprejet")
    void veljavenVnosJeSprejet() {
        assertDoesNotThrow(() -> PrihodekController.preveriVnos(veljaven()));
    }

    @Test
    @DisplayName("Opis je neobvezen")
    void opisJeNeobvezen() {
        Prihodek p = veljaven();
        p.setOpis(null);
        assertDoesNotThrow(() -> PrihodekController.preveriVnos(p));
    }

    @ParameterizedTest(name = "znesek {0} je zavrnjen")
    @ValueSource(doubles = {0, -5, -0.01, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    @DisplayName("Znesek 0, negativen ali ni končno število je zavrnjen")
    void neveljavenZnesekJeZavrnjen(double znesek) {
        Prihodek p = veljaven();
        p.setZnesek(znesek);
        assertEquals("Znesek mora biti večji od 0.", sporociloZavrnitve(p));
    }

    @ParameterizedTest(name = "znesek {0} je zavrnjen")
    @ValueSource(doubles = {0.001, 0.004, 0.0049})
    @DisplayName("Znesek, ki se zaokroži na 0,00 €, je zavrnjen (prej se je shranil prihodek 0 €)")
    void znesekPodEnimCentomJeZavrnjen(double znesek) {
        Prihodek p = veljaven();
        p.setZnesek(znesek);
        assertEquals("Znesek mora biti vsaj 0,01 €.", sporociloZavrnitve(p));
    }

    @Test
    @DisplayName("Najmanjši dovoljen znesek (0,01 €) je sprejet")
    void najmanjsiZnesekJeSprejet() {
        Prihodek p = veljaven();
        p.setZnesek(0.01);
        assertDoesNotThrow(() -> PrihodekController.preveriVnos(p));
    }

    @ParameterizedTest(name = "znesek {0} je zavrnjen")
    @ValueSource(doubles = {1_000_000_001d, 1e17, Double.MAX_VALUE})
    @DisplayName("Previsok znesek je zavrnjen (prej se je pri 1e17 shranil napačen znesek)")
    void previsokZnesekJeZavrnjen(double znesek) {
        Prihodek p = veljaven();
        p.setZnesek(znesek);
        assertEquals("Znesek je prevelik.", sporociloZavrnitve(p));
    }

    @Test
    @DisplayName("Znesek točno na zgornji meji je sprejet")
    void znesekNaZgornjiMejiJeSprejet() {
        Prihodek p = veljaven();
        p.setZnesek(PrihodekController.MAKS_ZNESEK);
        assertDoesNotThrow(() -> PrihodekController.preveriVnos(p));
    }

    @Test
    @DisplayName("Manjkajoč datum je zavrnjen")
    void manjkajociDatumJeZavrnjen() {
        Prihodek p = veljaven();
        p.setDatum(null);
        assertEquals("Datum je obvezen.", sporociloZavrnitve(p));
    }

    @Test
    @DisplayName("Manjkajoč vir prihodka je zavrnjen")
    void manjkajociVirJeZavrnjen() {
        Prihodek p = veljaven();
        p.setVir(null);
        assertEquals("Vir prihodka je obvezen.", sporociloZavrnitve(p));
    }

    @Test
    @DisplayName("Opis, daljši od 255 znakov, je zavrnjen; opis točno 255 znakov je sprejet")
    void dolzinaOpisaJeOmejena() {
        Prihodek predolg = veljaven();
        predolg.setOpis("x".repeat(PrihodekController.MAKS_DOLZINA_OPISA + 1));
        assertTrue(sporociloZavrnitve(predolg).startsWith("Opis je predolg"));

        Prihodek naMeji = veljaven();
        naMeji.setOpis("x".repeat(PrihodekController.MAKS_DOLZINA_OPISA));
        assertDoesNotThrow(() -> PrihodekController.preveriVnos(naMeji));
    }

    // ------------------------------------------------------- pomožne metode obdelave

    @ParameterizedTest(name = "zaokrozi({0}) = {1}")
    @CsvSource({"250.0, 250.0", "19.999, 20.0", "19.994, 19.99", "0.004, 0.0", "10.5, 10.5"})
    @DisplayName("Znesek se zaokroži na dve decimalki")
    void zneskiSeZaokrozijoNaDveDecimalki(double vhod, double pricakovano) {
        assertEquals(pricakovano, PrihodekController.zaokrozi(vhod));
    }

    @ParameterizedTest(name = "opis \"{0}\" postane null")
    @ValueSource(strings = {"", "   ", "\t "})
    @DisplayName("Prazen opis ali samo presledki se obravnavajo kot brez opisa")
    void prazenOpisPostaneNull(String opis) {
        assertNull(PrihodekController.ocistiOpis(opis));
    }

    @Test
    @DisplayName("Opis se obreže, null ostane null")
    void opisSeObreze() {
        assertEquals("Plača", PrihodekController.ocistiOpis("  Plača  "));
        assertNull(PrihodekController.ocistiOpis(null));
    }

    // ----------------------------------------------------------- POST /prihodki

    @Test
    @DisplayName("POST: prihodek se shrani prijavljenemu uporabniku, znesek zaokrožen, opis obrezan, id ponastavljen")
    void prihodekSeShraniPravilno() {
        // repozitorij vrne kar je prejel (kot bi to storila baza)
        when(dao.save(any(Prihodek.class))).thenAnswer(klic -> klic.getArgument(0));

        Prihodek vnos = prihodek(19.999, VirPrihodka.ZEPNINA, "  Žepnina  ");
        vnos.setId(99); // odjemalec ne sme določiti id-ja

        ResponseEntity<Prihodek> odgovor = controller.postPrihodek(uporabnik, vnos);

        assertEquals(HttpStatus.CREATED, odgovor.getStatusCode());
        ArgumentCaptor<Prihodek> zajeto = ArgumentCaptor.forClass(Prihodek.class);
        verify(dao).save(zajeto.capture());
        Prihodek shranjen = zajeto.getValue();
        assertSame(uporabnik, shranjen.getUporabnik());
        assertEquals(0, shranjen.getId());
        assertEquals(20.0, shranjen.getZnesek());
        assertEquals("Žepnina", shranjen.getOpis());
        assertEquals(VirPrihodka.ZEPNINA, shranjen.getVir());
    }

    @Test
    @DisplayName("POST: opis iz samih presledkov se shrani kot null")
    void opisIzPresledkovSeShraniKotNull() {
        when(dao.save(any(Prihodek.class))).thenAnswer(klic -> klic.getArgument(0));

        controller.postPrihodek(uporabnik, prihodek(30, VirPrihodka.DRUGO, "   "));

        ArgumentCaptor<Prihodek> zajeto = ArgumentCaptor.forClass(Prihodek.class);
        verify(dao).save(zajeto.capture());
        assertNull(zajeto.getValue().getOpis());
    }

    @Test
    @DisplayName("POST: neveljaven vnos vrne 400 in se ne shrani v bazo")
    void neveljavenVnosSeNeShrani() {
        Prihodek neveljaven = prihodek(0, VirPrihodka.STIPENDIJA, null);

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> controller.postPrihodek(uporabnik, neveljaven));

        assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
        verifyNoInteractions(dao); // baze nismo niti poklicali
    }

    // ------------------------------------------------------------ GET /prihodki

    @Test
    @DisplayName("GET: vrne prihodke izbranega meseca in njihovo vsoto")
    void vrneMesecnePrihodkeInVsoto() {
        List<Prihodek> prihodki = List.of(
                prihodek(250.0, VirPrihodka.STIPENDIJA, "Štipendija"),
                prihodek(120.5, VirPrihodka.STUDENTSKO_DELO, "Študentsko delo"));
        when(dao.findByUporabnikIdAndDatumBetweenOrderByDatumDescIdDesc(
                ID_UPORABNIKA, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)))
                .thenReturn(prihodki);

        PrihodkiDto dto = controller.getPrihodki(uporabnik, "2026-11");

        assertEquals("2026-11", dto.mesec());
        assertEquals(370.5, dto.skupaj());
        assertEquals(2, dto.prihodki().size());
    }

    @Test
    @DisplayName("GET: mesec brez prihodkov ima vsoto 0")
    void mesecBrezPrihodkovImaVsotoNic() {
        PrihodkiDto dto = controller.getPrihodki(uporabnik, "2026-10");

        assertEquals(0.0, dto.skupaj());
        assertTrue(dto.prihodki().isEmpty());
    }

    @Test
    @DisplayName("GET: vsota se zaokroži (0,1 + 0,2 + 0,3 = 0,6)")
    void vsotaSeZaokrozi() {
        when(dao.findByUporabnikIdAndDatumBetweenOrderByDatumDescIdDesc(
                ID_UPORABNIKA, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)))
                .thenReturn(List.of(
                        prihodek(0.1, VirPrihodka.DRUGO, null),
                        prihodek(0.2, VirPrihodka.DRUGO, null),
                        prihodek(0.3, VirPrihodka.DRUGO, null)));

        assertEquals(0.6, controller.getPrihodki(uporabnik, "2026-11").skupaj());
    }

    @Test
    @DisplayName("GET: obdobje meseca se pravilno določi tudi za februar v prestopnem letu")
    void februarVPrestopnemLetu() {
        controller.getPrihodki(uporabnik, "2024-02");

        verify(dao).findByUporabnikIdAndDatumBetweenOrderByDatumDescIdDesc(
                ID_UPORABNIKA, LocalDate.of(2024, 2, 1), LocalDate.of(2024, 2, 29));
    }

    @ParameterizedTest(name = "mesec \"{0}\" je zavrnjen")
    @ValueSource(strings = {"2026-13", "november", "2026/11", "2026-1", "26-11"})
    @DisplayName("GET: mesec v napačni obliki vrne 400 in se baza ne pokliče")
    void neveljavenMesecJeZavrnjen(String mesec) {
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> controller.getPrihodki(uporabnik, mesec));

        assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
        assertEquals("Mesec mora biti v obliki LLLL-MM, npr. 2026-11.", napaka.getReason());
        verifyNoInteractions(dao);
    }

    @ParameterizedTest(name = "mesec \"{0}\" pomeni tekoči mesec")
    @ValueSource(strings = {"", "   "})
    @DisplayName("GET: brez meseca se uporabi tekoči mesec")
    void brezMesecaJeTekociMesec(String mesec) {
        String pred = YearMonth.now().toString();
        PrihodkiDto dto = controller.getPrihodki(uporabnik, mesec);
        String po = YearMonth.now().toString();

        // mejni primer: klic med polnočjo zadnjega dne meseca
        assertTrue(dto.mesec().equals(pred) || dto.mesec().equals(po));
    }
}
