package ca.vinaitsolution.pci.integration.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.domaine.valeur.BilanReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.NatureReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.PorteeReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.RepriseId;

import java.time.Instant;
import java.util.Objects;

/** Reprise d'un fichier du système maison (ST-47) : nature, chargement signé, portée choisie (ST-52) et rapport ; aucun contenu du fichier n'est conservé. */
public record Reprise(RepriseId id, LocataireId locataire, NatureReprise nature, Chargement chargement, PorteeReprise portee,
                      BilanReprise bilan) {

    public Reprise {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(nature, "nature");
        Objects.requireNonNull(chargement, "chargement");
        Objects.requireNonNull(portee, "portee");
        Objects.requireNonNull(bilan, "bilan");
    }

    /** Moment du chargement et pilote qui l'a fait. */
    public record Chargement(Instant le, Acteur par) {

        public Chargement {
            Objects.requireNonNull(le, "le");
            Objects.requireNonNull(par, "par");
        }
    }
}
