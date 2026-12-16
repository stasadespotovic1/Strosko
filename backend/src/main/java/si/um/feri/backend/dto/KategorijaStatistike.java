package si.um.feri.backend.dto;

// poraba kategorije v obdobju; kategorijaId je null pri "Brez kategorije", delez je v % od skupne porabe
public record KategorijaStatistike(Integer kategorijaId, String naziv, double skupaj, double delez,
                                   double povprecjeNaMesec) {}
