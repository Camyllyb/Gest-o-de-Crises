package br.edu.ifg.crises.dto;

import br.edu.ifg.crises.enums.GravidadeCrise;
import br.edu.ifg.crises.enums.StatusCrise;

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