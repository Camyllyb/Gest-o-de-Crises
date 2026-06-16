package br.edu.ifg.crises.api;

import br.edu.ifg.crises.bo.AtualizacaoCriseBO;
import br.edu.ifg.crises.bo.CriseBO;
import br.edu.ifg.crises.dto.AtualizacaoCriseRequestDTO;
import br.edu.ifg.crises.dto.AtualizacaoCriseResponseDTO;
import br.edu.ifg.crises.dto.CriseRequestDTO;
import br.edu.ifg.crises.dto.CriseResponseDTO;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.quarkus.security.Authenticated;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/crises")
@ApplicationScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
public class CriseResource {

    @Inject
    CriseBO criseBO;

    @Inject
    AtualizacaoCriseBO atualizacaoCriseBO;

    @POST
    public CriseResponseDTO criar(CriseRequestDTO request) {
        return criseBO.criar(request);
    }

    @GET
    public List<CriseResponseDTO> listar() {
        return criseBO.listar();
    }

    @POST
    @Path("/{id}/atualizacoes")
    public AtualizacaoCriseResponseDTO atualizar(@PathParam("id") Long id, AtualizacaoCriseRequestDTO request) {
        return atualizacaoCriseBO.criar(id, request);
    }
}