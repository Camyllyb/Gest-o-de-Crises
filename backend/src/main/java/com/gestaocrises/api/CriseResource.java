package com.gestaocrises.api;

import com.gestaocrises.bo.AtualizacaoCriseBO;
import com.gestaocrises.bo.CriseBO;
import com.gestaocrises.dto.AtualizacaoCriseRequestDTO;
import com.gestaocrises.dto.AtualizacaoCriseResponseDTO;
import com.gestaocrises.dto.CriseRequestDTO;
import com.gestaocrises.dto.CriseResponseDTO;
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

    @GET
    @Path("/{id}")
    public CriseResponseDTO buscarPorId(@PathParam("id") Long id) {
        return criseBO.buscarPorId(id);
    }

    @POST
    @Path("/{id}/atualizacoes")
    public AtualizacaoCriseResponseDTO atualizar(@PathParam("id") Long id, AtualizacaoCriseRequestDTO request) {
        return atualizacaoCriseBO.criar(id, request);
    }
}