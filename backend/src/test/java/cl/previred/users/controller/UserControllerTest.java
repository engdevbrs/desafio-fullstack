package cl.previred.users.controller;

import cl.previred.users.domain.dto.UserResponse;
import cl.previred.users.exception.DuplicateFieldException;
import cl.previred.users.exception.UserNotFoundException;
import cl.previred.users.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    private UserResponse sampleResponse() {
        UserResponse response = new UserResponse();
        response.setId(1L);
        response.setNombres("Casimiro");
        response.setApellidos("Valdebenito");
        response.setRut(12345678L);
        response.setDv("5");
        response.setFechaNacimiento(LocalDate.of(1990, 5, 20));
        response.setCorreoElectronico("casimiro.valdebenito@gmail.com");
        return response;
    }

    private ObjectNode validCreateBody() {
        ObjectNode body = objectMapper.createObjectNode();
        body.put("nombres", "Casimiro");
        body.put("apellidos", "Valdebenito");
        body.put("rut", 12345678L);
        body.put("dv", "5");
        body.put("fechaNacimiento", "1990-05-20");
        body.put("correoElectronico", "casimiro.valdebenito@gmail.com");
        body.put("contrasena", "secret12");
        return body;
    }

    @Test
    void findAll_returnsList() throws Exception {
        when(userService.findAll()).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].correoElectronico").value("casimiro.valdebenito@gmail.com"));
    }

    @Test
    void findById_whenExists_returnsUser() throws Exception {
        when(userService.findById(1L)).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombres").value("Casimiro"));
    }

    @Test
    void findById_whenMissing_returns404() throws Exception {
        when(userService.findById(99L)).thenThrow(new UserNotFoundException(99L));

        mockMvc.perform(get("/api/v1/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Usuario con id 99 no encontrado"));
    }

    @Test
    void create_whenValid_returns201() throws Exception {
        when(userService.create(any())).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCreateBody())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void create_whenBlankName_returns400WithErrors() throws Exception {
        ObjectNode body = validCreateBody();
        body.put("nombres", "");

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Error de validación"))
                .andExpect(jsonPath("$.errores.nombres").exists());
    }

    @Test
    void create_whenInvalidDv_returns400() throws Exception {
        ObjectNode body = validCreateBody();
        body.put("dv", "9");

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_whenDuplicate_returns409() throws Exception {
        when(userService.create(any())).thenThrow(new DuplicateFieldException());

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCreateBody())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Ya existe un usuario creado con estos datos"));
    }

    @Test
    void update_whenValid_returns200() throws Exception {
        when(userService.update(eq(1L), any())).thenReturn(sampleResponse());

        ObjectNode body = validCreateBody();
        body.remove("contrasena");

        mockMvc.perform(put("/api/v1/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void changePassword_whenValid_returns204() throws Exception {
        doNothing().when(userService).changePassword(eq(1L), any());

        ObjectNode body = objectMapper.createObjectNode();
        body.put("contrasena", "newsecret12");

        mockMvc.perform(patch("/api/v1/users/1/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isNoContent());

        verify(userService).changePassword(eq(1L), any());
    }

    @Test
    void delete_returns204() throws Exception {
        doNothing().when(userService).delete(1L);

        mockMvc.perform(delete("/api/v1/users/1"))
                .andExpect(status().isNoContent());

        verify(userService).delete(1L);
    }

    @Test
    void delete_whenMissing_returns404() throws Exception {
        doThrow(new UserNotFoundException(99L)).when(userService).delete(99L);

        mockMvc.perform(delete("/api/v1/users/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void checkRut_returnsExists() throws Exception {
        when(userService.rutExists(12345678L, null)).thenReturn(true);

        mockMvc.perform(get("/api/v1/users/check/rut/12345678"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exists").value(true));
    }

    @Test
    void checkRut_withExcludeId_returnsExists() throws Exception {
        when(userService.rutExists(12345678L, 1L)).thenReturn(false);

        mockMvc.perform(get("/api/v1/users/check/rut/12345678").param("excludeId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exists").value(false));
    }

    @Test
    void checkEmail_returnsExists() throws Exception {
        when(userService.emailExists("casimiro@mail.cl", null)).thenReturn(true);

        mockMvc.perform(get("/api/v1/users/check/email").param("email", "casimiro@mail.cl"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exists").value(true));
    }
}
