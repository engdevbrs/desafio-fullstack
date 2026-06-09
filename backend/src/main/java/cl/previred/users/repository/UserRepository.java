package cl.previred.users.repository;

import cl.previred.users.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByRut(Long rut);

    boolean existsByCorreoElectronico(String correoElectronico);

    boolean existsByRutAndIdNot(Long rut, Long id);

    boolean existsByCorreoElectronicoAndIdNot(String correoElectronico, Long id);
}
