package ca.vinaitsolution.pci.notification.application.critere;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.notification.domaine.valeur.TypeNotification;

import java.util.Objects;
import java.util.Set;

/** Lecteur des avis : son sujet (état « lu ») et les types qu'il peut voir, résolus de ses permissions (ST-32, R-2). */
public record CriteresLecteurAvis(Acteur lecteur, Set<TypeNotification> types) {

    public CriteresLecteurAvis {
        Objects.requireNonNull(lecteur, "lecteur");
        types = Set.copyOf(types);
    }
}
