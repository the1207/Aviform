package com.gestNutri.entities;

/**
 * Rôles disponibles dans l'application.
 * <p>
 * Toutes les actions métier (matières premières, profils, optimisation, formules)
 * sont accessibles aux deux rôles. Seule la gestion des comptes est réservée
 * à l'administrateur.
 */
public enum Role {
    UTILISATEUR,
    ADMINISTRATEUR
}
