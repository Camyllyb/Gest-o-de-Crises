package br.edu.ifg.crises.dto;

import java.time.LocalDateTime;

public record AuditoriaResponseDTO(Long id,
                                   String acao,
                                   String recurso,
                                   String metodoHttp,
                                   String caminho,
                                   String emailUsuario,
                                   LocalDateTime executadaEm) {
}