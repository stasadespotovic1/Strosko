package si.um.feri.backend.dao;

import org.springframework.data.repository.CrudRepository;
import si.um.feri.backend.vao.PonavljajociStrosek;

import java.util.List;
import java.util.Optional;

public interface PonavljajociStrosekRepository extends CrudRepository<PonavljajociStrosek, Integer> {

    List<PonavljajociStrosek> findByUporabnikIdOrderByOpisAsc(int uporabnikId);

    List<PonavljajociStrosek> findByUporabnikIdAndAktivenTrue(int uporabnikId);

    List<PonavljajociStrosek> findByAktivenTrue();

    Optional<PonavljajociStrosek> findByIdAndUporabnikId(int id, int uporabnikId);

    boolean existsByKategorijaId(int kategorijaId);
}