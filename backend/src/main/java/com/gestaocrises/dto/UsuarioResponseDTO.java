package com.gestaocrises.dto;

import com.gestaocrises.enums.NomePerfil;

import java.time.LocalDateTime;

public record UsuarioResponseDTO(Long id, String nome, String email, Boolean ativo, NomePerfil perfil, LocalDateTime criadoEm) {
}