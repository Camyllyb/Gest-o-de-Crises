package br.edu.ifg.crises.dao;

import br.edu.ifg.crises.entity.Perfil;
import br.edu.ifg.crises.enums.NomePerfil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class PerfilDAO {

    @Inject
    EntityManager entityManager;

    @Transactional
    public Perfil salvar(Perfil perfil) {
        if (perfil.getId() == null) {
            entityManager.persist(perfil);
            return perfil;
        }
        return entityManager.merge(perfil);
    }

    public Perfil buscarPorId(Long id) {
        return entityManager.find(Perfil.class, id);
    }

    public Perfil buscarPorNome(NomePerfil nome) {
        return entityManager.createQuery("""
                        select distinct p from Perfil p
                        left join fetch p.permissoes
                        where p.nome = :nome
                        """, Perfil.class)
                .setParameter("nome", nome)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public List<Perfil> listarTodos() {
        return entityManager.createQuery("""
                        select distinct p from Perfil p
                        left join fetch p.permissoes
                        order by p.id
                        """, Perfil.class)
                .getResultList();
    }
}