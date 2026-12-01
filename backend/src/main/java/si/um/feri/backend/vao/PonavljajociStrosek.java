package si.um.feri.backend.vao;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;
import java.time.YearMonth;

/** PU8: predloga za strošek, ki se vsak mesec samodejno ustvari. */
@Entity
public class PonavljajociStrosek {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;
    private String opis;
    private double znesek;
    private int danVMesecu;

    @Convert(converter = YearMonthConverter.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM")
    private YearMonth zacetniMesec;

    @Convert(converter = YearMonthConverter.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM")
    private YearMonth koncniMesec;

    private boolean aktiven = true;

    @ManyToOne(optional = false)
    @JoinColumn(name = "kategorija_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Kategorija kategorija;

    @ManyToOne(optional = false)
    @JoinColumn(name = "uporabnik_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JsonIgnore
    private Uporabnik uporabnik;

    public PonavljajociStrosek() {}

    /** Datum zapadlosti v izbranem mesecu; v krajšem mesecu je to zadnji dan meseca. */
    public LocalDate datumZaMesec(YearMonth mesec) {
        return mesec.atDay(Math.min(danVMesecu, mesec.lengthOfMonth()));
    }

    public boolean zapadeNaDan(LocalDate datum) {
        if (!aktiven || zacetniMesec == null) return false;
        YearMonth mesec = YearMonth.from(datum);
        if (mesec.isBefore(zacetniMesec)) return false;
        if (koncniMesec != null && mesec.isAfter(koncniMesec)) return false;
        return datum.equals(datumZaMesec(mesec));
    }

    public Strosek ustvariStrosek(LocalDate datum) {
        Strosek s = new Strosek();
        s.setOpis(opis);
        s.setZnesek(znesek);
        s.setDatum(datum);
        s.setKategorija(kategorija);
        s.setUporabnik(uporabnik);
        s.setSamodejnoVnesen(true);
        s.setPonavljajociStrosek(this);
        return s;
    }

    public void ustavi() { aktiven = false; }
    public void nadaljuj() {
        aktiven = true;
        // meseci, ko je bil strošek ustavljen, se ne smejo naknadno ustvariti
        YearMonth tekoci = YearMonth.now();
        boolean konecNiPretekel = koncniMesec == null || !koncniMesec.isBefore(tekoci);
        if (konecNiPretekel && (zacetniMesec == null || zacetniMesec.isBefore(tekoci))) {
            zacetniMesec = tekoci;
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getOpis() { return opis; }
    public void setOpis(String opis) { this.opis = opis; }
    public double getZnesek() { return znesek; }
    public void setZnesek(double znesek) { this.znesek = znesek; }
    public int getDanVMesecu() { return danVMesecu; }
    public void setDanVMesecu(int danVMesecu) { this.danVMesecu = danVMesecu; }
    public YearMonth getZacetniMesec() { return zacetniMesec; }
    public void setZacetniMesec(YearMonth zacetniMesec) { this.zacetniMesec = zacetniMesec; }
    public YearMonth getKoncniMesec() { return koncniMesec; }
    public void setKoncniMesec(YearMonth koncniMesec) { this.koncniMesec = koncniMesec; }
    public boolean isAktiven() { return aktiven; }
    public void setAktiven(boolean aktiven) { this.aktiven = aktiven; }
    public Kategorija getKategorija() { return kategorija; }
    public void setKategorija(Kategorija kategorija) { this.kategorija = kategorija; }
    public Uporabnik getUporabnik() { return uporabnik; }
    public void setUporabnik(Uporabnik uporabnik) { this.uporabnik = uporabnik; }
}