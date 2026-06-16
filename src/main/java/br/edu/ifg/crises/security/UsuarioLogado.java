package br.edu.ifg.crises.security;

import br.edu.ifg.crises.enums.NomePerfil;
import br.edu.ifg.crises.enums.Permissao;

import java.util.Set;

public record UsuarioLogado(Long id, String nome, String email, NomePerfil perfil, Set<Permissao> permissoes) {

    public boolean possuiPermissao(Permissao permissao) {
        return permissoes != null && permissoes.contains(permissao);
    }
}