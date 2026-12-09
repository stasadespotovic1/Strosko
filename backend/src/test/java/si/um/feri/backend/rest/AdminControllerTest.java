package si.um.feri.backend.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import si.um.feri.backend.vao.Uporabnik;
import si.um.feri.backend.vao.Vloga;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


class AdminControllerTest {

    private AdminController controller;

    @BeforeEach
    void pripravi() {
        controller = new AdminController(null, null);
    }

    private static Uporabnik uporabnik(int id, Vloga vloga) {
        Uporabnik u = new Uporabnik();
        u.setId(id);
        u.setVloga(vloga);
        return u;
    }


    @Test
    @DisplayName("Navaden uporabnik ne more blokirati računa (403)")
    void navadenUporabnikNimaDostopa() {
        Uporabnik ana = uporabnik(2, Vloga.UPORABNIK);

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> controller.blokiraj(ana, 5));

        assertEquals(HttpStatus.FORBIDDEN, napaka.getStatusCode());
        assertEquals("Do te strani nimate dostopa.", napaka.getReason());
    }

    @Test
    @DisplayName("Administrator ne more blokirati ali izbrisati svojega računa (400)")
    void administratorNeMoreBlokiratiSvojegaRacuna() {
        Uporabnik admin = uporabnik(1, Vloga.ADMINISTRATOR);

        ResponseStatusException blokiranje = assertThrows(ResponseStatusException.class,
                () -> controller.blokiraj(admin, 1));
        ResponseStatusException izbris = assertThrows(ResponseStatusException.class,
                () -> controller.izbrisi(admin, 1));

        assertEquals(HttpStatus.BAD_REQUEST, blokiranje.getStatusCode());
        assertEquals("Svojega računa ne morete blokirati ali izbrisati.", blokiranje.getReason());
        assertEquals(HttpStatus.BAD_REQUEST, izbris.getStatusCode());
    }
}
