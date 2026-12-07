package ca.vinaitsolution.pci.alerte.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.alerte.application.vue.AlerteVue;
import ca.vinaitsolution.pci.alerte.application.vue.PortageVue;
import ca.vinaitsolution.pci.alerte.domaine.entite.Alerte;
import ca.vinaitsolution.pci.alerte.domaine.entite.ParametresAlerte;
import ca.vinaitsolution.pci.alerte.domaine.entite.Portage;
import ca.vinaitsolution.pci.alerte.domaine.valeur.AlerteId;
import ca.vinaitsolution.pci.alerte.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.LeveePortage;
import ca.vinaitsolution.pci.alerte.domaine.valeur.MouvementRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PortageId;
import ca.vinaitsolution.pci.alerte.domaine.valeur.SejourRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.Signature;
import ca.vinaitsolution.pci.alerte.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.alerte.infrastructure.persistance.jpa.AlerteJpa;
import ca.vinaitsolution.pci.alerte.infrastructure.persistance.jpa.ParametresAlerteJpa;
import ca.vinaitsolution.pci.alerte.infrastructure.persistance.jpa.PortageJpa;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;

/** Agrégats du module alerte ⇄ entités JPA ; vues de la file et des portages (ST-05). */
public final class AlertePersistanceMappeur {

    private AlertePersistanceMappeur() {
    }

    public static ParametresAlerte parametres(LocataireId locataire, ParametresAlerteJpa jpa) {
        return new ParametresAlerte(locataire, new ParametresAlerte.Designation(
                Optional.ofNullable(jpa.catalogueAgentsId()).map(CatalogueRef::new),
                Optional.ofNullable(jpa.catalogueMotifsFinId()).map(CatalogueRef::new)));
    }

    public static ParametresAlerteJpa versJpa(ParametresAlerte parametres) {
        ParametresAlerte.Designation designation = parametres.designation();
        return new ParametresAlerteJpa(parametres.locataire().valeur(), designation.agents().map(CatalogueRef::valeur).orElse(null),
                designation.motifsFin().map(CatalogueRef::valeur).orElse(null));
    }

    public static Portage portage(PortageJpa jpa) {
        return new Portage(new PortageId(jpa.id()), new LocataireId(jpa.locataireId()), new Portage.Declaration(
                new PatientRef(jpa.patientId()), new ValeurRef(jpa.agentId()), jpa.debut(), Optional.ofNullable(jpa.casId())
                .map(CasRef::new), new Signature(new Acteur(jpa.declarePar()), jpa.declareLe())),
                Optional.ofNullable(jpa.fin()).map(fin -> new LeveePortage(fin, new ValeurRef(jpa.motifFinId()),
                        new Signature(new Acteur(jpa.levePar()), jpa.leveLe()))));
    }

    public static PortageVue vue(PortageJpa jpa) {
        return new PortageVue(jpa.id(), jpa.patientId(), jpa.agentId(), jpa.debut(), Optional.ofNullable(jpa.casId()),
                new PortageVue.Declaration(jpa.declarePar(), jpa.declareLe()),
                Optional.ofNullable(jpa.fin()).map(fin -> new PortageVue.Levee(fin, jpa.motifFinId(), jpa.levePar())),
                Optional.of(jpa.origine()).filter(origine -> !origine.estVide())
                        .map(origine -> new PortageVue.Origine(origine.notes(), origine.prelevementLe(), origine.resultat())));
    }

    public static Alerte alerte(AlerteJpa jpa) {
        return new Alerte(new Alerte.Emission(new AlerteId(jpa.id()), new LocataireId(jpa.locataireId()), jpa.emiseLe()),
                new Alerte.Origine(new PortageId(jpa.portageId()), new PatientRef(jpa.patientId()), new ValeurRef(jpa.agentId())),
                new MouvementRef(new SejourRef(jpa.sejourId()), new InstallationRef(jpa.installationId()), jpa.nature(), jpa.moment()),
                Optional.ofNullable(jpa.accusePar()).map(auteur -> new Signature(new Acteur(auteur), jpa.accuseLe())));
    }

    public static AlerteVue vue(AlerteJpa jpa) {
        return new AlerteVue(jpa.id(), new AlerteVue.Origine(jpa.portageId(), jpa.patientId(), jpa.agentId()),
                new AlerteVue.Mouvement(jpa.installationId(), jpa.nature(), jpa.moment()), jpa.emiseLe(),
                Optional.ofNullable(jpa.accusePar()).map(auteur -> new AlerteVue.Accuse(auteur, jpa.accuseLe())));
    }
}
