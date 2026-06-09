package cl.previred.users.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class RutValidatorTest {

    private final RutValidator validator = new RutValidator();

    private RutValidatable rut(Long rut, String dv) {
        return new RutValidatable() {
            @Override
            public Long getRut() {
                return rut;
            }

            @Override
            public String getDv() {
                return dv;
            }
        };
    }

    @ParameterizedTest
    @CsvSource({
            "12345678, 5",
            "11111111, 1",
            "5126663, 3",
            "9876543, 3"
    })
    void isValid_whenDvMatches_returnsTrue(long rutValue, String dv) {
        assertThat(validator.isValid(rut(rutValue, dv), null)).isTrue();
    }

    @Test
    void isValid_acceptsDvCaseInsensitive() {
        assertThat(validator.isValid(rut(20347878L, "k"), null)).isTrue();
        assertThat(validator.isValid(rut(20347878L, "K"), null)).isTrue();
    }

    @Test
    void isValid_whenDvIsZero_returnsTrue() {
        assertThat(validator.isValid(rut(10000004L, "0"), null)).isTrue();
    }

    @Test
    void isValid_whenDvDoesNotMatch_returnsFalse() {
        assertThat(validator.isValid(rut(12345678L, "9"), null)).isFalse();
    }

    @Test
    void isValid_whenRutIsNull_returnsTrue() {
        assertThat(validator.isValid(rut(null, "5"), null)).isTrue();
    }

    @Test
    void isValid_whenDvIsNull_returnsTrue() {
        assertThat(validator.isValid(rut(12345678L, null), null)).isTrue();
    }
}
