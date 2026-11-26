package ca.vinaitsolution.pci.locataire.api.dto;

public record FournisseurIdentiteDemande(String emetteur, String adresseCles, String clientId, String audience, String etendue,
                                         String revendicationSujet, boolean estActif,
                                         boolean estVisibleAuChoix) {
}
