package com.gestaocrises.dto;

import com.gestaocrises.enums.StatusCrise;

import java.time.LocalDateTime;

public record AtualizacaoCriseResponseDTO(Long id,
                                          Long criseId,
                                          String usuario,
                                          String descricao,
                                          StatusCrise novoStatus,
                                          LocalDateTime criadaEm) {
}