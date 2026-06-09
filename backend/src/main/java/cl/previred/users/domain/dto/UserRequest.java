package cl.previred.users.domain.dto;

import cl.previred.users.validation.RutValidatable;
import cl.previred.users.validation.ValidRut;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@ValidRut
public class UserRequest implements RutValidatable {

    @NotBlank
    @Size(max = 100)
    private String nombres;

    @NotBlank
    @Size(max = 100)
    private String apellidos;

    @NotNull
    @Min(1000000)
    @Max(99999999)
    private Long rut;

    @NotBlank
    @Pattern(regexp = "^[0-9Kk]$")
    private String dv;

    @NotNull
    @Past
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaNacimiento;

    @NotBlank
    @Email
    private String correoElectronico;

    @NotBlank
    @Size(min = 8, max = 100)
    private String contrasena;
}
