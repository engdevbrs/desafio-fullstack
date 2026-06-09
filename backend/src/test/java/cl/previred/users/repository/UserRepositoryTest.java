package cl.previred.users.repository;

import cl.previred.users.domain.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private Long savedId;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        User user = User.builder()
                .nombres("Casimiro")
                .apellidos("Valdebenito")
                .rut(12345678L)
                .dv("5")
                .fechaNacimiento(LocalDate.of(1990, 5, 20))
                .correoElectronico("casimiro.valdebenito@gmail.com")
                .contrasena("hashed")
                .build();
        savedId = userRepository.save(user).getId();
    }

    @Test
    void existsByRut_reflectsPersistedData() {
        assertThat(userRepository.existsByRut(12345678L)).isTrue();
        assertThat(userRepository.existsByRut(99999999L)).isFalse();
    }

    @Test
    void existsByCorreoElectronico_reflectsPersistedData() {
        assertThat(userRepository.existsByCorreoElectronico("casimiro.valdebenito@gmail.com")).isTrue();
        assertThat(userRepository.existsByCorreoElectronico("otro@mail.cl")).isFalse();
    }

    @Test
    void existsByRutAndIdNot_excludesSameUser() {
        assertThat(userRepository.existsByRutAndIdNot(12345678L, savedId)).isFalse();
        assertThat(userRepository.existsByRutAndIdNot(12345678L, savedId + 1)).isTrue();
    }

    @Test
    void existsByCorreoElectronicoAndIdNot_excludesSameUser() {
        assertThat(userRepository.existsByCorreoElectronicoAndIdNot("casimiro.valdebenito@gmail.com", savedId)).isFalse();
        assertThat(userRepository.existsByCorreoElectronicoAndIdNot("casimiro.valdebenito@gmail.com", savedId + 1)).isTrue();
    }
}
