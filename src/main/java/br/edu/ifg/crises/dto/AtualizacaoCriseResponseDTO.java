package br.edu.ifg.crises.dto;

import br.edu.ifg.crises.enums.StatusCrise;

import java.time.LocalDateTime;

public record AtualizacaoCriseResponseDTO(Long id,
                                          Long criseId,
                                          String usuario,
                                          String descricao,
                                          StatusCrise novoStatus,
                                          LocalDateTime criadaEm) {
}