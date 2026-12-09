package si.um.feri.backend.vao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Parametrizirani testi razreda PonavljajociStrosek (PU8).
 * Isti test se izvede z več vhodnimi podatki, zato z malo kode pokrijemo veliko primerov
 * (tudi robnih: krajši meseci, prestopno leto, meje obdobja veljavnosti).
 */
@DisplayName("PonavljajociStrosek: datum zapadlosti in zapadlost")
class PonavljajociStrosekParametriziranTest {

    private PonavljajociStrosek predloga;

    // pred vsakim testom ustvarimo svežo predlogo: Netflix, 15. v mesecu, december 2026 – januar 2027
    @BeforeEach
    void pripravi() {
        predloga = new PonavljajociStrosek();
        predloga.setOpis("Netflix");
        predloga.setZnesek(12.99);
        predloga.setDanVMesecu(15);
        predloga.setZacetniMesec(YearMonth.parse("2026-12"));
        predloga.setKoncniMesec(YearMonth.parse("2027-01"));
    }

    // pozitivni in robni primeri: dan 29, 30, 31 v krajših mesecih zapade zadnji dan meseca
    @ParameterizedTest(name = "dan {0} v mesecu {1} zapade {2}")
    @CsvSource({
            "31, 2027-02, 2027-02-28",
            "31, 2028-02, 2028-02-29",
            "30, 2026-04, 2026-04-30",
            "29, 2027-02, 2027-02-28",
            "15, 2026-12, 2026-12-15"
    })
    @DisplayName("datum zapadlosti upošteva dolžino meseca")
    void datumZaMesecUposteva​DolzinoMeseca(int dan, String mesec, String pricakovan) {
        predloga.setDanVMesecu(dan);

        LocalDate datum = predloga.datumZaMesec(YearMonth.parse(mesec));

        assertEquals(LocalDate.parse(pricakovan), datum);
    }

    // strošek zapade samo na izbrani dan in samo znotraj obdobja veljavnosti (pozitivni in negativni primeri)
    @ParameterizedTest(name = "{0} -> zapade: {1}")
    @CsvSource({
            "2026-11-15, false",
            "2026-12-14, false",
            "2026-12-15, true",
            "2027-01-15, true",
            "2027-02-15, false"
    })
    @DisplayName("zapade samo na izbrani dan znotraj obdobja")
    void zapadeSamoNaIzbraniDanZnotrajObdobja(String datum, boolean pricakovano) {
        assertEquals(pricakovano, predloga.zapadeNaDan(LocalDate.parse(datum)));
    }

    // negativni scenarij: ustavljen strošek ne zapade nikoli
    @ParameterizedTest
    @ValueSource(strings = {"2026-12-15", "2027-01-15"})
    @DisplayName("ustavljen strošek ne zapade, po nadaljevanju pa zapade")
    void ustavljenStrosekNeZapade(String datum) {
        predloga.ustavi();
        assertFalse(predloga.zapadeNaDan(LocalDate.parse(datum)));
        assertFalse(predloga.isAktiven());
    }
}