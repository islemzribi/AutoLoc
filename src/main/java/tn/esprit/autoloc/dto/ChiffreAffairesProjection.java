package tn.esprit.autoloc.dto;

import java.math.BigDecimal;

/**
 * Projection du chiffre d'affaires par agence (partie B.2).
 * Un record sert directement de cible à l'expression de constructeur JPQL.
 */
public record ChiffreAffairesProjection(
        Long agenceId,
        String nomAgence,
        BigDecimal chiffreAffaires) {
}
