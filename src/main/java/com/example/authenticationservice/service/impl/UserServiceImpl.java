package com.example.authenticationservice.service.impl;

import com.example.authenticationservice.dto.JwtAuthenticationDto;
import com.example.authenticationservice.dto.RefreshTokenDto;
import com.example.authenticationservice.dto.UserCredentialsDto;
import com.example.authenticationservice.dto.UserDto;
import com.example.authenticationservice.entity.RefreshToken;
import com.example.authenticationservice.entity.User;
import com.example.authenticationservice.mapper.UserMapper;
import com.example.authenticationservice.repository.UserRepository;
import com.example.authenticationservice.security.jwt.JwtService;
import com.example.authenticationservice.security.jwt.RefreshTokenService;
import com.example.authenticationservice.service.UserService;
import java.util.Optional;
import java.util.UUID;
import javax.naming.AuthenticationException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;

    @Override
    public JwtAuthenticationDto singIn(UserCredentialsDto credentials) throws AuthenticationException {
        User user = findByCredentials(credentials);

        String accessToken = jwtService.generateAccessToken(user.getUserId().toString(), user.getRole());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        JwtAuthenticationDto dto = new JwtAuthenticationDto();
        dto.setToken(accessToken);
        dto.setRefreshToken(refreshToken.getToken());
        return dto;
    }

    @Override
    public JwtAuthenticationDto refreshToken(RefreshTokenDto dto) {
        RefreshToken refreshToken = refreshTokenService.verifyAndGet(dto.getRefreshToken());
        User user = refreshToken.getUser();

        String newAccessToken = jwtService.generateAccessToken(user.getUserId().toString(), user.getRole());

        JwtAuthenticationDto response = new JwtAuthenticationDto();
        response.setToken(newAccessToken);
        response.setRefreshToken(refreshToken.getToken());
        return response;
    }

    @Override
    public void logout(String refreshToken) {
        refreshTokenService.revokeToken(refreshToken);
        SecurityContextHolder.clearContext();
    }

    @Override
    @Transactional
    public UserDto getUserById(String id) throws ChangeSetPersister.NotFoundException {
        return userMapper.toDto(userRepository.findByUserId(UUID.fromString(id))
            .orElseThrow(ChangeSetPersister.NotFoundException::new));
    }

    @Override
    @Transactional
    public UserDto getUserByEmail(String email) throws ChangeSetPersister.NotFoundException {
        return userMapper.toDto(userRepository.findByEmail(email)
            .orElseThrow(ChangeSetPersister.NotFoundException::new));
    }

    @Override
    public String addUser(UserDto userDto){
        User user = userMapper.toEntity(userDto);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
        return "User added";
    }

    private User findByCredentials(UserCredentialsDto userCredentialsDto) throws AuthenticationException {
        Optional<User> optionalUser = userRepository.findByEmail(userCredentialsDto.getEmail());
        if (optionalUser.isPresent()){
            User user = optionalUser.get();
            if (passwordEncoder.matches(userCredentialsDto.getPassword(), user.getPassword())){
                return user;
            }
        }
        throw new AuthenticationException("Email or password is not correct");
    }

    private User findByEmail(String email) throws Exception {
        return userRepository.findByEmail(email).orElseThrow(()->
            new Exception(String.format("User with email %s not found", email)));
    }
}
