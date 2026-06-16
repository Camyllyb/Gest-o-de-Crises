package com.gestaocrises.exception;

import com.gestaocrises.dto.ErroResponseDTO;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.time.LocalDateTime;

@Provider
public class RegraNegocioExceptionMapper implements ExceptionMapper<RegraNegocioException> {

    @Override
    public Response toResponse(RegraNegocioException exception) {
        return Response.status(exception.getStatusHttp())
                .entity(new ErroResponseDTO(exception.getStatusHttp(), exception.getMessage(), LocalDateTime.now()))
                .build();
    }
}