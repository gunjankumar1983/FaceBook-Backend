package com.facebook.user.service;

import java.util.List;

import com.facebook.user.dto.LoginDTO;
import com.facebook.user.dto.UserDTO;
import com.facebook.user.exception.FacebookException;

public interface UserService {

    Long registerUser(UserDTO userDTO) throws FacebookException;

    Long loginUser(LoginDTO loginDTO) throws FacebookException;

    void resetPassword(LoginDTO loginDTO) throws FacebookException;

    void updateUser(UserDTO profileDTO) throws FacebookException;

    String getUsername(Long userId) throws FacebookException;

    Long getUserId(String username) throws FacebookException;

    UserDTO getUser(Long id) throws FacebookException;

    List<UserDTO> getAllUsers();

    List<UserDTO> searchUsers(String searchInput);
}
