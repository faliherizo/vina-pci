package ca.vinaitsolution.pci.soutien.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Objects;
import java.util.Optional;

/** Signalement d'un problème par une personne du tenant (ST-68, CA-1). */
public record SignalerBilletCommande(LocataireId locataire, Acteur demandeur, Saisie saisie) {

    /** Signalement tel que saisi, avant validation ; les deux consentements de l'ADR 0060. */
    public record Saisie(String titre, String description, String priorite, String ecran, Optional<CaptureSaisie> capture,
                         boolean consentementEnvoi, boolean attestationCapture) {

        @Override
        public String toString() {
            return "Saisie[" + priorite + "]";
        }
    }

    /** Capture reçue avec un signalement : octets décodés et type annoncé (vérifié ensuite par sa signature). Jamais journalisée. */
    public static final class CaptureSaisie {

        private final byte[] octets;
        private final String media;

        public CaptureSaisie(byte[] octets, String media) {
            this.octets = Objects.requireNonNull(octets, "octets").clone();
            this.media = media == null ? "" : media;
        }

        public byte[] octets() {
            return octets.clone();
        }

        public String media() {
            return media;
        }

        @Override
        public String toString() {
            return "CaptureSaisie[" + media + "]";
        }
    }
}
