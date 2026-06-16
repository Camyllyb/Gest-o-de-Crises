package br.edu.ifg.crises.api;

import br.edu.ifg.crises.bo.AuthBO;
import br.edu.ifg.crises.dto.LoginRequestDTO;
import br.edu.ifg.crises.dto.LoginResponseDTO;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/auth")
@ApplicationScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AuthResource {

    @Inject
    AuthBO authBO;

    @POST
    @Path("/login")
    public LoginResponseDTO login(LoginRequestDTO request) {
        return authBO.login(request);
    }
}