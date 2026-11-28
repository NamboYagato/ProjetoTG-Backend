package br.com.giovanni.projetotg.dto;

import java.time.Instant;

public record EditarProdutoDtoRequest(
        Double valor,
        Instant vistoEm
) {
}
