package si.um.feri.backend.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.um.feri.backend.dao.PonavljajociStrosekRepository;
import si.um.feri.backend.dao.StrosekRepository;
import si.um.feri.backend.vao.PonavljajociStrosek;
import si.um.feri.backend.vao.Strosek;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Enotni testi storitve PonavljajociStrosekService (PU8, scenarij B: samodejni vnos).
 * Baza in preverjanje budgeta sta nadomeščena z lažnimi objekti (Mockito), zato test preverja
 * samo logiko storitve: kateri stroški se ustvarijo in kdaj se ne.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PonavljajociStrosekService: samodejno ustvarjanje stroškov")
class PonavljajociStrosekServiceTest {

    @Mock
    private PonavljajociStrosekRepository dao;

    @Mock
    private StrosekRepository strosekDao;

    @Mock
    private PreverjanjeBudgetaService preverjanje;

    @InjectMocks
    private PonavljajociStrosekService storitev;

    // lovi argumente, s katerimi je bil klican strosekDao.save(...)
    @Captor
    private ArgumentCaptor<Strosek> strosekCaptor;

    private PonavljajociStrosek predloga(int dan, String zacetni) {
        PonavljajociStrosek p = new PonavljajociStrosek();
        p.setOpis("Netflix");
        p.setZnesek(12.99);
        p.setDanVMesecu(dan);
        p.setZacetniMesec(YearMonth.parse(zacetni));
        return p;
    }

    @Test
    @DisplayName("ustvari strošek za vsak zamujeni mesec do danes in vsakič preveri budget")
    void ustvariStrosekZaVsakZamujeniMesec() {
        PonavljajociStrosek p = predloga(15, "2026-10");

        int ustvarjenih = storitev.ustvariZapadle(p, LocalDate.of(2026, 12, 20));

        assertEquals(3, ustvarjenih); // oktober, november, december
        verify(strosekDao, times(3)).save(any(Strosek.class));
        verify(preverjanje, times(3)).preveri(any(), any(LocalDate.class)); // PU6 po vsakem vnosu
    }

    @Test
    @DisplayName("ne ustvari drugega stroška, če za mesec že obstaja (brez podvajanja)")
    void neUstvariPodvojenegaStroska() {
        PonavljajociStrosek p = predloga(15, "2026-12");
        when(strosekDao.existsByPonavljajociStrosekIdAndDatumBetween(anyInt(), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(true);

        int ustvarjenih = storitev.ustvariZapadle(p, LocalDate.of(2026, 12, 20));

        assertEquals(0, ustvarjenih);
        verify(strosekDao, never()).save(any(Strosek.class));
        verifyNoInteractions(preverjanje);
    }

    @Test
    @DisplayName("ne ustvari stroška pred dnevom zapadlosti")
    void neUstvariPredZapadlostjo() {
        PonavljajociStrosek p = predloga(15, "2026-12");

        int ustvarjenih = storitev.ustvariZapadle(p, LocalDate.of(2026, 12, 10));

        assertEquals(0, ustvarjenih);
        verify(strosekDao, never()).save(any(Strosek.class));
    }

    @Test
    @DisplayName("dan 31 v februarju: strošek zapade 28., ustvarjen je kot samodejno vnesen")
    void dan31VFebruarjuZapadeZadnjiDan() {
        PonavljajociStrosek p = predloga(31, "2027-01");

        int ustvarjenih = storitev.ustvariZapadle(p, LocalDate.of(2027, 3, 5));

        assertEquals(2, ustvarjenih); // januar in februar; marec (31.) še ni zapadel
        verify(strosekDao, times(2)).save(strosekCaptor.capture());
        List<Strosek> ustvarjeni = strosekCaptor.getAllValues();
        assertEquals(LocalDate.of(2027, 1, 31), ustvarjeni.get(0).getDatum());
        assertEquals(LocalDate.of(2027, 2, 28), ustvarjeni.get(1).getDatum());
        assertTrue(ustvarjeni.stream().allMatch(Strosek::isSamodejnoVnesen));
    }

    @Test
    @DisplayName("napaka pri shranjevanju ne podre storitve in ne sproži preverjanja budgeta")
    void napakaPriShranjevanjuSeObravnava() {
        PonavljajociStrosek p = predloga(15, "2026-12");
        doThrow(new RuntimeException("baza ni dosegljiva")).when(strosekDao).save(any(Strosek.class));

        int ustvarjenih = assertDoesNotThrow(() -> storitev.ustvariZapadle(p, LocalDate.of(2026, 12, 20)));

        assertEquals(0, ustvarjenih);
        verify(preverjanje, never()).preveri(any(), any(LocalDate.class));
    }
}