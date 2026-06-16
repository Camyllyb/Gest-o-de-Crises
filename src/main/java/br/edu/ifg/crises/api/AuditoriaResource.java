package br.edu.ifg.crises.api;

import br.edu.ifg.crises.bo.AuditoriaBO;
import br.edu.ifg.crises.dto.AuditoriaResponseDTO;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.quarkus.security.Authenticated;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/auditorias")
@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
public class AuditoriaResource {

    @Inject
    AuditoriaBO auditoriaBO;

    @GET
    public List<AuditoriaResponseDTO> listar() {
        return auditoriaBO.listar();
    }
}