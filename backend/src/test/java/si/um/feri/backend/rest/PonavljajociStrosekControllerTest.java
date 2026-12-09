package si.um.feri.backend.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import si.um.feri.backend.dao.KategorijaRepository;
import si.um.feri.backend.dao.PonavljajociStrosekRepository;
import si.um.feri.backend.dao.StrosekRepository;
import si.um.feri.backend.service.PonavljajociStrosekService;
import si.um.feri.backend.vao.Kategorija;
import si.um.feri.backend.vao.PonavljajociStrosek;
import si.um.feri.backend.vao.Uporabnik;

import java.time.YearMonth;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Enotni testi PonavljajociStrosekController (PU8, scenarij A): validacija vnosa,
 * zaščita podatkov drugih uporabnikov in brisanje. Repozitoriji so nadomeščeni z lažnimi objekti.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PonavljajociStrosekController: validacija in napake")
class PonavljajociStrosekControllerTest {

    @Mock
    private PonavljajociStrosekRepository dao;
    @Mock
    private KategorijaRepository kategorijaDao;
    @Mock
    private StrosekRepository strosekDao;
    @Mock
    private PonavljajociStrosekService storitev;
    @Mock
    private Uporabnik uporabnik;

    private PonavljajociStrosekController kontroler;
    private PonavljajociStrosek vnos;
    private Kategorija kategorija;

    // pred vsakim testom: kontroler in veljaven vnos (Netflix, 12,99 €, dan 15, kategorija Zabava)
    @BeforeEach
    void pripravi() {
        kontroler = new PonavljajociStrosekController(dao, kategorijaDao, strosekDao, storitev);

        kategorija = new Kategorija();
        kategorija.setId(5);
        kategorija.setNaziv("Zabava");

        vnos = new PonavljajociStrosek();
        vnos.setOpis("Netflix");
        vnos.setZnesek(12.99);
        vnos.setDanVMesecu(15);
        vnos.setZacetniMesec(YearMonth.parse("2026-12"));
        vnos.setKategorija(kategorija);
    }

    private ResponseStatusException pricakujNapako(Runnable dejanje) {
        return assertThrows(ResponseStatusException.class, dejanje::run);
    }

    @Test
    @DisplayName("veljaven vnos je shranjen kot aktiven in vezan na uporabnika")
    void veljavenVnosJeShranjen() {
        when(kategorijaDao.findByIdAndUporabnikId(anyInt(), anyInt())).thenReturn(Optional.of(kategorija));
        when(dao.save(any(PonavljajociStrosek.class))).thenAnswer(i -> i.getArgument(0));

        ResponseEntity<PonavljajociStrosek> odgovor = kontroler.post(uporabnik, vnos);

        assertEquals(201, odgovor.getStatusCode().value());
        assertTrue(odgovor.getBody().isAktiven());
        assertSame(uporabnik, odgovor.getBody().getUporabnik());
        assertSame(kategorija, odgovor.getBody().getKategorija());
    }

    @Test
    @DisplayName("znesek 0 je zavrnjen z 400 in sporočilom")
    void znesekNicJeZavrnjen() {
        vnos.setZnesek(0);

        ResponseStatusException napaka = pricakujNapako(() -> kontroler.post(uporabnik, vnos));

        assertEquals(400, napaka.getStatusCode().value());
        assertEquals("Znesek mora biti večji od 0.", napaka.getReason());
        verify(dao, never()).save(any(PonavljajociStrosek.class));
    }

    @ParameterizedTest(name = "dan {0} je neveljaven")
    @ValueSource(ints = {0, 32, -5})
    @DisplayName("dan v mesecu izven 1–31 je zavrnjen")
    void neveljavenDanJeZavrnjen(int dan) {
        vnos.setDanVMesecu(dan);

        ResponseStatusException napaka = pricakujNapako(() -> kontroler.post(uporabnik, vnos));

        assertEquals(400, napaka.getStatusCode().value());
        assertEquals("Dan v mesecu mora biti med 1 in 31.", napaka.getReason());
        verify(dao, never()).save(any(PonavljajociStrosek.class));
    }

    @Test
    @DisplayName("vnos brez kategorije je zavrnjen")
    void vnosBrezKategorijeJeZavrnjen() {
        vnos.setKategorija(null);

        ResponseStatusException napaka = pricakujNapako(() -> kontroler.post(uporabnik, vnos));

        assertEquals(400, napaka.getStatusCode().value());
        assertEquals("Izberite kategorijo.", napaka.getReason());
    }

    @Test
    @DisplayName("končni mesec pred začetnim je zavrnjen")
    void koncniMesecPredZacetnimJeZavrnjen() {
        vnos.setKoncniMesec(YearMonth.parse("2026-10"));

        ResponseStatusException napaka = pricakujNapako(() -> kontroler.post(uporabnik, vnos));

        assertEquals(400, napaka.getStatusCode().value());
        assertEquals("Končni mesec ne sme biti pred začetnim.", napaka.getReason());
    }

    @Test
    @DisplayName("kategorija drugega uporabnika je zavrnjena")
    void tujaKategorijaJeZavrnjena() {
        when(kategorijaDao.findByIdAndUporabnikId(anyInt(), anyInt())).thenReturn(Optional.empty());

        ResponseStatusException napaka = pricakujNapako(() -> kontroler.post(uporabnik, vnos));

        assertEquals(400, napaka.getStatusCode().value());
        assertEquals("Kategorija ne obstaja.", napaka.getReason());
        verify(dao, never()).save(any(PonavljajociStrosek.class));
    }

    @Test
    @DisplayName("urejanje tujega ali neobstoječega stroška vrne 404")
    void urejanjeTujegaStroskaVrne404() {
        when(dao.findByIdAndUporabnikId(eq(99), anyInt())).thenReturn(Optional.empty());

        ResponseStatusException napaka = pricakujNapako(() -> kontroler.put(uporabnik, 99, vnos));

        assertEquals(404, napaka.getStatusCode().value());
        verify(dao, never()).save(any(PonavljajociStrosek.class));
    }

    @Test
    @DisplayName("brisanje najprej odveže ustvarjene stroške, nato izbriše predlogo")
    void brisanjeOhraniUstvarjeneStroske() {
        PonavljajociStrosek obstojec = new PonavljajociStrosek();
        obstojec.setId(7);
        when(dao.findByIdAndUporabnikId(anyInt(), anyInt())).thenReturn(Optional.of(obstojec));

        ResponseEntity<Void> odgovor = kontroler.delete(uporabnik, 7);

        assertEquals(204, odgovor.getStatusCode().value());
        InOrder vrstniRed = inOrder(strosekDao, dao);
        vrstniRed.verify(strosekDao).odstraniPovezavo(7); // ustvarjeni stroški ostanejo
        vrstniRed.verify(dao).delete(obstojec);
    }
}
