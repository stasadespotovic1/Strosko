package si.um.feri.backend.service;

import org.junit.jupiter.api.Test;
import si.um.feri.backend.vao.PonavljajociStrosek;
import si.um.feri.backend.vao.Strosek;

import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;

class PonavljajociStrosekTest {

    private PonavljajociStrosek predloga(int dan, String zacetni, String koncni) {
        PonavljajociStrosek p = new PonavljajociStrosek();
        p.setOpis("Netflix");
        p.setZnesek(12.99);
        p.setDanVMesecu(dan);
        p.setZacetniMesec(YearMonth.parse(zacetni));
        p.setKoncniMesec(koncni == null ? null : YearMonth.parse(koncni));
        return p;
    }

    @Test
    void zapadeSamoNaIzbraniDan() {
        PonavljajociStrosek p = predloga(15, "2026-12", null);
        assertTrue(p.zapadeNaDan(LocalDate.of(2026, 12, 15)));
        assertFalse(p.zapadeNaDan(LocalDate.of(2026, 12, 14)));
    }

    @Test
    void dan31VKrajsemMesecuZapadeZadnjiDan() {
        PonavljajociStrosek p = predloga(31, "2027-01", null);
        assertTrue(p.zapadeNaDan(LocalDate.of(2027, 2, 28)));
        assertFalse(p.zapadeNaDan(LocalDate.of(2027, 2, 27)));
    }

    @Test
    void ustavljenNeZapade() {
        PonavljajociStrosek p = predloga(15, "2099-12", null);
        p.ustavi();
        assertFalse(p.zapadeNaDan(LocalDate.of(2099, 12, 15)));
        p.nadaljuj();
        assertTrue(p.zapadeNaDan(LocalDate.of(2099, 12, 15)));
    }

    @Test
    void nadaljevanjePreskociUstavljeneMeseceInOhraniZacetek() {
        YearMonth tekoci = YearMonth.now();
        PonavljajociStrosek p = predloga(31, tekoci.minusMonths(4).toString(), tekoci.minusMonths(1).toString());
        p.ustavi();
        p.nadaljuj();
        assertEquals(tekoci.minusMonths(4), p.getZacetniMesec());
        assertEquals(tekoci.minusMonths(1), p.getZadnjiObdelanMesec());
    }

    @Test
    void zapadeSamoZnotrajObdobja() {
        PonavljajociStrosek p = predloga(15, "2026-12", "2027-01");
        assertFalse(p.zapadeNaDan(LocalDate.of(2026, 11, 15)));
        assertTrue(p.zapadeNaDan(LocalDate.of(2027, 1, 15)));
        assertFalse(p.zapadeNaDan(LocalDate.of(2027, 2, 15)));
    }

    @Test
    void ustvarjenStrosekJeOznacenKotSamodejen() {
        PonavljajociStrosek p = predloga(15, "2026-12", null);
        Strosek s = p.ustvariStrosek(LocalDate.of(2026, 12, 15));
        assertEquals("Netflix", s.getOpis());
        assertEquals(12.99, s.getZnesek());
        assertEquals(LocalDate.of(2026, 12, 15), s.getDatum());
        assertTrue(s.isSamodejnoVnesen());
    }
}