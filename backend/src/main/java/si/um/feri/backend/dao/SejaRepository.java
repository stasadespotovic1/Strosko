package si.um.feri.backend.dao;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import si.um.feri.backend.vao.Seja;

public interface SejaRepository extends CrudRepository<Seja, String> {

    // odjava iz vseh naprav (npr. ob blokiranju računa)
    @Modifying
    @Transactional
    @Query("DELETE FROM Seja s WHERE s.uporabnik.id = :uid")
    void izbrisiVseZaUporabnika(@Param("uid") int uporabnikId);
}
