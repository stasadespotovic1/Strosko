package si.um.feri.backend.dao;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import si.um.feri.backend.vao.Uporabnik;

import java.util.List;
import java.util.Optional;

public interface UporabnikRepository extends CrudRepository<Uporabnik, Integer> {

    Optional<Uporabnik> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Uporabnik> findAllByOrderByImeAsc();

    // q mora biti pripravljen z escapeLike, da % in _ iščeta dobesedno
    @Query("SELECT u FROM Uporabnik u " +
           "WHERE LOWER(u.ime) LIKE LOWER(CONCAT('%', :q, '%')) ESCAPE '!' " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%')) ESCAPE '!' " +
           "ORDER BY u.ime")
    List<Uporabnik> isci(@Param("q") String q);

    static String escapeLike(String s) {
        return s.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }
}
