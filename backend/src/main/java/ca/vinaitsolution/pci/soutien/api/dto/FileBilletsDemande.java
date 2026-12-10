package ca.vinaitsolution.pci.soutien.api.dto;

/** Filtres de la file des billets (paramètres de requête) : priorité, statut, billets ouverts seulement. Absents = sans filtre. */
public record FileBilletsDemande(String priorite, String statut, Boolean ouverts) {

    public boolean ouvertsSeulement() {
        return Boolean.TRUE.equals(ouverts);
    }
}
