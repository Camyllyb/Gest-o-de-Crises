package br.edu.ifg.crises.api;

import br.edu.ifg.crises.bo.AuditoriaBO;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

@Provider
@ApplicationScoped
@Priority(Priorities.USER)
public class AuditoriaFiltro implements ContainerRequestFilter, ContainerResponseFilter {

    @Inject
    AuditoriaBO auditoriaBO;

    @Inject
    SecurityIdentity securityIdentity;

    @Override
    public void filter(ContainerRequestContext requestContext) {
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
        String caminho = requestContext.getUriInfo().getPath();
        String recurso = requestContext.getUriInfo().getPathSegments().isEmpty()
                ? caminho
                : requestContext.getUriInfo().getPathSegments().get(0).getPath();
        String emailUsuario = securityIdentity != null && !securityIdentity.isAnonymous() && securityIdentity.getPrincipal() != null
                ? securityIdentity.getPrincipal().getName()
                : null;

        auditoriaBO.registrar(
                requestContext.getMethod() + " " + caminho,
                recurso,
                requestContext.getMethod(),
                caminho,
                emailUsuario
        );
    }
}