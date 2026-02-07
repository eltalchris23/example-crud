package com.example.crud.controller;

import com.example.crud.model.dto.UserDtoRequest;
import com.example.crud.model.dto.UserDtoResponse;
import com.example.crud.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;


    /* =========================
       CREATE
       ========================= */
    @Test
    void crearUsuario() throws Exception {
        UserDtoRequest request = new UserDtoRequest();
        request.setUsername("Chris");
        request.setPass("123456");

        UserDtoResponse response = UserDtoResponse.builder()
                .id(1L)
                .username("Chris")
                .build();

        when(userService.create(any(UserDtoRequest.class))).thenReturn(response);

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("Chris"));

        verify(userService, times(1)).create(any(UserDtoRequest.class));

    }

    /* =========================
    FIND ALL
    ========================= */
    @Test
    void listarUsuarios() throws Exception {

        when(userService.findAll()).thenReturn(List.of(
                UserDtoResponse.builder().id(1L).username("Chris").build(),
                UserDtoResponse.builder().id(2L).username("Jean").build()
        ));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].username").value("Chris"))
                .andExpect(jsonPath("$[1].username").value("Jean"));

    }
    /* =========================
       FIND BY ID
       ========================= */
    @Test
    void buscarUsuarioPorId() throws Exception {
        Long id = 1L;

        when(userService.findById(id)).thenReturn(
                        UserDtoResponse.builder()
                                .id(1L)
                                .username("Chris")
                                .build()
                );

        mockMvc.perform(get("/users/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("Chris"));

    }

    /* =========================
       UPDATE
       ========================= */
    @Test
    void actualizarUsuario() throws Exception {
        Long id = 1L;

        UserDtoRequest request = new UserDtoRequest();
        request.setUsername("Chris");
        request.setPass("123456");

        when(userService.update(any(Long.class),any(UserDtoRequest.class))).thenReturn(
                UserDtoResponse.builder()
                        .id(id)
                        .username("Chris")
                        .build()
        );

        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.username").value("Chris"));

    }

    /* =========================
       DELETE
       ========================= */
    @Test
    void eliminarUsuario() throws Exception {

        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void crearUsuario_requestInvalido() throws Exception {
        UserDtoRequest request = new UserDtoRequest();
        request.setUsername(""); // inválido
        request.setPass("");     // inválido

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }


}
