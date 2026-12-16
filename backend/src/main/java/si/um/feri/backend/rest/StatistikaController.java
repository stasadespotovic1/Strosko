package si.um.feri.backend.rest;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import si.um.feri.backend.dao.StrosekRepository;
import si.um.feri.backend.dto.KategorijaStatistike;
import si.um.feri.backend.dto.MesecStatistike;
import si.um.feri.backend.dto.StatistikaDto;
import si.um.feri.backend.vao.Strosek;
import si.um.feri.backend.vao.Uporabnik;

import java.text.Collator;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;

// US-08 – Statistične analize porabe (razširitev PU5 na poljubno obdobje)
@RestController
@RequestMapping("/statistika")
public class StatistikaController {

    static final int PRIVZETO_MESECEV = 6;
    static final int MAKS_MESECEV = 24;
    static final String BREZ_KATEGORIJE = "Brez kategorije";

    // po znesku padajoče, pri enakem znesku po abecedi (slovenska); "Brez kategorije" je vedno zadnja
    static final Comparator<KategorijaStatistike> VRSTNI_RED_KATEGORIJ = Comparator
            .comparing((KategorijaStatistike k) -> k.kategorijaId() == null)
            .thenComparing(KategorijaStatistike::skupaj, Comparator.reverseOrder())
            .thenComparing(KategorijaStatistike::naziv, Collator.getInstance(Locale.forLanguageTag("sl")));

    private final StrosekRepository strosekDao;

    public StatistikaController(StrosekRepository strosekDao) {
        this.strosekDao = strosekDao;
    }

    // brez parametrov: zadnjih 6 mesecev, vključno s tekočim
    @GetMapping
    public StatistikaDto getStatistika(@RequestAttribute(AuthInterceptor.ATRIBUT_UPORABNIK) Uporabnik u,
                                       @RequestParam(required = false) String od,
                                       @RequestParam(name = "do", required = false) String doMeseca) {
        YearMonth konec = prazen(doMeseca) ? YearMonth.now() : preberiMesec(doMeseca);
        YearMonth zacetek = prazen(od) ? konec.minusMonths(PRIVZETO_MESECEV - 1) : preberiMesec(od);
        preveriObdobje(zacetek, konec);
        List<Strosek> stroski = strosekDao.findByUporabnikIdAndDatumBetween(
                u.getId(), zacetek.atDay(1), konec.atEndOfMonth());
        return izracunaj(zacetek, konec, stroski);
    }

    // vrne število mesecev v obdobju (oba meseca sta vključena)
    static int preveriObdobje(YearMonth zacetek, YearMonth konec) {
        if (zacetek.isAfter(konec)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Začetni mesec ne sme biti po končnem.");
        }
        long stMesecev = ChronoUnit.MONTHS.between(zacetek, konec) + 1;
        if (stMesecev > MAKS_MESECEV) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Obdobje je lahko dolgo največ " + MAKS_MESECEV + " mesecev.");
        }
        return (int) stMesecev;
    }

    // združevanje po mesecih in kategorijah poteka v Javi, zato poizvedba ne potrebuje datumskih funkcij baze
    static StatistikaDto izracunaj(YearMonth zacetek, YearMonth konec, List<Strosek> stroski) {
        int stMesecev = preveriObdobje(zacetek, konec);

        // vsi meseci obdobja, tudi tisti brez stroškov (0)
        Map<YearMonth, Double> poMesecih = new LinkedHashMap<>();
        for (YearMonth m = zacetek; !m.isAfter(konec); m = m.plusMonths(1)) {
            poMesecih.put(m, 0.0);
        }
        // ključ je id kategorije, null pomeni "Brez kategorije"
        Map<Integer, Double> poKategorijah = new HashMap<>();
        Map<Integer, String> nazivi = new HashMap<>();
        nazivi.put(null, BREZ_KATEGORIJE);
        double vsota = 0;

        for (Strosek s : stroski) {
            vsota += s.getZnesek();
            poMesecih.merge(YearMonth.from(s.getDatum()), s.getZnesek(), Double::sum);
            Integer id = s.getKategorija() != null ? s.getKategorija().getId() : null;
            poKategorijah.merge(id, s.getZnesek(), Double::sum);
            if (id != null) {
                nazivi.put(id, s.getKategorija().getNaziv());
            }
        }

        double skupaj = zaokrozi(vsota);
        List<MesecStatistike> meseci = new ArrayList<>();
        poMesecih.forEach((m, znesek) -> meseci.add(new MesecStatistike(m.toString(), zaokrozi(znesek))));

        // kategorije brez porabe niso v seznamu, ker nimajo stroškov
        List<KategorijaStatistike> kategorije = new ArrayList<>();
        poKategorijah.forEach((id, znesek) -> {
            double z = zaokrozi(znesek);
            kategorije.add(new KategorijaStatistike(id, nazivi.get(id), z, delez(z, skupaj),
                    zaokrozi(znesek / stMesecev)));
        });
        kategorije.sort(VRSTNI_RED_KATEGORIJ);

        return new StatistikaDto(zacetek.toString(), konec.toString(), skupaj, zaokrozi(vsota / stMesecev),
                meseci, kategorije);
    }

    static double zaokrozi(double znesek) {
        return Math.round(znesek * 100) / 100.0;
    }

    // delež v % na eno decimalko, enako kot v PregledController
    static double delez(double del, double skupaj) {
        return skupaj > 0 ? Math.round(del / skupaj * 1000) / 10.0 : 0;
    }

    private static boolean prazen(String mesec) {
        return mesec == null || mesec.isBlank();
    }

    private static YearMonth preberiMesec(String mesec) {
        try {
            return YearMonth.parse(mesec.trim());
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mesec mora biti v obliki LLLL-MM, npr. 2026-11.");
        }
    }
}
