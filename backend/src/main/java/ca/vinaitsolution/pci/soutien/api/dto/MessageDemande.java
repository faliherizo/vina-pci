package ca.vinaitsolution.pci.soutien.api.dto;

/** Message du demandeur sur son billet (ST-68, CA-3). */
public record MessageDemande(String texte) {

    @Override
    public String toString() {
        return "MessageDemande";
    }
}
