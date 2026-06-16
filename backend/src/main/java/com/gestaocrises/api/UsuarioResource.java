package com.gestaocrises.api;

import com.gestaocrises.bo.UsuarioBO;
import com.gestaocrises.dto.UsuarioRequestDTO;
import com.gestaocrises.dto.UsuarioResponseDTO;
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

@Path("/usuarios")
@ApplicationScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
public class UsuarioResource {

    @Inject
    UsuarioBO usuarioBO;

    @POST
    public UsuarioResponseDTO criar(UsuarioRequestDTO request) {
        return usuarioBO.criar(request);
    }

    @GET
    public List<UsuarioResponseDTO> listar() {
        return usuarioBO.listar();
    }
}