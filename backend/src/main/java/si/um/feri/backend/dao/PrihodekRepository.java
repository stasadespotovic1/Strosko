package si.um.feri.backend.dao;

import org.springframework.data.repository.CrudRepository;
import si.um.feri.backend.vao.Prihodek;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PrihodekRepository extends CrudRepository<Prihodek, Integer> {

    // prihodki uporabnika v obdobju (obe meji vključeni), najnovejši prvi
    List<Prihodek> findByUporabnikIdAndDatumBetweenOrderByDatumDescIdDesc(int uporabnikId, LocalDate od, LocalDate doDatuma);

    Optional<Prihodek> findByIdAndUporabnikId(int id, int uporabnikId);
}
