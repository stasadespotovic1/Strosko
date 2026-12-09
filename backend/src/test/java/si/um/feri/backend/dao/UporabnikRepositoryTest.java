package si.um.feri.backend.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UporabnikRepositoryTest {

    @Test
    @DisplayName("Posebni znaki v iskanju se iščejo dobesedno")
    void posebniZnakiSeIscejoDobesedno() {
        assertEquals("ana", UporabnikRepository.escapeLike("ana"));
        assertEquals("100!%", UporabnikRepository.escapeLike("100%"));
        assertEquals("ana!_novak", UporabnikRepository.escapeLike("ana_novak"));
        assertEquals("pozor!!", UporabnikRepository.escapeLike("pozor!"));
    }
}
