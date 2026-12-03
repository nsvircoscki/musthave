package com.musthave.api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record UpdateProfileRequest(

        @NotBlank(message = "Informe o nome de usuário")
        @Size(min = 3, max = 50, message = "O nome de usuário deve ter entre 3 e 50 caracteres")
        @Pattern(regexp = "^[a-zA-Z0-9._]+$", message = "Use só letras, números, ponto e _")
        String username,

        @NotNull(message = "Informe a data de nascimento")
        @Past(message = "A data de nascimento deve estar no passado")
        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate birthDate
) {}
