package br.edu.ifg.crises.dao;

import br.edu.ifg.crises.entity.Auditoria;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class AuditoriaDAO {

    @Inject
    EntityManager entityManager;

    @Transactional
    public Auditoria salvar(Auditoria auditoria) {
        if (auditoria.getId() == null) {
            entityManager.persist(auditoria);
            return auditoria;
        }
        return entityManager.merge(auditoria);
    }

    public List<Auditoria> listarTodos() {
        return entityManager.createQuery("select a from Auditoria a order by a.executadaEm desc", Auditoria.class)
                .getResultList();
    }
}