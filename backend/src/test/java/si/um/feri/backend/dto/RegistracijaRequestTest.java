package si.um.feri.backend.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;


class RegistracijaRequestTest {

    private static ValidatorFactory tovarna;
    private static Validator validator;

    @BeforeAll
    static void pripravi() {
        tovarna = Validation.buildDefaultValidatorFactory();
        validator = tovarna.getValidator();
    }

    @AfterAll
    static void zapri() {
        tovarna.close();
    }

    @ParameterizedTest(name = "e-naslov \"{0}\" je zavrnjen")
    @ValueSource(strings = {"ana.primer.si", "ana@", "@primer.si", "ana novak@primer.si"})
    @DisplayName("Neveljaven e-poštni naslov je zavrnjen z ustreznim sporočilom")
    void neveljavenEmailJeZavrnjen(String email) {
        RegistracijaRequest zahteva = new RegistracijaRequest("Ana", email, "geslo1234");

        Set<ConstraintViolation<RegistracijaRequest>> napake = validator.validate(zahteva);

        assertEquals(1, napake.size(), "napačen mora biti samo e-poštni naslov");
        ConstraintViolation<RegistracijaRequest> napaka = napake.iterator().next();
        assertEquals("email", napaka.getPropertyPath().toString());
        assertEquals("E-poštni naslov ni veljavne oblike.", napaka.getMessage());
    }
}
