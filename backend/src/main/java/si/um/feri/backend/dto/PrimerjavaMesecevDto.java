package si.um.feri.backend.dto;

import java.util.List;

// primerjava porabe dveh mesecev (oblika LLLL-MM): skupaj in po kategorijah; razlika = B − A,
// razlikaOdstotek je null, kadar je skupajA = 0
public record PrimerjavaMesecevDto(String mesecA, String mesecB, double skupajA, double skupajB, double razlika,
                                   Double razlikaOdstotek, List<PostavkaPrimerjave> postavke) {}
