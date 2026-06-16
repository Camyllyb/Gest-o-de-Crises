package br.edu.ifg.crises.dao;

import br.edu.ifg.crises.entity.Usuario;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class UsuarioDAO {

    @Inject
    EntityManager entityManager;

    @Transactional
    public Usuario salvar(Usuario usuario) {
        if (usuario.getId() == null) {
            entityManager.persist(usuario);
            return usuario;
        }
        return entityManager.merge(usuario);
    }

    public Usuario buscarPorId(Long id) {
        return entityManager.find(Usuario.class, id);
    }

    public Usuario buscarPorEmail(String email) {
        return entityManager.createQuery("""
                        select distinct u from Usuario u
                        join fetch u.perfil p
                        left join fetch p.permissoes
                        where lower(u.email) = lower(:email)
                        """, Usuario.class)
                .setParameter("email", email)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public List<Usuario> listarTodos() {
        return entityManager.createQuery("""
                        select distinct u from Usuario u
                        join fetch u.perfil p
                        left join fetch p.permissoes
                        order by u.id
                        """, Usuario.class)
                .getResultList();
    }
}