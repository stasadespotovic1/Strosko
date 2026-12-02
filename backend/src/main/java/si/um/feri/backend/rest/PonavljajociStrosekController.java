package si.um.feri.backend.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import si.um.feri.backend.dao.KategorijaRepository;
import si.um.feri.backend.dao.PonavljajociStrosekRepository;
import si.um.feri.backend.dao.StrosekRepository;
import si.um.feri.backend.vao.Kategorija;
import si.um.feri.backend.vao.PonavljajociStrosek;
import si.um.feri.backend.vao.Uporabnik;

import si.um.feri.backend.service.PonavljajociStrosekService;
import java.time.LocalDate;

import java.util.List;
import java.util.logging.Logger;

@RestController
@RequestMapping("/ponavljajoci-stroski")
public class PonavljajociStrosekController {

    private static final Logger log = Logger.getLogger(PonavljajociStrosekController.class.toString());

    private final PonavljajociStrosekRepository dao;
    private final KategorijaRepository kategorijaDao;
    private final StrosekRepository strosekDao;
    private final PonavljajociStrosekService storitev;

    public PonavljajociStrosekController(PonavljajociStrosekRepository dao,
                                         KategorijaRepository kategorijaDao,
                                         StrosekRepository strosekDao,
                                         PonavljajociStrosekService storitev) {
        this.dao = dao;
        this.kategorijaDao = kategorijaDao;
        this.strosekDao = strosekDao;
        this.storitev = storitev;
    }

    private static ResponseStatusException napaka(HttpStatus status, String sporocilo) {
        return new ResponseStatusException(status, sporocilo);
    }

    private void preveriVnos(PonavljajociStrosek p) {
        if (p.getOpis() == null || p.getOpis().isBlank()) {
            throw napaka(HttpStatus.BAD_REQUEST, "Opis je obvezen.");
        }
        if (p.getZnesek() <= 0) {
            throw napaka(HttpStatus.BAD_REQUEST, "Znesek mora biti večji od 0.");
        }
        if (p.getDanVMesecu() < 1 || p.getDanVMesecu() > 31) {
            throw napaka(HttpStatus.BAD_REQUEST, "Dan v mesecu mora biti med 1 in 31.");
        }
        if (p.getKategorija() == null) {
            throw napaka(HttpStatus.BAD_REQUEST, "Izberite kategorijo.");
        }
        if (p.getZacetniMesec() == null) {
            throw napaka(HttpStatus.BAD_REQUEST, "Začetni mesec je obvezen.");
        }
        // npr. 0202-12 namesto 2026-12 bi ustvaril strošek za vsak mesec od takrat
        if (p.getZacetniMesec().getYear() < 2000) {
            throw napaka(HttpStatus.BAD_REQUEST, "Začetni mesec ni veljaven.");
        }
        if (p.getKoncniMesec() != null && p.getKoncniMesec().isBefore(p.getZacetniMesec())) {
            throw napaka(HttpStatus.BAD_REQUEST, "Končni mesec ne sme biti pred začetnim.");
        }
    }

    // dovoljena je samo kategorija, ki pripada istemu uporabniku
    private void nastaviKategorijo(PonavljajociStrosek p, Uporabnik u) {
        Kategorija k = kategorijaDao.findByIdAndUporabnikId(p.getKategorija().getId(), u.getId())
                .orElseThrow(() -> napaka(HttpStatus.BAD_REQUEST, "Kategorija ne obstaja."));
        p.setKategorija(k);
    }

    private PonavljajociStrosek najdi(Uporabnik u, int id) {
        return dao.findByIdAndUporabnikId(id, u.getId())
                .orElseThrow(() -> napaka(HttpStatus.NOT_FOUND, "Ponavljajoči se strošek ne obstaja."));
    }

    @GetMapping
    public List<PonavljajociStrosek> getVsi(@RequestAttribute(AuthInterceptor.ATRIBUT_UPORABNIK) Uporabnik u) {
        return dao.findByUporabnikIdOrderByOpisAsc(u.getId());
    }

    @PostMapping
    public ResponseEntity<PonavljajociStrosek> post(@RequestAttribute(AuthInterceptor.ATRIBUT_UPORABNIK) Uporabnik u,
                                                    @RequestBody PonavljajociStrosek p) {
        log.info("Dodajanje ponavljajočega se stroška " + p.getOpis());
        preveriVnos(p);
        p.setId(0);
        p.setUporabnik(u);
        p.setAktiven(true);
        nastaviKategorijo(p, u);
        return ResponseEntity.status(HttpStatus.CREATED).body(dao.save(p));
    }

    @PutMapping("/{id}")
    public PonavljajociStrosek put(@RequestAttribute(AuthInterceptor.ATRIBUT_UPORABNIK) Uporabnik u,
                                   @PathVariable int id, @RequestBody PonavljajociStrosek novi) {
        PonavljajociStrosek p = najdi(u, id);
        preveriVnos(novi);
        nastaviKategorijo(novi, u);
        p.setOpis(novi.getOpis());
        p.setZnesek(novi.getZnesek());
        p.setDanVMesecu(novi.getDanVMesecu());
        p.setZacetniMesec(novi.getZacetniMesec());
        p.setKoncniMesec(novi.getKoncniMesec());
        p.setKategorija(novi.getKategorija());
        return dao.save(p);
    }

    @PutMapping("/{id}/ustavi")
    public PonavljajociStrosek ustavi(@RequestAttribute(AuthInterceptor.ATRIBUT_UPORABNIK) Uporabnik u,
                                      @PathVariable int id) {
        PonavljajociStrosek p = najdi(u, id);
        p.ustavi();
        return dao.save(p);
    }

    @PutMapping("/{id}/nadaljuj")
    public PonavljajociStrosek nadaljuj(@RequestAttribute(AuthInterceptor.ATRIBUT_UPORABNIK) Uporabnik u,
                                        @PathVariable int id) {
        PonavljajociStrosek p = najdi(u, id);
        p.nadaljuj();
        return dao.save(p);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@RequestAttribute(AuthInterceptor.ATRIBUT_UPORABNIK) Uporabnik u,
                                       @PathVariable int id) {
        PonavljajociStrosek p = najdi(u, id);
        strosekDao.odstraniPovezavo(p.getId()); // že ustvarjeni stroški ostanejo
        dao.delete(p);
        return ResponseEntity.noContent().build();
    }
    
    // ob odprtju aplikacije in po shranjevanju: ustvari zapadle stroške (PU8, scenarij B)
    @PostMapping("/preveri")
    public ResponseEntity<Void> preveri(@RequestAttribute(AuthInterceptor.ATRIBUT_UPORABNIK) Uporabnik u) {
        storitev.ustvariZapadleZaUporabnika(u.getId(), LocalDate.now());
        return ResponseEntity.noContent().build();
    }
}