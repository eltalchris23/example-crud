package com.example.crud.service;

import com.example.crud.model.dto.UserDtoRequest;
import com.example.crud.model.dto.UserDtoResponse;
import com.example.crud.model.entity.User;
import com.example.crud.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    // Inyeccion por constructor ya no usar Autowired
    private final UserRepository userRepository;

    @Override
    public UserDtoResponse create(UserDtoRequest request) {
        // Recibimos el objeto request de tipo UserDtoRequest
        // y lo pasamos al Entity user de tipo User
        // para insertalo en la tabla users de la DB
        User user = User.builder()
                .username(request.getUsername())
                .pass(request.getPass())
                .build();

        // Se envía el entity a insertar y regresa
        // el mismo registro insertado a otro entity
        // de tipo User que se llama savedUser
        User savedUser = userRepository.save(user);

        // El entity insertado lo pasamos al objeto
        // response de tipo UserDtoResponse para regresarlo
        // al controller
        return UserDtoResponse.builder()
                .id(savedUser.getId())
                .username(savedUser.getUsername())
                .build();
    }

    @Override
    public List<UserDtoResponse> findAll() {
        return userRepository.findAll()
                .stream()
                .map(userEntity -> UserDtoResponse.builder()
                        .id(userEntity.getId())
                        .username(userEntity.getUsername())
                        .build()
                )
                .toList();
    }

    @Override
    public UserDtoResponse findById(Long id) {
        return userRepository.findById(id)
                .map(userEntity -> UserDtoResponse.builder()
                        .id(userEntity.getId())
                        .username(userEntity.getUsername())
                        .build()
                )
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public UserDtoResponse update(Long id, UserDtoRequest request) {
        // Buscamos el id primero, si no lo encuentra manda la excepcion
        User userAModif = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));

        // Pasamos los valores nuevos (en este caso solo es el username)
        userAModif.setUsername(request.getUsername());

        // Lo actualizamos
        User savedUser = userRepository.save(userAModif);

        return UserDtoResponse.builder()
                .id(savedUser.getId())
                .username(savedUser.getUsername())
                .build();
    }

    @Override
    public void delete(Long id) {
        // Buscamos el id primero que se pretende eliminar
        User userToDelete = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));

        // Como ya sabemos que existe se elimina
        userRepository.delete(userToDelete);
    }
}
