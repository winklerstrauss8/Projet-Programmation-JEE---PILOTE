package iai.pilote.dto;

import iai.pilote.dto.LoginRequest;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank
        String username,

        @NotBlank
        String motDePasse) {
}