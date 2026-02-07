package com.example.crud.model.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserDtoResponse {
    private Long id;
    private String username;
}
