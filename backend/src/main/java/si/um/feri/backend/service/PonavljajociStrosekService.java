package si.um.feri.backend.service;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import si.um.feri.backend.dao.PonavljajociStrosekRepository;
import si.um.feri.backend.dao.StrosekRepository;
import si.um.feri.backend.vao.PonavljajociStrosek;
import si.um.feri.backend.vao.Strosek;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * PU8, scenarij B: iz aktivnih ponavljajočih se stroškov ustvari navadne stroške za vse mesece do danes,
 * za katere še ne obstajajo (zapadli ta dan, zamujeni ob izklopljenem strežniku), in zanje izvede PU6.
 */
@Service
public class PonavljajociStrosekService {

    private static final Logger log = Logger.getLogger(PonavljajociStrosekService.class.toString());

    private final PonavljajociStrosekRepository dao;
    private final StrosekRepository strosekDao;
    private final PreverjanjeBudgetaService preverjanje;

    public PonavljajociStrosekService(PonavljajociStrosekRepository dao,
                                      StrosekRepository strosekDao,
                                      PreverjanjeBudgetaService preverjanje) {
        this.dao = dao;
        this.strosekDao = strosekDao;
        this.preverjanje = preverjanje;
    }

    /** Vsak dan ob 00:05 in ob zagonu strežnika (zamujeni vnosi). */
    @Scheduled(cron = "0 5 0 * * *")
    @EventListener(ApplicationReadyEvent.class)
    public void dnevniZagon() {
        int n = 0;
        for (PonavljajociStrosek p : dao.findByAktivenTrue()) {
            n += ustvariZapadle(p, LocalDate.now());
        }
        log.info("Samodejno ustvarjeni stroški: " + n);
    }

    public int ustvariZapadleZaUporabnika(int uporabnikId, LocalDate danes) {
        int n = 0;
        for (PonavljajociStrosek p : dao.findByUporabnikIdAndAktivenTrue(uporabnikId)) {
            n += ustvariZapadle(p, danes);
        }
        return n;
    }

    synchronized int ustvariZapadle(PonavljajociStrosek p, LocalDate danes) {
        try {
            int n = 0;
            YearMonth zadnji = YearMonth.from(danes);
            if (p.getKoncniMesec() != null && p.getKoncniMesec().isBefore(zadnji)) {
                zadnji = p.getKoncniMesec();
            }
            YearMonth prvi = p.getZacetniMesec();
            YearMonth obdelan = p.getZadnjiObdelanMesec();
            if (obdelan != null && !obdelan.isBefore(prvi)) {
                prvi = obdelan.plusMonths(1);
            }
            for (YearMonth mesec = prvi; !mesec.isAfter(zadnji); mesec = mesec.plusMonths(1)) {
                LocalDate datum = p.datumZaMesec(mesec);
                if (datum.isAfter(danes)) break;
                if (!strosekDao.existsByPonavljajociStrosekIdAndDatumBetween(p.getId(), mesec.atDay(1), mesec.atEndOfMonth())) {
                    Strosek s = p.ustvariStrosek(datum);
                    strosekDao.save(s);
                    preverjanje.preveri(p.getUporabnik(), datum);
                    n++;
                }
                p.setZadnjiObdelanMesec(mesec);
                dao.save(p);
            }
            return n;
        } catch (RuntimeException e) {
            // napaka pri enem stroških ne ustavi ostalih; poskus se ponovi ob naslednji izvedbi
            log.log(Level.WARNING, "Samodejni vnos ni uspel za ponavljajoči se strošek " + p.getId(), e);
            return 0;
        }
    }
}