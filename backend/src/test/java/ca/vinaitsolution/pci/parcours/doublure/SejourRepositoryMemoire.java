package ca.vinaitsolution.pci.parcours.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.exception.SejourDejaExistant;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NumeroVisite;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Doublure du dépôt des séjours : même contrat que l'adaptateur JPA (unicité du numéro de visite par installation). */
public class SejourRepositoryMemoire implements SejourRepository {

    private final List<Sejour> sejours = new ArrayList<>();

    @Override
    public void ajouter(Sejour sejour) {
        if (parNumero(sejour.locataire(), sejour.contexte().installation(), sejour.contexte().numero()).isPresent()) {
            throw new SejourDejaExistant();
        }
        sejours.add(copie(sejour));
    }

    @Override
    public void mettreAJour(Sejour sejour) {
        sejours.removeIf(existant -> existant.id().equals(sejour.id()));
        sejours.add(copie(sejour));
    }

    @Override
    public Optional<Sejour> parNumero(LocataireId locataire, InstallationRef installation, NumeroVisite numero) {
        return sejours.stream().filter(sejour -> sejour.locataire().equals(locataire)
                        && sejour.contexte().installation().equals(installation) && sejour.contexte().numero().equals(numero))
                .findFirst().map(SejourRepositoryMemoire::copie);
    }

    public List<Sejour> tous() {
        return List.copyOf(sejours);
    }

    private static Sejour copie(Sejour sejour) {
        Sejour copie = new Sejour(sejour.id(), sejour.locataire(), sejour.contexte(), sejour.historique());
        copie.completerContexte(sejour.clinique());
        copie.fixerProfil(sejour.profil());
        return copie;
    }
}
