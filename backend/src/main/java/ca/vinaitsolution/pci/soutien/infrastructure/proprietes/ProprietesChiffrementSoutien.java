package ca.vinaitsolution.pci.soutien.infrastructure.proprietes;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Base64;

/**
 * Clé maîtresse (256 bits, Base64) dont dérive la clé des captures de chaque tenant (ADR 0060). Même secret que les données
 * patient, lu par ce module sans dépendre du module patient ; la dérivation HKDF sépare les usages.
 */
@ConfigurationProperties("pci.chiffrement")
public record ProprietesChiffrementSoutien(String cleMaitresse) {

    static final int OCTETS = 32;

    public ProprietesChiffrementSoutien {
        if (cleMaitresse == null || Base64.getDecoder().decode(cleMaitresse).length != OCTETS) {
            throw new IllegalArgumentException("pci.chiffrement.cle-maitresse doit contenir 32 octets encodés en Base64");
        }
    }

    public byte[] octetsCleMaitresse() {
        return Base64.getDecoder().decode(cleMaitresse);
    }

    /** La clé est un secret : elle n'apparaît dans aucun journal (CLAUDE.md, règle 12). */
    @Override
    public String toString() {
        return "ProprietesChiffrementSoutien[cleMaitresse=***]";
    }
}
