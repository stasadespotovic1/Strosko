package si.um.feri.backend.dto;

// poraba v enem mesecu obdobja (LLLL-MM); mesec brez stroškov ima skupaj 0
public record MesecStatistike(String mesec, double skupaj) {}
