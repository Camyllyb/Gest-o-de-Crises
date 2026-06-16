package br.edu.ifg.crises.dto;

public record UsuarioRequestDTO(String nome, String email, String senha, Long perfilId, Boolean ativo) {
}