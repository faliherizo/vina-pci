package ca.vinaitsolution.pci.precaution.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.domaine.entite.ParametresPrecaution;
import ca.vinaitsolution.pci.precaution.domaine.port.ParametresPrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.valeur.RolePrecaution;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Contrôle d'une valeur saisie (ST-04, règles 2 et 7) : présente, et en vigueur dans le catalogue que le tenant a désigné pour
 * ce rôle ; un catalogue non désigné ne propose aucune valeur.
 */
public class ValeursPrecautionGestionnaire {

    private final ParametresPrecautionRepository parametres;
    private final ValeursCatalogue catalogues;

    public ValeursPrecautionGestionnaire(ParametresPrecautionRepository parametres, ValeursCatalogue catalogues) {
        this.parametres = parametres;
        this.catalogues = catalogues;
    }

    /** Erreur sur le champ du rôle si la valeur est absente, inconnue du catalogue désigné ou retirée. */
    public Optional<ErreurChamp> erreur(LocataireId locataire, RolePrecaution role, Optional<UUID> valeur) {
        if (valeur.isEmpty()) {
            return Optional.of(new ErreurChamp(role.champ(), role.requis()));
        }
        boolean estEnVigueur = valeurs(locataire, role).stream()
                .anyMatch(candidate -> candidate.id().equals(valeur.get()) && candidate.estEnVigueur());
        return estEnVigueur ? Optional.empty() : Optional.of(new ErreurChamp(role.champ(), role.inconnu()));
    }

    /** Valeurs du catalogue désigné pour ce rôle (référentiel borné), retirées comprises ; aucune s'il n'est pas désigné. */
    public List<ValeurCatalogueVue> valeurs(LocataireId locataire, RolePrecaution role) {
        ParametresPrecaution.Designation designation = parametres.charger(locataire).designation();
        return designation.catalogue(role).map(catalogue -> catalogues.valeurs(locataire, catalogue.valeur().toString()))
                .orElse(List.of());
    }
}
