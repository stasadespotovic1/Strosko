package si.um.feri.backend.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import si.um.feri.backend.dao.SejaRepository;
import si.um.feri.backend.dao.UporabnikRepository;
import si.um.feri.backend.dto.AdminUporabnikDto;
import si.um.feri.backend.vao.Uporabnik;
import si.um.feri.backend.vao.Vloga;

import java.util.List;
import java.util.logging.Logger;

/** PU10 Upravljanje uporabnikov – dostopno samo administratorju. */
@RestController
@RequestMapping("/admin/uporabniki")
public class AdminController {

    private static final Logger log = Logger.getLogger(AdminController.class.toString());

    private final UporabnikRepository dao;
    private final SejaRepository sejaDao;

    public AdminController(UporabnikRepository dao, SejaRepository sejaDao) {
        this.dao = dao;
        this.sejaDao = sejaDao;
    }

    private static void preveriAdmina(Uporabnik u) {
        if (u.getVloga() != Vloga.ADMINISTRATOR) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Do te strani nimate dostopa.");
        }
    }

    // administrator ne sme blokirati ali izbrisati samega sebe (PU10 4c)
    private static void preveriNiSam(Uporabnik admin, int id) {
        if (admin.getId() == id) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Svojega računa ne morete blokirati ali izbrisati.");
        }
    }

    private Uporabnik najdi(int id) {
        return dao.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Uporabnik ne obstaja."));
    }

    @GetMapping
    public List<AdminUporabnikDto> getUporabniki(@RequestAttribute(AuthInterceptor.ATRIBUT_UPORABNIK) Uporabnik admin,
                                                 @RequestParam(required = false) String iskanje) {
        preveriAdmina(admin);
        List<Uporabnik> uporabniki = (iskanje == null || iskanje.isBlank())
                ? dao.findAllByOrderByImeAsc()
                : dao.isci(UporabnikRepository.escapeLike(iskanje.trim()));
        return uporabniki.stream().map(AdminUporabnikDto::iz).toList();
    }

    @PutMapping("/{id}/blokiraj")
    public AdminUporabnikDto blokiraj(@RequestAttribute(AuthInterceptor.ATRIBUT_UPORABNIK) Uporabnik admin,
                                      @PathVariable int id) {
        preveriAdmina(admin);
        preveriNiSam(admin, id);
        Uporabnik u = najdi(id);
        u.setBlokiran(true);
        dao.save(u);
        // blokiran uporabnik je takoj odjavljen z vseh naprav; podatki ostanejo
        sejaDao.izbrisiVseZaUporabnika(id);
        log.info("Administrator " + admin.getId() + " je blokiral uporabnika " + id);
        return AdminUporabnikDto.iz(u);
    }

    @PutMapping("/{id}/odblokiraj")
    public AdminUporabnikDto odblokiraj(@RequestAttribute(AuthInterceptor.ATRIBUT_UPORABNIK) Uporabnik admin,
                                        @PathVariable int id) {
        preveriAdmina(admin);
        Uporabnik u = najdi(id);
        u.setBlokiran(false);
        dao.save(u);
        log.info("Administrator " + admin.getId() + " je odblokiral uporabnika " + id);
        return AdminUporabnikDto.iz(u);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> izbrisi(@RequestAttribute(AuthInterceptor.ATRIBUT_UPORABNIK) Uporabnik admin,
                                        @PathVariable int id) {
        preveriAdmina(admin);
        preveriNiSam(admin, id);
        Uporabnik u = najdi(id);
        // stroški, kategorije, seje in opozorila se izbrišejo v bazi (@OnDelete CASCADE)
        dao.delete(u);
        log.info("Administrator " + admin.getId() + " je izbrisal uporabnika " + id);
        return ResponseEntity.noContent().build();
    }
}
