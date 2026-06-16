package br.edu.ifg.crises.dto;

import br.edu.ifg.crises.enums.GravidadeCrise;

public record CriseRequestDTO(String titulo, String descricao, String localizacao, GravidadeCrise gravidade, Long responsavelId) {
}