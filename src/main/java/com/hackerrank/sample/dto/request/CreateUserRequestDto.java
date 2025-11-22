package com.hackerrank.sample.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequestDto {

    @Schema(description = "Nombre de usuario", example = "admin")
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50)
    private String username;

    @Schema(description = "Email", example = "johndoe@doe.com")
    @NotBlank(message = "Email is required")
    @Email
    private String email;

    @Schema(description = "Clave")
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    private String firstName;
    private String lastName;
    private String phone;
    @Schema(description = "Rol", example = "USER,ADMIN")
    private String Role;
}
