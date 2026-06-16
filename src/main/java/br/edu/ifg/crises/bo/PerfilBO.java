package br.edu.ifg.crises.bo;

import br.edu.ifg.crises.dao.PerfilDAO;
import br.edu.ifg.crises.dto.PerfilRequestDTO;
import br.edu.ifg.crises.dto.PerfilResponseDTO;
import br.edu.ifg.crises.entity.Perfil;
import br.edu.ifg.crises.enums.Permissao;
import br.edu.ifg.crises.exception.RegraNegocioException;
import br.edu.ifg.crises.security.AutorizacaoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class PerfilBO {

    @Inject
    PerfilDAO perfilDAO;

    @Inject
    AutorizacaoService autorizacaoService;

    @Transactional
    public PerfilResponseDTO criar(PerfilRequestDTO request) {
        autorizacaoService.exigirPermissao(Permissao.PERFIL_GERENCIAR);
        if (request.nome() == null) {
            throw new RegraNegocioException("Nome do perfil é obrigatório.");
        }
        if (request.permissoes() == null || request.permissoes().isEmpty()) {
            throw new RegraNegocioException("Ao menos uma permissão é obrigatória.");
        }

        if (perfilDAO.buscarPorNome(request.nome()) != null) {
            throw new RegraNegocioException("Já existe perfil com este nome.");
        }

        Perfil perfil = new Perfil();
        perfil.setNome(request.nome());
        perfil.setPermissoes(request.permissoes());

        return toResponse(perfilDAO.salvar(perfil));
    }

    public List<PerfilResponseDTO> listar() {
        autorizacaoService.exigirPermissao(Permissao.PERFIL_GERENCIAR);
        return perfilDAO.listarTodos().stream().map(this::toResponse).toList();
    }

    private PerfilResponseDTO toResponse(Perfil perfil) {
        return new PerfilResponseDTO(perfil.getId(), perfil.getNome(), perfil.getPermissoes());
    }
}