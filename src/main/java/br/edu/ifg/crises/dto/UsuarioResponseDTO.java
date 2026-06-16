package br.edu.ifg.crises.dto;

import br.edu.ifg.crises.enums.NomePerfil;

import java.time.LocalDateTime;

public record UsuarioResponseDTO(Long id, String nome, String email, Boolean ativo, NomePerfil perfil, LocalDateTime criadoEm) {
}