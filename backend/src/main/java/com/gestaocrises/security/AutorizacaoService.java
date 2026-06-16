package com.gestaocrises.security;

import com.gestaocrises.dao.UsuarioDAO;
import com.gestaocrises.entity.Usuario;
import com.gestaocrises.enums.Permissao;
import com.gestaocrises.exception.NaoAutorizadoException;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class AutorizacaoService {

    @Inject
    SecurityIdentity securityIdentity;

    @Inject
    UsuarioDAO usuarioDAO;

    public Usuario usuarioAutenticado() {
        String email = emailAutenticado();
        Usuario usuario = usuarioDAO.buscarPorEmail(email);
        if (usuario == null || !usuario.isAtivo()) {
            throw new NaoAutorizadoException("Usuário autenticado não encontrado ou inativo.");
        }
        return usuario;
    }

    public UsuarioLogado usuarioLogado() {
        Usuario usuario = usuarioAutenticado();
        return new UsuarioLogado(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil().getNome(),
                usuario.getPerfil().getPermissoes()
        );
    }

    public void exigirPermissao(Permissao permissao) {
        if (!usuarioLogado().possuiPermissao(permissao)) {
            throw new NaoAutorizadoException("Usuário sem permissão: " + permissao.name());
        }
    }

    private String emailAutenticado() {
        if (securityIdentity == null || securityIdentity.isAnonymous()) {
            throw new NaoAutorizadoException("Usuário não autenticado.");
        }
        String email = securityIdentity.getPrincipal() == null ? null : securityIdentity.getPrincipal().getName();
        if (email == null || email.isBlank()) {
            throw new NaoAutorizadoException("Usuário não autenticado.");
        }
        return email;
    }
}