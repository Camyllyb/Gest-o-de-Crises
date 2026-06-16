package com.gestaocrises.dto;

import com.gestaocrises.enums.NomePerfil;
import com.gestaocrises.enums.Permissao;

import java.util.Set;

public record PerfilResponseDTO(Long id, NomePerfil nome, Set<Permissao> permissoes) {
}