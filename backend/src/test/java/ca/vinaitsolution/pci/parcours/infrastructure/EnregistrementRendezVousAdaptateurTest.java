package ca.vinaitsolution.pci.parcours.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.EnregistrementRendezVous;
import ca.vinaitsolution.pci.parcours.doublure.EnregistrementRendezVousContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

/** Contrat du port publié {@link EnregistrementRendezVous} contre l'adaptateur réel (ST-51) : gestionnaire et Spring Data JPA. */
class EnregistrementRendezVousAdaptateurTest extends IntegrationPostgres implements EnregistrementRendezVousContrat {

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final LocataireId voisin = new LocataireId(UUID.randomUUID());

    @Autowired
    private EnregistrementRendezVous enregistrement;

    @Override
    public EnregistrementRendezVous enregistrement() {
        return enregistrement;
    }

    @Override
    public LocataireId locataire() {
        return locataire;
    }

    @Override
    public LocataireId voisin() {
        return voisin;
    }
}
