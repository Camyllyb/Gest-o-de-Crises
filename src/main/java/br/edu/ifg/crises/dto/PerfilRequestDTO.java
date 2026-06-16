package br.edu.ifg.crises.dto;

import br.edu.ifg.crises.enums.NomePerfil;
import br.edu.ifg.crises.enums.Permissao;

import java.util.Set;

public record PerfilRequestDTO(NomePerfil nome, Set<Permissao> permissoes) {
}