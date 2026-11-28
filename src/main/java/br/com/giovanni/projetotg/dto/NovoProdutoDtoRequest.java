package br.com.giovanni.projetotg.dto;

import java.time.Instant;

public record NovoProdutoDtoRequest(
        String nome,
        Double valor,
        long idMercado,
        Instant vistoEm
) {
}
