package com.gestaocrises.dto;

import com.gestaocrises.enums.StatusCrise;

public record AtualizacaoCriseRequestDTO(String descricao, StatusCrise novoStatus) {
}