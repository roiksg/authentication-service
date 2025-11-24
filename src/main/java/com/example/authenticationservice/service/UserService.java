package com.example.authenticationservice.service;

import com.example.authenticationservice.dto.JwtAuthenticationDto;
import com.example.authenticationservice.dto.RefreshTokenDto;
import com.example.authenticationservice.dto.UserCredentialsDto;
import com.example.authenticationservice.dto.UserDto;
import javax.naming.AuthenticationException;
import org.springframework.data.crossstore.ChangeSetPersister;

public interface UserService {
    JwtAuthenticationDto singIn(UserCredentialsDto userCredentialsDto) throws AuthenticationException;
    JwtAuthenticationDto refreshToken(RefreshTokenDto refreshTokenDto) throws Exception;
    UserDto getUserById(String id) throws ChangeSetPersister.NotFoundException;
    UserDto getUserByEmail(String email) throws ChangeSetPersister.NotFoundException;
    String addUser(UserDto user);
    void logout(String refreshToken);
}
