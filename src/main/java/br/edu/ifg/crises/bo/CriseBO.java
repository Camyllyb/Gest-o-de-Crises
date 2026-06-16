package br.edu.ifg.crises.bo;

import br.edu.ifg.crises.dao.CriseDAO;
import br.edu.ifg.crises.dao.UsuarioDAO;
import br.edu.ifg.crises.dto.CriseRequestDTO;
import br.edu.ifg.crises.dto.CriseResponseDTO;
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