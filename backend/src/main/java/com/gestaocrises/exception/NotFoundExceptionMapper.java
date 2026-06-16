package com.gestaocrises.exception;

import com.gestaocrises.dto.ErroResponseDTO;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.time.LocalDateTime;

@Provider
public class NotFoundExceptionMapper implements ExceptionMapper<NotFoundException> {

    @Override
    public Response toResponse(NotFoundException exception) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErroResponseDTO(Response.Status.NOT_FOUND.getStatusCode(), exception.getMessage(), LocalDateTime.now()))
                .build();
    }
}