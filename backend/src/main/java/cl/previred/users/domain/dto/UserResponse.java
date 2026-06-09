package cl.previred.users.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UserResponse {

    private Long id;
    private String nombres;
    private String apellidos;
    private Long rut;
    private String dv;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaNacimiento;

    private String correoElectronico;
}
