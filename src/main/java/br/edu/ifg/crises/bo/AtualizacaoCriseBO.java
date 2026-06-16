package br.edu.ifg.crises.bo;

import br.edu.ifg.crises.dao.AtualizacaoCriseDAO;
import br.edu.ifg.crises.dao.CriseDAO;
import br.edu.ifg.crises.dto.AtualizacaoCriseRequestDTO;
import br.edu.ifg.crises.dto.AtualizacaoCriseResponseDTO;
import br.edu.ifg.crises.entity.AtualizacaoCrise;
import br.edu.ifg.crises.entity.Crise;
import br.edu.ifg.crises.entity.Usuario;
import br.edu.ifg.crises.enums.Permissao;
import br.edu.ifg.crises.enums.StatusCrise;
import br.edu.ifg.crises.exception.NotFoundException;
import br.edu.ifg.crises.exception.RegraNegocioException;
import br.edu.ifg.crises.security.AutorizacaoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;

@ApplicationScoped
public class AtualizacaoCriseBO {

    @Inject
    AtualizacaoCriseDAO atualizacaoCriseDAO;

    @Inject
    CriseDAO criseDAO;

    @Inject
    AutorizacaoService autorizacaoService;

    @Transactional
    public AtualizacaoCriseResponseDTO criar(Long criseId, AtualizacaoCriseRequestDTO request) {
        autorizacaoService.exigirPermissao(Permissao.CRISE_ATUALIZAR);

        Crise crise = criseDAO.buscarPorId(criseId);
        if (crise == null) {
            throw new NotFoundException("Crise não encontrada.");
        }
        if (crise.getStatus() == StatusCrise.ENCERRADA) {
            throw new RegraNegocioException("Crise encerrada não pode receber atualização.");
        }
        if (request.descricao() == null || request.descricao().isBlank()) {
            throw new RegraNegocioException("Descrição da atualização é obrigatória.");
        }
        if (request.novoStatus() == null) {
            throw new RegraNegocioException("Novo status é obrigatório.");
        }

        Usuario usuario = autorizacaoService.usuarioAutenticado();

        AtualizacaoCrise atualizacao = new AtualizacaoCrise();
        atualizacao.setCrise(crise);
        atualizacao.setUsuario(usuario);
        atualizacao.setDescricao(request.descricao());
        atualizacao.setNovoStatus(request.novoStatus());
        atualizacao.setCriadaEm(LocalDateTime.now());

        crise.setStatus(request.novoStatus());
        crise.setAtualizadaEm(atualizacao.getCriadaEm());
        if (request.novoStatus() == StatusCrise.ENCERRADA) {
            crise.setEncerradaEm(atualizacao.getCriadaEm());
        }

        criseDAO.salvar(crise);
        AtualizacaoCrise salva = atualizacaoCriseDAO.salvar(atualizacao);
        return toResponse(salva);
    }

    private AtualizacaoCriseResponseDTO toResponse(AtualizacaoCrise atualizacaoCrise) {
        return new AtualizacaoCriseResponseDTO(
                atualizacaoCrise.getId(),
                atualizacaoCrise.getCrise().getId(),
                atualizacaoCrise.getUsuario().getNome(),
                atualizacaoCrise.getDescricao(),
                atualizacaoCrise.getNovoStatus(),
                atualizacaoCrise.getCriadaEm()
        );
    }
}