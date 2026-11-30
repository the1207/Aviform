package com.gestNutri.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Convertit les rôles stockés en base.
 * <p>
 * Les anciens rôles (NUTRITIONNISTE, GESTIONNAIRE_ACHATS, OPERATEUR_ATELIER)
 * sont automatiquement relus comme UTILISATEUR afin que les bases existantes
 * restent compatibles après la réduction à deux rôles.
 */
@Converter
public class RoleConverter implements AttributeConverter<Role, String> {

    @Override
    public String convertToDatabaseColumn(Role role) {
        return role == null ? null : role.name();
    }

    @Override
    public Role convertToEntityAttribute(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        return switch (valeur.trim().toUpperCase()) {
            case "ADMINISTRATEUR" -> Role.ADMINISTRATEUR;
            case "UTILISATEUR", "NUTRITIONNISTE", "GESTIONNAIRE_ACHATS", "OPERATEUR_ATELIER" -> Role.UTILISATEUR;
            default -> Role.UTILISATEUR;
        };
    }
}
