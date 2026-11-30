package si.um.feri.backend.dto;

import si.um.feri.backend.vao.Uporabnik;
import si.um.feri.backend.vao.Vloga;

import java.time.LocalDate;

/** Podatki o računu za administratorja – brez gesla in finančnih podatkov. */
public record AdminUporabnikDto(int id, String ime, String email, LocalDate datumRegistracije,
                                Vloga vloga, boolean blokiran) {

    public static AdminUporabnikDto iz(Uporabnik u) {
        return new AdminUporabnikDto(u.getId(), u.getIme(), u.getEmail(), u.getDatumRegistracije(),
                u.getVloga(), u.isBlokiran());
    }
}
