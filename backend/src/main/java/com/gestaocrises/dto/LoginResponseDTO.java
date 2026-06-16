package com.gestaocrises.dto;

import com.gestaocrises.enums.NomePerfil;
import com.gestaocrises.enums.Permissao;

import java.util.Set;

public record LoginResponseDTO(String token, String nome, String email, NomePerfil perfil, Set<Permissao> permissoes) {
}