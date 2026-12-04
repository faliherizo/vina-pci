package ca.vinaitsolution.pci.parcours.application.vue;

import java.util.Objects;

/** Type d'admission reçu (PV1-4, ST-33) : code du système source, tel que conservé sur le séjour, avant toute traduction. */
public record TypeAdmissionVue(String systeme, String code) {

    public TypeAdmissionVue {
        Objects.requireNonNull(systeme, "systeme");
        Objects.requireNonNull(code, "code");
    }
}
