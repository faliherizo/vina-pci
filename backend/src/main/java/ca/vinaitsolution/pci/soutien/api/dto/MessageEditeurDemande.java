package ca.vinaitsolution.pci.soutien.api.dto;

/** Réponse du soutien de l'éditeur (ST-68, CA-5) ; {@code attendreDemandeur} met le billet en attente de la personne. */
public record MessageEditeurDemande(String texte, boolean attendreDemandeur) {

    @Override
    public String toString() {
        return "MessageEditeurDemande[" + attendreDemandeur + "]";
    }
}
