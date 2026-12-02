package si.um.feri.backend.rest;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import si.um.feri.backend.vao.Prihodek;
import si.um.feri.backend.vao.VirPrihodka;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PrihodekControllerTest {

    private static Prihodek veljaven() {
        Prihodek p = new Prihodek();
        p.setZnesek(250.0);
        p.setDatum(LocalDate.of(2026, 11, 5));
        p.setVir(VirPrihodka.STIPENDIJA);
        p.setOpis("Štipendija za november");
        return p;
    }

    private static ResponseStatusException zavrnjen(Prihodek p) {
        return assertThrows(ResponseStatusException.class, () -> PrihodekController.preveriVnos(p));
    }

    @Test
    void veljavenVnosJeSprejet() {
        assertDoesNotThrow(() -> PrihodekController.preveriVnos(veljaven()));
    }

    @Test
    void opisJeNeobvezen() {
        Prihodek p = veljaven();
        p.setOpis(null);
        assertDoesNotThrow(() -> PrihodekController.preveriVnos(p));
    }

    @Test
    void znesekNulaNegativenAliNiStevilkaJeZavrnjen() {
        for (double znesek : new double[]{0, -5, -0.01, 0.001, Double.NaN, Double.POSITIVE_INFINITY}) {
            Prihodek p = veljaven();
            p.setZnesek(znesek);
            ResponseStatusException e = zavrnjen(p);
            assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
            assertEquals("Znesek mora biti večji od 0.", e.getReason());
        }
    }

    @Test
    void manjkajociDatumJeZavrnjen() {
        Prihodek p = veljaven();
        p.setDatum(null);
        assertEquals("Datum je obvezen.", zavrnjen(p).getReason());
    }

    @Test
    void manjkajociVirJeZavrnjen() {
        Prihodek p = veljaven();
        p.setVir(null);
        assertEquals("Vir prihodka je obvezen.", zavrnjen(p).getReason());
    }

    @Test
    void predolgOpisJeZavrnjen() {
        Prihodek p = veljaven();
        p.setOpis("x".repeat(PrihodekController.MAKS_DOLZINA_OPISA + 1));
        assertEquals(HttpStatus.BAD_REQUEST, zavrnjen(p).getStatusCode());
    }

    @Test
    void opisTocnoNaMejiJeSprejet() {
        Prihodek p = veljaven();
        p.setOpis("x".repeat(PrihodekController.MAKS_DOLZINA_OPISA));
        assertDoesNotThrow(() -> PrihodekController.preveriVnos(p));
    }

    @Test
    void vsotaSeZaokrozi() {
        assertEquals(0.6, PrihodekController.zaokrozi(0.1 + 0.2 + 0.3));
        assertEquals(10.01, PrihodekController.zaokrozi(10.0099));
    }
}
