package si.um.feri.backend.vao;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

// prejeti denar uporabnika (PU4); pripada natanko enemu uporabniku
@Entity
public class Prihodek {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;

    private double znesek;
    private LocalDate datum;

    @Enumerated(EnumType.STRING)
    private VirPrihodka vir;

    private String opis;

    @ManyToOne(optional = false)
    @JoinColumn(name = "uporabnik_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JsonIgnore
    private Uporabnik uporabnik;

    public Prihodek() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public double getZnesek() { return znesek; }
    public void setZnesek(double znesek) { this.znesek = znesek; }
    public LocalDate getDatum() { return datum; }
    public void setDatum(LocalDate datum) { this.datum = datum; }
    public VirPrihodka getVir() { return vir; }
    public void setVir(VirPrihodka vir) { this.vir = vir; }
    public String getOpis() { return opis; }
    public void setOpis(String opis) { this.opis = opis; }
    public Uporabnik getUporabnik() { return uporabnik; }
    public void setUporabnik(Uporabnik uporabnik) { this.uporabnik = uporabnik; }
}
