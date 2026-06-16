package br.edu.ifg.crises.bo;

import br.edu.ifg.crises.dao.PerfilDAO;
import br.edu.ifg.crises.dao.UsuarioDAO;
import br.edu.ifg.crises.entity.Perfil;
import br.edu.ifg.crises.entity.Usuario;
import br.edu.ifg.crises.enums.NomePerfil;
import br.edu.ifg.crises.enums.Permissao;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import org.mindrot.jbcrypt.BCrypt;

import java.time.LocalDateTime;
import java.util.EnumSet;

@ApplicationScoped
public class InicializacaoDados {

    @Inject
    PerfilDAO perfilDAO;

    @Inject
    UsuarioDAO usuarioDAO;

    @Transactional
    void onStart(@Observes StartupEvent event) {
        Perfil admin = garantirPerfil(NomePerfil.ADMIN, EnumSet.allOf(Permissao.class));
        garantirPerfil(NomePerfil.OPERADOR, EnumSet.of(Permissao.CRISE_CRIAR, Permissao.CRISE_LISTAR, Permissao.CRISE_ATUALIZAR));
        garantirPerfil(NomePerfil.VISUALIZADOR, EnumSet.of(Permissao.CRISE_LISTAR));

        Usuario usuarioAdmin = usuarioDAO.buscarPorEmail("admin@email.com");
        if (usuarioAdmin == null) {
            usuarioAdmin = new Usuario();
            usuarioAdmin.setNome("Admin do Sistema");
            usuarioAdmin.setEmail("admin@email.com");
            usuarioAdmin.setSenhaHash(BCrypt.hashpw("123456", BCrypt.gensalt()));
            usuarioAdmin.setAtivo(true);
            usuarioAdmin.setPerfil(admin);
            usuarioAdmin.setCriadoEm(LocalDateTime.now());
        } else {
            usuarioAdmin.setNome("Admin do Sistema");
            usuarioAdmin.setSenhaHash(BCrypt.hashpw("123456", BCrypt.gensalt()));
            usuarioAdmin.setAtivo(true);
            usuarioAdmin.setPerfil(admin);
        }
        usuarioDAO.salvar(usuarioAdmin);
    }

    private Perfil garantirPerfil(NomePerfil nome, java.util.Set<Permissao> permissoes) {
        Perfil perfil = perfilDAO.buscarPorNome(nome);
        if (perfil == null) {
            perfil = new Perfil();
            perfil.setNome(nome);
        }
        perfil.setPermissoes(permissoes);
        return perfilDAO.salvar(perfil);
    }
}