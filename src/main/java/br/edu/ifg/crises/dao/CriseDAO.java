package br.edu.ifg.crises.dao;

import br.edu.ifg.crises.entity.Crise;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class CriseDAO {

    @Inject
    EntityManager entityManager;

    @Transactional
    public Crise salvar(Crise crise) {
        if (crise.getId() == null) {
            entityManager.persist(crise);
            return crise;
        }
        return entityManager.merge(crise);
    }

    public Crise buscarPorId(Long id) {
        return entityManager.createQuery("""
                        select distinct c from Crise c
                        join fetch c.criadoPor cp
                        join fetch cp.perfil cpp
                        left join fetch cpp.permissoes
                        left join fetch c.responsavel r
                        left join fetch r.perfil rp
                        left join fetch rp.permissoes
                        where c.id = :id
                        """, Crise.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public List<Crise> listarTodos() {
        return entityManager.createQuery("""
                        select distinct c from Crise c
                        join fetch c.criadoPor cp
                        join fetch cp.perfil cpp
                        left join fetch cpp.permissoes
                        left join fetch c.responsavel r
                        left join fetch r.perfil rp
                        left join fetch rp.permissoes
                        order by c.id desc
                        """, Crise.class)
                .getResultList();
    }
}