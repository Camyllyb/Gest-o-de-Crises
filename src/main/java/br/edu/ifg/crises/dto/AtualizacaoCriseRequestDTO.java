package br.edu.ifg.crises.dto;

import br.edu.ifg.crises.enums.StatusCrise;

public record AtualizacaoCriseRequestDTO(String descricao, StatusCrise novoStatus) {
}