package com.gestaocrises.bo;

import com.gestaocrises.dao.PerfilDAO;
import com.gestaocrises.dao.UsuarioDAO;
import com.gestaocrises.dto.UsuarioRequestDTO;
import com.gestaocrises.dto.UsuarioResponseDTO;
import com.gestaocrises.entity.Perfil;
import com.gestaocrises.entity.Usuario;
import com.gestaocrises.enums.Permissao;
import com.gestaocrises.exception.NotFoundException;
import com.gestaocrises.exception.RegraNegocioException;
import com.gestaocrises.security.AutorizacaoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import org.mindrot.jbcrypt.BCrypt;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class UsuarioBO {

    @Inject
    UsuarioDAO usuarioDAO;

    @Inject
    PerfilDAO perfilDAO;

    @Inject
    AutorizacaoService autorizacaoService;

    @Transactional
    public UsuarioResponseDTO criar(UsuarioRequestDTO request) {
        autorizacaoService.exigirPermissao(Permissao.USUARIO_CRIAR);
        validarTexto(request.nome(), "Nome é obrigatório.");
        validarTexto(request.email(), "E-mail é obrigatório.");
        validarTexto(request.senha(), "Senha é obrigatória.");

        if (usuarioDAO.buscarPorEmail(request.email()) != null) {
            throw new RegraNegocioException("Já existe usuário com este e-mail.");
        }

        Perfil perfil = perfilDAO.buscarPorId(request.perfilId());
        if (perfil == null) {
            throw new NotFoundException("Perfil não encontrado.");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(request.nome());
        usuario.setEmail(request.email());
        usuario.setSenhaHash(BCrypt.hashpw(request.senha(), BCrypt.gensalt()));
        usuario.setAtivo(request.ativo() == null || request.ativo());
        usuario.setPerfil(perfil);
        usuario.setCriadoEm(LocalDateTime.now());

        return toResponse(usuarioDAO.salvar(usuario));
    }

    public List<UsuarioResponseDTO> listar() {
        autorizacaoService.exigirPermissao(Permissao.USUARIO_LISTAR);
        return usuarioDAO.listarTodos().stream().map(this::toResponse).toList();
    }

    private UsuarioResponseDTO toResponse(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.isAtivo(),
                usuario.getPerfil() == null ? null : usuario.getPerfil().getNome(),
                usuario.getCriadoEm()
        );
    }

    private void validarTexto(String valor, String mensagem) {
        if (valor == null || valor.isBlank()) {
            throw new RegraNegocioException(mensagem);
        }
    }
}