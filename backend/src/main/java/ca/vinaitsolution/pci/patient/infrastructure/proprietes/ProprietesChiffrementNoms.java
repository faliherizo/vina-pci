package ca.vinaitsolution.pci.patient.infrastructure.proprietes;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/** Migration planifiée des noms en clair (ST-39, ADR 0040) : active ou non, cadence (une heure) et taille d'un lot (500). */
@ConfigurationProperties("pci.patient.chiffrement-noms")
public record ProprietesChiffrementNoms(boolean actif, Duration intervalle, Integer lot) {

    static final int LOT_PAR_DEFAUT = 500;

    public ProprietesChiffrementNoms {
        intervalle = intervalle == null ? Duration.ofHours(1) : intervalle;
        lot = lot == null ? LOT_PAR_DEFAUT : lot;
    }
}
