package br.com.giovanni.projetotg.dto;

import java.time.Instant;

public record ProdutoDtoResponse(
        String nome,
        Double valor,
        long id,
        MercadoDtoSummary mercado,
        UsuarioDtoSummary usuario,
        long totalCorreto,
        long totalIncorreto,
        Instant vistoEm,
        Instant criadoEm,
        Instant editadoEm
) {
}
