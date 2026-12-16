package si.um.feri.backend.dto;

// ena vrstica primerjave dveh mesecev: poraba kategorije v mesecu A in B; kategorijaId je null pri "Brez kategorije".
// razlika = B − A, razlikaOdstotek = (B − A) / A × 100 na eno decimalko; null, kadar je A = 0 (frontend prikaže "nova poraba")
public record PostavkaPrimerjave(Integer kategorijaId, String naziv, double znesekA, double znesekB, double razlika,
                                 Double razlikaOdstotek) {}
