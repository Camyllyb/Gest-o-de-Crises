package br.edu.ifg.crises.dao;

import br.edu.ifg.crises.entity.AtualizacaoCrise;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class AtualizacaoCriseDAO {

    @Inject
    EntityManager entityManager;

    @Transactional
    public AtualizacaoCrise salvar(AtualizacaoCrise atualizacaoCrise) {
        if (atualizacaoCrise.getId() == null) {
            entityManager.persist(atualizacaoCrise);
            return atualizacaoCrise;
        }
        return entityManager.merge(atualizacaoCrise);
    }

    public List<AtualizacaoCrise> listarPorCrise(Long criseId) {
        return entityManager.createQuery("""
                        select a from AtualizacaoCrise a
                        join fetch a.crise c
                        join fetch a.usuario u
                        where c.id = :criseId
                        order by a.id desc
                        """, AtualizacaoCrise.class)
                .setParameter("criseId", criseId)
                .getResultList();
    }
}