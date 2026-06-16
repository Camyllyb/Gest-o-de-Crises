package com.gestaocrises.exception;

import com.gestaocrises.dto.ErroResponseDTO;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.time.LocalDateTime;

@Provider
public class NaoAutorizadoExceptionMapper implements ExceptionMapper<NaoAutorizadoException> {

    @Override
    public Response toResponse(NaoAutorizadoException exception) {
        return Response.status(Response.Status.UNAUTHORIZED)
                .entity(new ErroResponseDTO(Response.Status.UNAUTHORIZED.getStatusCode(), exception.getMessage(), LocalDateTime.now()))
                .build();
    }
}