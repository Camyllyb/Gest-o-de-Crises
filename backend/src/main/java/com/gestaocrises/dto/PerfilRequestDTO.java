package com.gestaocrises.dto;

import com.gestaocrises.enums.NomePerfil;
import com.gestaocrises.enums.Permissao;

import java.util.Set;

public record PerfilRequestDTO(NomePerfil nome, Set<Permissao> permissoes) {
}