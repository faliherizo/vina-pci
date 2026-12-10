package ca.vinaitsolution.pci.soutien.infrastructure.proprietes;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.ZoneId;

/** Fuseau des jours ouvrables de l'annexe 5 (ST-68) : celui de l'établissement client, America/Toronto par défaut. */
@ConfigurationProperties("pci.soutien")
public record ProprietesSoutien(ZoneId fuseau) {

    public ProprietesSoutien {
        fuseau = fuseau == null ? ZoneId.of("America/Toronto") : fuseau;
    }
}
