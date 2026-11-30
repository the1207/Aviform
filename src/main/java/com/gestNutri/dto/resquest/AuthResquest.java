package com.gestNutri.dto.resquest;

import jakarta.validation.constraints.NotBlank;

public record AuthResquest(
        @NotBlank(message = "L'identifiant est obligatoire") String email,
        @NotBlank(message = "Le mot de passe est obligatoire") String motDePasse) {
}
