package ca.vinaitsolution.pci.transmission.infrastructure.proprietes;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/** Distribution planifiée des transmissions (ST-07 a) : active ou non, et sa cadence (une minute par défaut). */
@ConfigurationProperties("pci.transmission")
public record ProprietesTransmission(boolean distributionActive, Duration intervalle) {

    public ProprietesTransmission {
        intervalle = intervalle == null ? Duration.ofMinutes(1) : intervalle;
    }
}
