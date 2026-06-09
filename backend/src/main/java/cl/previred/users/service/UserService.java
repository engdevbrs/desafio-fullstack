package cl.previred.users.service;

import cl.previred.users.domain.dto.ChangePasswordRequest;
import cl.previred.users.domain.dto.UserRequest;
import cl.previred.users.domain.dto.UserResponse;
import cl.previred.users.domain.dto.UserUpdateRequest;

import java.util.List;

public interface UserService {

    List<UserResponse> findAll();

    UserResponse findById(Long id);

    UserResponse create(UserRequest request);

    UserResponse update(Long id, UserUpdateRequest request);

    void changePassword(Long id, ChangePasswordRequest request);

    void delete(Long id);

    boolean rutExists(Long rut, Long excludeId);

    boolean emailExists(String email, Long excludeId);
}
