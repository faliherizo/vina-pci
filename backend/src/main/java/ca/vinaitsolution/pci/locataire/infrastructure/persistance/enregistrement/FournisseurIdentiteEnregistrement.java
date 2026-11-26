package ca.vinaitsolution.pci.locataire.infrastructure.persistance.enregistrement;

/** Forme stockée (JSONB) du fournisseur d'identité. */
public record FournisseurIdentiteEnregistrement(String emetteur, String adresseCles, String clientId, String audience, String etendue,
                                          String revendicationSujet, boolean estActif) {
}
