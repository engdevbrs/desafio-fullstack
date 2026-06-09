package cl.previred.users.controller;

import cl.previred.users.domain.dto.ChangePasswordRequest;
import cl.previred.users.domain.dto.ExistsResponse;
import cl.previred.users.domain.dto.UserRequest;
import cl.previred.users.domain.dto.UserResponse;
import cl.previred.users.domain.dto.UserUpdateRequest;
import cl.previred.users.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Operaciones CRUD sobre usuarios")
public class UserController {

    private static final String PROBLEM_JSON = "application/problem+json";

    private final UserService userService;

    @GetMapping
    @Operation(summary = "Listar todos los usuarios")
    public List<UserResponse> findAll() {
        return userService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener usuario por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public UserResponse findById(@PathVariable Long id) {
        return userService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un nuevo usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "El RUT o el correo electrónico ya están registrados", content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public UserResponse create(@RequestBody @Valid UserRequest request) {
        return userService.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar datos de un usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "El RUT o el correo electrónico ya están registrados", content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public UserResponse update(@PathVariable Long id, @RequestBody @Valid UserUpdateRequest request) {
        return userService.update(id, request);
    }

    @PatchMapping("/{id}/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Cambiar contraseña de un usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public void changePassword(@PathVariable Long id, @RequestBody @Valid ChangePasswordRequest request) {
        userService.changePassword(id, request);
    }

    @GetMapping("/check/rut/{rut}")
    @Operation(summary = "Verificar si un RUT ya está registrado")
    public ExistsResponse checkRut(@PathVariable Long rut,
                                   @RequestParam(required = false) Long excludeId) {
        return new ExistsResponse(userService.rutExists(rut, excludeId));
    }

    @GetMapping("/check/email")
    @Operation(summary = "Verificar si un correo electrónico ya está registrado")
    public ExistsResponse checkEmail(@RequestParam String email,
                                     @RequestParam(required = false) Long excludeId) {
        return new ExistsResponse(userService.emailExists(email, excludeId));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public void delete(@PathVariable Long id) {
        userService.delete(id);
    }
}
