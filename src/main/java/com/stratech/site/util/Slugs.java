package com.stratech.site.util;

import java.text.Normalizer;
import java.util.Locale;

public final class Slugs {

    private Slugs() {
    }

    /** Adresse demandée, sinon l'adresse actuelle, sinon une adresse tirée du nom. Renommer ne casse pas les liens. */
    public static String choose(String requested, String current, String name) {
        if (requested != null && !requested.isBlank()) {
            return of(requested);
        }
        return current != null ? current : of(name);
    }

    /** "Contrôle d'accès" devient "controle-d-acces". */
    public static String of(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
    }
}
