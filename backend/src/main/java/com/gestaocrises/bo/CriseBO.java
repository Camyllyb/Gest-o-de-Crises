package com.gestaocrises.bo;

import com.gestaocrises.dao.CriseDAO;
import com.gestaocrises.dao.UsuarioDAO;
import com.gestaocrises.dto.CriseRequestDTO;
import com.gestaocrises.dto.CriseResponseDTO;
import com.gestaocrises.entity.Crise;
import com.gestaocrises.entity.Usuario;
import com.gestaocrises.enums.Permissao;
import com.gestaocrises.enums.StatusCrise;
import com.gestaocrises.exception.NotFoundException;
import com.gestaocrises.exception.RegraNegocioException;
import com.gestaocrises.security.AutorizacaoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class CriseBO {

    @Inject
    CriseDAO criseDAO;

    @Inject
    UsuarioDAO usuarioDAO;

    @Inject
    AutorizacaoService autorizacaoService;

    @Transactional
    public CriseResponseDTO criar(CriseRequestDTO request) {
        autorizacaoService.exigirPermissao(Permissao.CRISE_CRIAR);
        validarTexto(request.titulo(), "Título é obrigatório.");
        validarTexto(request.descricao(), "Descrição é obrigatória.");
        validarTexto(request.localizacao(), "Localização é obrigatória.");
        if (request.gravidade() == null) {
            throw new RegraNegocioException("Gravidade é obrigatória.");
        }

        Usuario criadoPor = autorizacaoService.usuarioAutenticado();
        Usuario responsavel = null;
        if (request.responsavelId() != null) {
            responsavel = usuarioDAO.buscarPorId(request.responsavelId());
            if (responsavel == null) {
                throw new NotFoundException("Responsável não encontrado.");
            }
        }

        Crise crise = new Crise();
        crise.setTitulo(request.titulo());
        crise.setDescricao(request.descricao());
        crise.setLocalizacao(request.localizacao());
        crise.setGravidade(request.gravidade());
        crise.setStatus(StatusCrise.ABERTA);
        crise.setCriadoPor(criadoPor);
        crise.setResponsavel(responsavel);
        crise.setCriadaEm(LocalDateTime.now());

        return toResponse(criseDAO.salvar(crise));
    }

    public List<CriseResponseDTO> listar() {
        autorizacaoService.exigirPermissao(Permissao.CRISE_LISTAR);
        return criseDAO.listarTodos().stream().map(this::toResponse).toList();
    }

    public CriseResponseDTO buscarPorId(Long id) {
        autorizacaoService.exigirPermissao(Permissao.CRISE_LISTAR);
        Crise crise = criseDAO.buscarPorId(id);
        if (crise == null) {
            throw new NotFoundException("Crise não encontrada.");
        }
        return toResponse(crise);
    }

    private CriseResponseDTO toResponse(Crise crise) {
        return new CriseResponseDTO(
                crise.getId(),
                crise.getTitulo(),
                crise.getDescricao(),
                crise.getLocalizacao(),
                crise.getGravidade(),
                crise.getStatus(),
                crise.getCriadoPor() == null ? null : crise.getCriadoPor().getNome(),
                crise.getResponsavel() == null ? null : crise.getResponsavel().getNome(),
                crise.getCriadaEm(),
                crise.getAtualizadaEm(),
                crise.getEncerradaEm()
        );
    }

    private void validarTexto(String valor, String mensagem) {
        if (valor == null || valor.isBlank()) {
            throw new RegraNegocioException(mensagem);
        }
    }
}