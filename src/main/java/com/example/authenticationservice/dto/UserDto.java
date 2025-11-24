package com.example.authenticationservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;
import lombok.Data;

@Data
public class UserDto {
    String userId;
    String firstName;
    String lastName;
    String email;
    @JsonFormat(pattern = "dd.MM.yyyy")
    LocalDate birthDate;
    String password;
}
