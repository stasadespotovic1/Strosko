package si.um.feri.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import si.um.feri.backend.dao.SejaRepository;
import si.um.feri.backend.dao.UporabnikRepository;
import si.um.feri.backend.vao.Uporabnik;
import si.um.feri.backend.vao.Vloga;

import java.time.LocalDate;
import java.util.Locale;
import java.util.logging.Logger;

/**
 * Ob zagonu zagotovi administratorski račun iz nastavitev ADMIN_EMAIL / ADMIN_GESLO (backend/.env).
 * Registracija vedno ustvari navadnega uporabnika, zato je to edini način, kako dobiti administratorja.
 */
@Component
public class AdminInicializacija implements ApplicationRunner {

    private static final Logger log = Logger.getLogger(AdminInicializacija.class.toString());

    private final UporabnikRepository dao;
    private final SejaRepository sejaDao;
    private final PasswordEncoder encoder;
    private final String email;
    private final String geslo;
    private final String ime;

    public AdminInicializacija(UporabnikRepository dao, SejaRepository sejaDao, PasswordEncoder encoder,
                               @Value("${ADMIN_EMAIL:}") String email,
                               @Value("${ADMIN_GESLO:}") String geslo,
                               @Value("${ADMIN_IME:Administrator}") String ime) {
        this.dao = dao;
        this.sejaDao = sejaDao;
        this.encoder = encoder;
        this.email = email;
        this.geslo = geslo;
        this.ime = ime.isBlank() ? "Administrator" : ime.trim();
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || geslo.isBlank()) return;
        String normaliziran = email.trim().toLowerCase(Locale.ROOT);

        Uporabnik u = dao.findByEmail(normaliziran).orElse(null);
        if (u == null) {
            u = new Uporabnik();
            u.setIme(ime);
            u.setEmail(normaliziran);
            u.setGeslo(encoder.encode(geslo));
            u.setDatumRegistracije(LocalDate.now());
            u.setVloga(Vloga.ADMINISTRATOR);
            dao.save(u);
            log.info("Ustvarjen administratorski račun " + normaliziran);
        } else if (u.getVloga() != Vloga.ADMINISTRATOR) {
            // račun je lahko kdorkoli prej registriral sam, zato prevzame nastavljeno geslo (ne geslo registranta)
            u.setVloga(Vloga.ADMINISTRATOR);
            u.setGeslo(encoder.encode(geslo));
            u.setBlokiran(false);
            dao.save(u);
            // stare seje registranta bi sicer dobile administratorske pravice
            sejaDao.izbrisiVseZaUporabnika(u.getId());
            log.warning("Obstoječ račun " + normaliziran + " je dobil vlogo administratorja in geslo iz ADMIN_GESLO");
        }
    }
}
