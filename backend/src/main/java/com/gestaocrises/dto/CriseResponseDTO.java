package com.gestaocrises.dto;

import com.gestaocrises.enums.GravidadeCrise;
import com.gestaocrises.enums.StatusCrise;

import java.time.LocalDateTime;

public record CriseResponseDTO(Long id,
                               String titulo,
                               String descricao,
                               String localizacao,
                               GravidadeCrise gravidade,
                               StatusCrise status,
                               String criadoPor,
                               String responsavel,
                               LocalDateTime criadaEm,
                               LocalDateTime atualizadaEm,
                               LocalDateTime encerradaEm) {
}