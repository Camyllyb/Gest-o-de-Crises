package com.gestaocrises.security;

import com.gestaocrises.enums.NomePerfil;
import com.gestaocrises.enums.Permissao;

import java.util.Set;

public record UsuarioLogado(Long id, String nome, String email, NomePerfil perfil, Set<Permissao> permissoes) {

    public boolean possuiPermissao(Permissao permissao) {
        return permissoes != null && permissoes.contains(permissao);
    }
}