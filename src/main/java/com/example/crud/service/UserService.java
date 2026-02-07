package com.example.crud.service;

import com.example.crud.model.dto.UserDtoRequest;
import com.example.crud.model.dto.UserDtoResponse;

import java.util.List;

public interface UserService {
    UserDtoResponse create(UserDtoRequest request);
    List<UserDtoResponse> findAll();
    UserDtoResponse findById(Long id);
    UserDtoResponse update(Long id, UserDtoRequest request);
    void delete(Long id);
}
