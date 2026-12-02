package si.um.feri.backend.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import si.um.feri.backend.dao.PrihodekRepository;
import si.um.feri.backend.dto.PrihodkiDto;
import si.um.feri.backend.vao.Prihodek;
import si.um.feri.backend.vao.Uporabnik;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

// PU4 – Vnos prihodka
@RestController
@RequestMapping("/prihodki")
public class PrihodekController {

    private static final Logger log = Logger.getLogger(PrihodekController.class.toString());

    static final int MAKS_DOLZINA_OPISA = 255;

    private final PrihodekRepository dao;

    public PrihodekController(PrihodekRepository dao) {
        this.dao = dao;
    }

    // znesek > 0, datum in vir obvezna, opis (neobvezen) ima omejeno dolžino
    static void preveriVnos(Prihodek p) {
        if (zaokrozi(p.getZnesek()) <= 0 || Double.isNaN(p.getZnesek()) || Double.isInfinite(p.getZnesek())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Znesek mora biti večji od 0.");
        }
        if (p.getDatum() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datum je obvezen.");
        }
        if (p.getVir() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vir prihodka je obvezen.");
        }
        if (p.getOpis() != null && p.getOpis().trim().length() > MAKS_DOLZINA_OPISA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Opis je predolg (največ " + MAKS_DOLZINA_OPISA + " znakov).");
        }
    }

    static double zaokrozi(double vsota) {
        return Math.round(vsota * 100) / 100.0;
    }

    @PostMapping
    public ResponseEntity<Prihodek> postPrihodek(@RequestAttribute(AuthInterceptor.ATRIBUT_UPORABNIK) Uporabnik u,
                                                 @RequestBody Prihodek prihodek) {
        log.info("Dodajanje prihodka, vir " + prihodek.getVir());
        preveriVnos(prihodek);
        prihodek.setId(0);
        prihodek.setUporabnik(u);
        prihodek.setZnesek(zaokrozi(prihodek.getZnesek()));
        prihodek.setOpis(prihodek.getOpis() == null ? null : prihodek.getOpis().trim());
        return ResponseEntity.status(HttpStatus.CREATED).body(dao.save(prihodek));
    }

    @GetMapping
    public PrihodkiDto getPrihodki(@RequestAttribute(AuthInterceptor.ATRIBUT_UPORABNIK) Uporabnik u,
                                   @RequestParam(required = false) String mesec) {
        YearMonth ym = (mesec == null || mesec.isBlank()) ? YearMonth.now() : preberiMesec(mesec);
        List<Prihodek> prihodki = dao.findByUporabnikIdAndDatumBetweenOrderByDatumDescIdDesc(
                u.getId(), ym.atDay(1), ym.atEndOfMonth());
        double skupaj = zaokrozi(prihodki.stream().mapToDouble(Prihodek::getZnesek).sum());
        return new PrihodkiDto(ym.toString(), skupaj, prihodki);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Prihodek> putPrihodek(@RequestAttribute(AuthInterceptor.ATRIBUT_UPORABNIK) Uporabnik u,
                                                @PathVariable int id, @RequestBody Prihodek novi) {
        preveriVnos(novi);
        return dao.findByIdAndUporabnikId(id, u.getId()).map(p -> {
            p.setZnesek(zaokrozi(novi.getZnesek()));
            p.setDatum(novi.getDatum());
            p.setVir(novi.getVir());
            p.setOpis(novi.getOpis() == null ? null : novi.getOpis().trim());
            return ResponseEntity.ok(dao.save(p));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePrihodek(@RequestAttribute(AuthInterceptor.ATRIBUT_UPORABNIK) Uporabnik u,
                                               @PathVariable int id) {
        Optional<Prihodek> p = dao.findByIdAndUporabnikId(id, u.getId());
        if (p.isEmpty()) return ResponseEntity.notFound().build();
        dao.delete(p.get());
        return ResponseEntity.noContent().build();
    }

    private YearMonth preberiMesec(String mesec) {
        try {
            return YearMonth.parse(mesec.trim());
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mesec mora biti v obliki LLLL-MM, npr. 2026-11.");
        }
    }
}
