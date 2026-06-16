package com.gestaocrises.bo;

import com.gestaocrises.dao.AuditoriaDAO;
import com.gestaocrises.dto.AuditoriaResponseDTO;
import com.gestaocrises.entity.Auditoria;
import com.gestaocrises.enums.Permissao;
import com.gestaocrises.security.AutorizacaoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class AuditoriaBO {

    @Inject
    AuditoriaDAO auditoriaDAO;

    @Inject
    AutorizacaoService autorizacaoService;

    @Transactional
    public void registrar(String acao, String recurso, String metodoHttp, String caminho, String emailUsuario) {
        Auditoria auditoria = new Auditoria();
        auditoria.setAcao(acao);
        auditoria.setRecurso(recurso);
        auditoria.setMetodoHttp(metodoHttp);
        auditoria.setCaminho(caminho);
        auditoria.setEmailUsuario(emailUsuario);
        auditoria.setExecutadaEm(LocalDateTime.now());
        auditoriaDAO.salvar(auditoria);
    }

    public List<AuditoriaResponseDTO> listar() {
        autorizacaoService.exigirPermissao(Permissao.AUDITORIA_LISTAR);
        return auditoriaDAO.listarTodos().stream().map(this::toResponse).toList();
    }

    private AuditoriaResponseDTO toResponse(Auditoria auditoria) {
        return new AuditoriaResponseDTO(
                auditoria.getId(),
                auditoria.getAcao(),
                auditoria.getRecurso(),
                auditoria.getMetodoHttp(),
                auditoria.getCaminho(),
                auditoria.getEmailUsuario(),
                auditoria.getExecutadaEm()
        );
    }
}