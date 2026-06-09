package cl.previred.users.service;

import cl.previred.users.domain.dto.ChangePasswordRequest;
import cl.previred.users.domain.dto.UserRequest;
import cl.previred.users.domain.dto.UserResponse;
import cl.previred.users.domain.dto.UserUpdateRequest;
import cl.previred.users.domain.entity.User;
import cl.previred.users.exception.DuplicateFieldException;
import cl.previred.users.exception.UserNotFoundException;
import cl.previred.users.mapper.UserMapperImpl;
import cl.previred.users.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceImplTest {

    private UserRepository userRepository;
    private BCryptPasswordEncoder passwordEncoder;
    private UserServiceImpl service;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(BCryptPasswordEncoder.class);
        service = new UserServiceImpl(userRepository, new UserMapperImpl(), passwordEncoder);
    }

    private UserRequest validRequest() {
        UserRequest request = new UserRequest();
        request.setNombres("Casimiro");
        request.setApellidos("Valdebenito");
        request.setRut(12345678L);
        request.setDv("5");
        request.setFechaNacimiento(LocalDate.of(1990, 5, 20));
        request.setCorreoElectronico("Casimiro.Valdebenito@Gmail.COM");
        request.setContrasena("secret12");
        return request;
    }

    private UserUpdateRequest validUpdateRequest() {
        UserUpdateRequest request = new UserUpdateRequest();
        request.setNombres("Casimiro Anselmo");
        request.setApellidos("Valdebenito");
        request.setRut(12345678L);
        request.setDv("k");
        request.setFechaNacimiento(LocalDate.of(1990, 5, 20));
        request.setCorreoElectronico("Nuevo.Correo@Mail.CL");
        return request;
    }

    private User existingUser() {
        return User.builder()
                .id(1L)
                .nombres("Casimiro")
                .apellidos("Valdebenito")
                .rut(12345678L)
                .dv("5")
                .fechaNacimiento(LocalDate.of(1990, 5, 20))
                .correoElectronico("casimiro.valdebenito@gmail.com")
                .contrasena("hashed")
                .build();
    }

    @Test
    void findAll_returnsMappedUsers() {
        when(userRepository.findAll()).thenReturn(List.of(existingUser()));

        List<UserResponse> result = service.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCorreoElectronico()).isEqualTo("casimiro.valdebenito@gmail.com");
        assertThat(result.get(0).getId()).isEqualTo(1L);
    }

    @Test
    void findById_whenExists_returnsUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser()));

        UserResponse result = service.findById(1L);

        assertThat(result.getNombres()).isEqualTo("Casimiro");
    }

    @Test
    void findById_whenMissing_throwsNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void create_persistsNormalizedAndEncodedUser() {
        when(userRepository.existsByRut(12345678L)).thenReturn(false);
        when(userRepository.existsByCorreoElectronico("casimiro.valdebenito@gmail.com")).thenReturn(false);
        when(passwordEncoder.encode("secret12")).thenReturn("encoded-hash");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        UserResponse result = service.create(validRequest());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertThat(saved.getCorreoElectronico()).isEqualTo("casimiro.valdebenito@gmail.com");
        assertThat(saved.getDv()).isEqualTo("5");
        assertThat(saved.getContrasena()).isEqualTo("encoded-hash");
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getNombres()).isEqualTo("Casimiro");
    }

    @Test
    void create_whenRutTaken_throwsDuplicate() {
        when(userRepository.existsByRut(12345678L)).thenReturn(true);

        assertThatThrownBy(() -> service.create(validRequest()))
                .isInstanceOf(DuplicateFieldException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void create_whenEmailTaken_throwsDuplicate() {
        when(userRepository.existsByRut(12345678L)).thenReturn(false);
        when(userRepository.existsByCorreoElectronico("casimiro.valdebenito@gmail.com")).thenReturn(true);

        assertThatThrownBy(() -> service.create(validRequest()))
                .isInstanceOf(DuplicateFieldException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void update_whenExists_updatesNormalizedFieldsKeepingPassword() {
        User user = existingUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByRutAndIdNot(12345678L, 1L)).thenReturn(false);
        when(userRepository.existsByCorreoElectronicoAndIdNot("nuevo.correo@mail.cl", 1L)).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse result = service.update(1L, validUpdateRequest());

        assertThat(result.getNombres()).isEqualTo("Casimiro Anselmo");
        assertThat(user.getCorreoElectronico()).isEqualTo("nuevo.correo@mail.cl");
        assertThat(user.getDv()).isEqualTo("K");
        assertThat(user.getContrasena()).isEqualTo("hashed");
    }

    @Test
    void update_whenMissing_throwsNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(99L, validUpdateRequest()))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void update_whenRutTakenByOther_throwsDuplicate() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser()));
        when(userRepository.existsByRutAndIdNot(12345678L, 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(1L, validUpdateRequest()))
                .isInstanceOf(DuplicateFieldException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void update_whenEmailTakenByOther_throwsDuplicate() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser()));
        when(userRepository.existsByRutAndIdNot(12345678L, 1L)).thenReturn(false);
        when(userRepository.existsByCorreoElectronicoAndIdNot("nuevo.correo@mail.cl", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(1L, validUpdateRequest()))
                .isInstanceOf(DuplicateFieldException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_whenExists_encodesAndSaves() {
        User user = existingUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newsecret")).thenReturn("new-hash");

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setContrasena("newsecret");
        service.changePassword(1L, request);

        assertThat(user.getContrasena()).isEqualTo("new-hash");
        verify(userRepository).save(user);
    }

    @Test
    void changePassword_whenMissing_throwsNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setContrasena("newsecret");

        assertThatThrownBy(() -> service.changePassword(99L, request))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void delete_whenExists_deletes() {
        when(userRepository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(userRepository).deleteById(1L);
    }

    @Test
    void delete_whenMissing_throwsNotFound() {
        when(userRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOf(UserNotFoundException.class);

        verify(userRepository, never()).deleteById(any());
    }

    @Test
    void rutExists_withoutExcludeId_usesPlainCheck() {
        when(userRepository.existsByRut(12345678L)).thenReturn(true);

        assertThat(service.rutExists(12345678L, null)).isTrue();
        verify(userRepository).existsByRut(12345678L);
    }

    @Test
    void rutExists_withExcludeId_usesScopedCheck() {
        when(userRepository.existsByRutAndIdNot(12345678L, 1L)).thenReturn(false);

        assertThat(service.rutExists(12345678L, 1L)).isFalse();
        verify(userRepository).existsByRutAndIdNot(12345678L, 1L);
    }

    @Test
    void emailExists_withoutExcludeId_normalizesAndChecks() {
        when(userRepository.existsByCorreoElectronico("test@mail.cl")).thenReturn(true);

        assertThat(service.emailExists("Test@Mail.CL", null)).isTrue();
        verify(userRepository).existsByCorreoElectronico("test@mail.cl");
    }

    @Test
    void emailExists_withExcludeId_normalizesAndScopedChecks() {
        when(userRepository.existsByCorreoElectronicoAndIdNot("test@mail.cl", 1L)).thenReturn(false);

        assertThat(service.emailExists("Test@Mail.CL", 1L)).isFalse();
        verify(userRepository).existsByCorreoElectronicoAndIdNot("test@mail.cl", 1L);
    }
}
