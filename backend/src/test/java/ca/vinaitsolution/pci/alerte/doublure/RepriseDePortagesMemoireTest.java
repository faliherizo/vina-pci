package ca.vinaitsolution.pci.alerte.doublure;

import ca.vinaitsolution.pci.alerte.application.commande.ReprendrePortageCommande;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.DeclarerPortageGestionnaire;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.ReprendrePortageGestionnaire;
import ca.vinaitsolution.pci.alerte.application.port.RepriseDePortages;
import ca.vinaitsolution.pci.alerte.domaine.entite.ParametresAlerte;
import ca.vinaitsolution.pci.alerte.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Contrat de la reprise des portages contre le cas d'utilisation sur doublures en mémoire (ST-47). */
class RepriseDePortagesMemoireTest implements RepriseDePortagesContrat {

    private final AlerteMemoire memoire = new AlerteMemoire();
    private final CorrespondancesFixes correspondances = new CorrespondancesFixes();
    private final PatientsDuTenant patients = new PatientsDuTenant();
    private final ReprendrePortageGestionnaire gestionnaire = new ReprendrePortageGestionnaire(memoire, memoire,
            new ReprendrePortageGestionnaire.Voisins(correspondances, patients),
            new DeclarerPortageGestionnaire.Services(UUID::randomUUID, horloge(), evenement -> { }));

    private static Horloge horloge() {
        return new Horloge() {
            @Override
            public Instant maintenant() {
                return Instant.parse("2026-12-05T15:00:00Z");
            }

            @Override
            public LocalDate aujourdhui() {
                return LocalDate.parse("2026-12-05");
            }
        };
    }

    @Override
    public RepriseDePortages reprise() {
        return (locataire, portage) -> gestionnaire.traiter(new ReprendrePortageCommande(locataire, portage));
    }

    @Override
    public Tenant preparer() {
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID agents = UUID.randomUUID();
        correspondances.correspondance(agents, SYSTEME, AGENT, UUID.randomUUID());
        memoire.enregistrer(new ParametresAlerte(locataire, new ParametresAlerte.Designation(Optional.of(new CatalogueRef(agents)),
                Optional.empty())));
        UUID patient = UUID.randomUUID();
        patients.inscrit(locataire, patient);
        return new Tenant(locataire, patient);
    }

    @Override
    public long nombre(Tenant tenant) {
        return memoire.portages().stream().filter(portage -> portage.locataire().equals(tenant.locataire())
                && portage.declaration().patient().valeur().equals(tenant.patient())).count();
    }
}
