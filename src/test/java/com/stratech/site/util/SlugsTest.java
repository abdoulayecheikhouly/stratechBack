package com.stratech.site.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SlugsTest {

    @Test
    void removesAccentsAndPunctuation() {
        assertThat(Slugs.of("Contrôle d'accès")).isEqualTo("controle-d-acces");
        assertThat(Slugs.of("  Écran 24 pouces ! ")).isEqualTo("ecran-24-pouces");
    }

    @Test
    void renamingKeepsTheAddress() {
        assertThat(Slugs.choose(null, "ecran-24-pouces", "Écran 27 pouces")).isEqualTo("ecran-24-pouces");
        assertThat(Slugs.choose("", null, "Écran 27 pouces")).isEqualTo("ecran-27-pouces");
    }
}
