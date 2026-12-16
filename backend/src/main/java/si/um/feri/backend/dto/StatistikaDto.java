package si.um.feri.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

// statistika porabe za obdobje od–do (oba meseca vključena); "do" je v Javi rezervirana beseda, zato doMeseca
public record StatistikaDto(String od, @JsonProperty("do") String doMeseca, double skupaj, double povprecjeNaMesec,
                            List<MesecStatistike> meseci, List<KategorijaStatistike> kategorije) {}
