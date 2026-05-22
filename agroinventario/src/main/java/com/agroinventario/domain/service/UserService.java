package com.agroinventario.domain.service;

import com.agroinventario.api.dto.request.UserRequestDTO;
import com.agroinventario.api.dto.response.UserResponseDTO;

import java.util.List;

public interface UserService {
    List<UserResponseDTO> findAll();
    UserResponseDTO findById(Long id);
    UserResponseDTO create(UserRequestDTO request);
    UserResponseDTO update(Long id, UserRequestDTO request);
    void delete(Long id);
}
