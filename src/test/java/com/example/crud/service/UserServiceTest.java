package com.example.crud.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.crud.model.dto.UserDtoRequest;
import com.example.crud.model.dto.UserDtoResponse;
import com.example.crud.model.entity.User;
import com.example.crud.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    /* =========================
       CREATE
       ========================= */
    @Test
    void crearUsuario() {
        UserDtoRequest request = new UserDtoRequest();
        request.setUsername("Chris");
        request.setPass("123456");

        User userSaved = User.builder()
                .id(1L)
                .username("Chris")
                .pass("123456")
                .build();

        when(userRepository.save(any(User.class))).thenReturn(userSaved);

        UserDtoResponse response = userService.create(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Chris", response.getUsername());

        verify(userRepository, times(1)).save(any(User.class));
    }

    /* =========================
       FIND ALL
       ========================= */
    @Test
    void listarUsuarios() {

        List<User> users = new ArrayList<>();

        users.add(User.builder().id(1L).username("Chris").build());
        users.add(User.builder().id(2L).username("Paola").build());
        users.add(User.builder().id(3L).username("Jean").build());
        users.add(User.builder().id(4L).username("Chris Alex").build());

        when(userRepository.findAll()).thenReturn(users);

        List<UserDtoResponse> response = userService.findAll();

        assertNotNull(response);
        assertEquals(4, response.size());
        assertEquals("Chris", response.get(0).getUsername());
        assertEquals("Paola", response.get(1).getUsername());
        assertEquals("Jean", response.get(2).getUsername());
        assertEquals("Chris Alex", response.get(3).getUsername());

        verify(userRepository, times(1)).findAll();
    }

    /* =========================
       FIND BY ID
       ========================= */
    @Test
    void buscarUsuarioPorId() {
        Long id = 1L;

        when(userRepository.findById(id))
                .thenReturn(Optional.of(
                        User.builder().id(id).username("Chris").build()
                ));

        UserDtoResponse response = userService.findById(id);

        assertNotNull(response);
        assertEquals(id, response.getId());
        assertEquals("Chris", response.getUsername());

        verify(userRepository, times(1)).findById(id);
    }

    @Test
    void buscarUsuarioPorId_noExiste() {

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.findById(1L)
        );

        assertEquals("User not found", exception.getMessage());
        verify(userRepository, times(1)).findById(1L);
    }

    /* =========================
       UPDATE
       ========================= */
    @Test
    void actualizarUsuario() {
        Long id = 1L;

        UserDtoRequest request = new UserDtoRequest();
        request.setUsername("Chris");
        request.setPass("123456");

        User existingUser = User.builder()
                .id(id)
                .username("OldName")
                .pass("oldpass")
                .build();

        User updatedUser = User.builder()
                .id(id)
                .username("Chris")
                .pass("123456")
                .build();

        when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenReturn(updatedUser);

        UserDtoResponse response = userService.update(id, request);

        assertNotNull(response);
        assertEquals(id, response.getId());
        assertEquals("Chris", response.getUsername());

        verify(userRepository, times(1)).findById(id);
        verify(userRepository, times(1)).save(any(User.class));
    }

    /* =========================
       DELETE
       ========================= */
    @Test
    void eliminarUsuario() {
        Long id = 1L;

        User user = User.builder()
                .id(id)
                .username("Chris")
                .pass("123456")
                .build();

        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        doNothing().when(userRepository).delete(any(User.class));

        userService.delete(id);

        verify(userRepository, times(1)).findById(id);
        verify(userRepository, times(1)).delete(any(User.class));
    }

    @Test
    void buscarUsuarioPorId_cuandoNoExiste_lanzaExcepcion() {

        Long id = 1L;

        // Simulamos que la BD no encuentra el usuario
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        // Ejecutamos y esperamos la excepción
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> userService.findById(id)
        );

        // Validamos el mensaje
        assertEquals("User not found", exception.getMessage());

        // Verificamos interacción
        verify(userRepository, times(1)).findById(id);
    }

}
