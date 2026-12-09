package si.um.feri.backend.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import si.um.feri.backend.vao.Uporabnik;
import si.um.feri.backend.vao.Vloga;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminUporabnikDtoTest {

    @Test
    @DisplayName("Podatki za administratorja vsebujejo račun, ne pa gesla")
    void dtoVsebujePodatkeRacunaBrezGesla() {
        Uporabnik bor = new Uporabnik();
        bor.setId(5);
        bor.setIme("Bor Kos");
        bor.setEmail("bor@primer.si");
        bor.setGeslo("$2a$10$zgosceno-geslo");
        bor.setVloga(Vloga.UPORABNIK);
        bor.setBlokiran(true);
        bor.setDatumRegistracije(LocalDate.of(2026, 11, 20));

        AdminUporabnikDto dto = AdminUporabnikDto.iz(bor);

        assertEquals(5, dto.id());
        assertEquals("Bor Kos", dto.ime());
        assertEquals("bor@primer.si", dto.email());
        assertEquals(LocalDate.of(2026, 11, 20), dto.datumRegistracije());
        assertEquals(Vloga.UPORABNIK, dto.vloga());
        assertTrue(dto.blokiran());
        assertFalse(dto.toString().contains("zgosceno-geslo"));
    }
}
