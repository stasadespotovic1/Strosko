package si.um.feri.backend.dto;

import java.util.List;

// mesecniBudzet je null, če ni nastavljen; preostanek = mesečni budget − poraba, brez budgeta prihodki − poraba
public record PregledDto(String mesec, double skupaj, double skupajPrejsnji, double prihodki, Double mesecniBudzet,
                         double preostanek, List<PostavkaPregleda> postavke) {}