package br.edu.ifg.crises.api;

import br.edu.ifg.crises.bo.PerfilBO;
import br.edu.ifg.crises.dto.PerfilRequestDTO;
import br.edu.ifg.crises.dto.PerfilResponseDTO;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.quarkus.security.Authenticated;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/perfis")
@ApplicationScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
public class PerfilResource {

    @Inject
    PerfilBO perfilBO;

    @POST
    public PerfilResponseDTO criar(PerfilRequestDTO request) {
        return perfilBO.criar(request);
    }

    @GET
    public List<PerfilResponseDTO> listar() {
        return perfilBO.listar();
    }
}