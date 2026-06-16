package br.edu.ifg.crises.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

@Provider
public class RegraNegocioExceptionMapper implements ExceptionMapper<RegraNegocioException> {

    @Override
    public Response toResponse(RegraNegocioException exception) {
        return Response.status(exception.getStatusHttp())
                .entity(Map.of("mensagem", exception.getMessage()))
                .build();
    }
}