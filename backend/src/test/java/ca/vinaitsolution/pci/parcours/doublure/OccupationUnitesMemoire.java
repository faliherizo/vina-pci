package ca.vinaitsolution.pci.parcours.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.OccupationUnites;
import ca.vinaitsolution.pci.parcours.application.vue.PeriodePresenceVue;
import ca.vinaitsolution.pci.parcours.application.vue.PresenceUniteVue;
import ca.vinaitsolution.pci.parcours.application.vue.SejourJourVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.service.Occupation;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Occupation des unités en mémoire, lue sur un {@link SejourRepositoryMemoire} : même contrat que l'adaptateur JPA (ST-36 b). */
public final class OccupationUnitesMemoire implements OccupationUnites {

    private final SejourRepositoryMemoire sejours;

    public OccupationUnitesMemoire(SejourRepositoryMemoire sejours) {
        this.sejours = sejours;
    }

    @Override
    public Map<SejourJourVue, UUID> unites(LocataireId locataire, Set<SejourJourVue> demandes) {
        Map<SejourJourVue, UUID> unites = new HashMap<>();
        demandes.forEach(demande -> sejours.tous().stream()
                .filter(sejour -> sejour.locataire().equals(locataire) && sejour.id().valeur().equals(demande.sejourId())).findFirst()
                .flatMap(sejour -> Occupation.uniteLe(sejour.historique().mouvements(), demande.jour()))
                .ifPresent(unite -> unites.put(demande, unite.valeur())));
        return Map.copyOf(unites);
    }

    @Override
    public List<PresenceUniteVue> patientsJours(LocataireId locataire, PeriodePresenceVue periode) {
        LocalDate apres = periode.fin().plusDays(1);
        Map<UniteRef, Long> jours = new HashMap<>();
        sejours.tous().stream().filter(sejour -> sejour.locataire().equals(locataire)
                        && sejour.contexte().installation().valeur().equals(periode.installationId()))
                .map(Sejour::historique)
                .forEach(historique -> Occupation.joursParUnite(historique.mouvements(), periode.debut(), apres)
                        .forEach((unite, compte) -> jours.merge(unite, compte, Long::sum)));
        return jours.entrySet().stream().map(entree -> new PresenceUniteVue(entree.getKey().valeur(), entree.getValue())).toList();
    }
}
