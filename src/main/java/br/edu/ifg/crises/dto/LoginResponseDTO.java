package br.edu.ifg.crises.dto;

import br.edu.ifg.crises.enums.NomePerfil;

public record LoginResponseDTO(String token, String nome, String email, NomePerfil perfil) {
}