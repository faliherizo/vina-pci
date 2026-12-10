package ca.vinaitsolution.pci.locataire.application.critere;

import java.util.Optional;

/** Filtres du registre des tenants (ST-65, CA-2) : texte cherché sans casse dans le code ou le nom, statut. */
public record CriteresRegistre(Optional<String> recherche, Optional<Statut> statut) {

    public static final CriteresRegistre AUCUN = new CriteresRegistre(Optional.empty(), Optional.empty());

    /** Statut retenu par le filtre. */
    public enum Statut {
        ACTIF,
        SUSPENDU
    }

    public CriteresRegistre {
        recherche = recherche.map(String::strip).filter(texte -> !texte.isEmpty());
    }
}
