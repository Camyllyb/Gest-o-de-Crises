package com.gestaocrises.bo;

import com.gestaocrises.dao.UsuarioDAO;
import com.gestaocrises.dto.LoginRequestDTO;
import com.gestaocrises.dto.LoginResponseDTO;
import com.gestaocrises.entity.Usuario;
import com.gestaocrises.exception.RegraNegocioException;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.mindrot.jbcrypt.BCrypt;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

@ApplicationScoped
public class AuthBO {

    @Inject
    UsuarioDAO usuarioDAO;

    public LoginResponseDTO login(LoginRequestDTO request) {
        validarTexto(request.email(), "E-mail é obrigatório.");
        validarTexto(request.senha(), "Senha é obrigatória.");

        Usuario usuario = usuarioDAO.buscarPorEmail(request.email());
        if (usuario == null || !usuario.isAtivo()) {
            throw new RegraNegocioException("Credenciais inválidas.", 401);
        }

        if (!BCrypt.checkpw(request.senha(), usuario.getSenhaHash())) {
            throw new RegraNegocioException("Credenciais inválidas.", 401);
        }

        String token = Jwt.issuer("gestao-crises")
                .upn(usuario.getEmail())
                .claim("nome", usuario.getNome())
                .claim("perfil", usuario.getPerfil().getNome().name())
                .expiresAt(Instant.now().plusMillis(TimeUnit.HOURS.toMillis(8)))
                .sign();

        return new LoginResponseDTO(
            token,
            usuario.getNome(),
            usuario.getEmail(),
            usuario.getPerfil().getNome(),
            usuario.getPerfil().getPermissoes()
        );
    }

    private void validarTexto(String valor, String mensagem) {
        if (valor == null || valor.isBlank()) {
            throw new RegraNegocioException(mensagem);
        }
    }
}