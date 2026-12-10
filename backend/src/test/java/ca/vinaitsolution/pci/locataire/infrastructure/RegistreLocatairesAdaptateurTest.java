package ca.vinaitsolution.pci.locataire.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.port.EtatsLocatairesLecture;
import ca.vinaitsolution.pci.locataire.application.port.LocataireLecture;
import ca.vinaitsolution.pci.locataire.domaine.entite.Locataire;
import ca.vinaitsolution.pci.locataire.domaine.entite.ModulesLocataire;
import ca.vinaitsolution.pci.locataire.domaine.port.LocataireRepository;
import ca.vinaitsolution.pci.locataire.domaine.port.ModulesLocataireRepository;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeLocataire;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeModule;
import ca.vinaitsolution.pci.locataire.domaine.valeur.FuseauHoraire;
import ca.vinaitsolution.pci.locataire.domaine.valeur.LanguesActives;
import ca.vinaitsolution.pci.locataire.domaine.valeur.MotifSuspension;
import ca.vinaitsolution.pci.locataire.domaine.valeur.NomLocataire;
import ca.vinaitsolution.pci.locataire.domaine.valeur.ProfilLocataire;
import ca.vinaitsolution.pci.locataire.domaine.valeur.SujetAdministrateur;
import ca.vinaitsolution.pci.locataire.doublure.RegistreLocatairesContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Contrat du registre des tenants contre PostgreSQL (portée plateforme, ST-65) : filtre SQL, échappement, états. */
class RegistreLocatairesAdaptateurTest extends IntegrationPostgres implements RegistreLocatairesContrat {

    @Autowired
    private LocataireLecture lecture;

    @Autowired
    private EtatsLocatairesLecture etats;

    @Autowired
    private LocataireRepository registre;

    @Autowired
    private ModulesLocataireRepository modules;

    @Override
    public LocataireLecture lecture() {
        return lecture;
    }

    @Override
    public EtatsLocatairesLecture etats() {
        return etats;
    }

    @Override
    public LocataireId inscrire(String code, String nom, boolean estActif, Set<String> inactifs) {
        Locataire locataire = Locataire.inscrire(new LocataireId(UUID.randomUUID()), new ProfilLocataire(new CodeLocataire(code),
                new NomLocataire(nom), new LanguesActives(List.of("fr-CA")), new FuseauHoraire("America/Toronto")),
                new SujetAdministrateur("admin@test"));
        registre.ajouter(locataire);
        if (!estActif) {
            locataire.suspendre(new MotifSuspension("Contrat suspendu"));
            registre.mettreAJour(locataire);
        }
        modules.enregistrer(new ModulesLocataire(locataire.id(), inactifs.stream().map(CodeModule::new).collect(Collectors.toSet())));
        return locataire.id();
    }
}
