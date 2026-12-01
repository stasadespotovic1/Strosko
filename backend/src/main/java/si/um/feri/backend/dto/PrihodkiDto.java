package si.um.feri.backend.dto;

import si.um.feri.backend.vao.Prihodek;

import java.util.List;

// prihodki uporabnika v izbranem mesecu in njihova vsota
public record PrihodkiDto(String mesec, double skupaj, List<Prihodek> prihodki) {}
