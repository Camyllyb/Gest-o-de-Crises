package br.edu.ifg.crises.security;

import br.edu.ifg.crises.dao.UsuarioDAO;
import br.edu.ifg.crises.entity.Usuario;
import br.edu.ifg.crises.enums.Permissao;
import br.edu.ifg.crises.exception.RegraNegocioException;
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
            throw new RegraNegocioException("Usuário autenticado não encontrado ou inativo.", 401);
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
            throw new RegraNegocioException("Usuário sem permissão: " + permissao.name(), 403);
        }
    }

    private String emailAutenticado() {
        if (securityIdentity == null || securityIdentity.isAnonymous()) {
            throw new RegraNegocioException("Usuário não autenticado.", 401);
        }
        String email = securityIdentity.getPrincipal() == null ? null : securityIdentity.getPrincipal().getName();
        if (email == null || email.isBlank()) {
            throw new RegraNegocioException("Usuário não autenticado.", 401);
        }
        return email;
    }
}