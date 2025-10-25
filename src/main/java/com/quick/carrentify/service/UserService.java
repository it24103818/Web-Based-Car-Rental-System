package com.quick.carrentify.service;

import com.quick.carrentify.dto.UserDTO;

import java.util.List;

public interface UserService {
    List<UserDTO> getAllUsers();
    UserDTO getUserById(Long id);
    UserDTO createUser(UserDTO userDTO);
    UserDTO updateUser(UserDTO userDTO);
    void deleteUser(Long id);
    UserDTO registerCustomer(UserDTO userDTO);
}