package cl.previred.users.service;

import cl.previred.users.domain.dto.ChangePasswordRequest;
import cl.previred.users.domain.dto.UserRequest;
import cl.previred.users.domain.dto.UserResponse;
import cl.previred.users.domain.dto.UserUpdateRequest;
import cl.previred.users.domain.entity.User;
import cl.previred.users.exception.DuplicateFieldException;
import cl.previred.users.exception.UserNotFoundException;
import cl.previred.users.mapper.UserMapper;
import cl.previred.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return userRepository.findById(id)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Override
    @Transactional
    public UserResponse create(UserRequest request) {
        String email = normalizeEmail(request.getCorreoElectronico());
        String dv = normalizeDv(request.getDv());
        validateUniqueFields(request.getRut(), email, null);
        User user = userMapper.toEntity(request);
        user.setCorreoElectronico(email);
        user.setDv(dv);
        user.setContrasena(passwordEncoder.encode(request.getContrasena()));
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        String email = normalizeEmail(request.getCorreoElectronico());
        String dv = normalizeDv(request.getDv());
        validateUniqueFields(request.getRut(), email, id);
        userMapper.updateEntity(request, user);
        user.setCorreoElectronico(email);
        user.setDv(dv);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public void changePassword(Long id, ChangePasswordRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        user.setContrasena(passwordEncoder.encode(request.getContrasena()));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        userRepository.deleteById(id);
    }

    @Override
    public boolean rutExists(Long rut, Long excludeId) {
        return excludeId == null
                ? userRepository.existsByRut(rut)
                : userRepository.existsByRutAndIdNot(rut, excludeId);
    }

    @Override
    public boolean emailExists(String email, Long excludeId) {
        String normalized = normalizeEmail(email);
        return excludeId == null
                ? userRepository.existsByCorreoElectronico(normalized)
                : userRepository.existsByCorreoElectronicoAndIdNot(normalized, excludeId);
    }

    private void validateUniqueFields(Long rut, String correo, Long excludeId) {
        boolean rutTaken = excludeId == null
                ? userRepository.existsByRut(rut)
                : userRepository.existsByRutAndIdNot(rut, excludeId);

        boolean correoTaken = excludeId == null
                ? userRepository.existsByCorreoElectronico(correo)
                : userRepository.existsByCorreoElectronicoAndIdNot(correo, excludeId);

        if (rutTaken || correoTaken) throw new DuplicateFieldException();
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private String normalizeDv(String dv) {
        return dv.trim().toUpperCase();
    }
}
