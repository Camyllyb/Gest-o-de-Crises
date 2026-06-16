package com.gestaocrises.dto;

import com.gestaocrises.enums.GravidadeCrise;

public record CriseRequestDTO(String titulo, String descricao, String localizacao, GravidadeCrise gravidade, Long responsavelId) {
}