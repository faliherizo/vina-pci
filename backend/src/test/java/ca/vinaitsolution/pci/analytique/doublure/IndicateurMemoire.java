package ca.vinaitsolution.pci.analytique.doublure;

import ca.vinaitsolution.pci.analytique.domaine.entite.Indicateur;
import ca.vinaitsolution.pci.analytique.domaine.exception.CodeDejaUtilise;
import ca.vinaitsolution.pci.analytique.domaine.exception.IndicateurIntrouvable;
import ca.vinaitsolution.pci.analytique.domaine.port.IndicateurRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.CodeIndicateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.IndicateurId;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Dépôt des indicateurs en mémoire, même contrat que l'adaptateur JPA (unicité du code par tenant, tri par code). */
public final class IndicateurMemoire implements IndicateurRepository {

    private final Map<IndicateurId, Indicateur> indicateurs = new LinkedHashMap<>();

    @Override
    public void ajouter(Indicateur indicateur) {
        if (codeUtilise(indicateur.locataire(), indicateur.identite().code())) {
            throw new CodeDejaUtilise();
        }
        indicateurs.put(indicateur.id(), indicateur);
    }

    @Override
    public Optional<Indicateur> charger(LocataireId locataire, IndicateurId indicateur) {
        return Optional.ofNullable(indicateurs.get(indicateur)).filter(trouve -> trouve.locataire().equals(locataire));
    }

    @Override
    public void mettreAJour(Indicateur indicateur) {
        charger(indicateur.locataire(), indicateur.id()).orElseThrow(IndicateurIntrouvable::new);
        indicateurs.put(indicateur.id(), indicateur);
    }

    @Override
    public boolean codeUtilise(LocataireId locataire, CodeIndicateur code) {
        return indicateurs.values().stream().anyMatch(indicateur -> indicateur.locataire().equals(locataire)
                && indicateur.identite().code().equals(code));
    }

    @Override
    public List<Indicateur> lister(LocataireId locataire) {
        return indicateurs.values().stream().filter(indicateur -> indicateur.locataire().equals(locataire))
                .sorted(Comparator.comparing(indicateur -> indicateur.identite().code().valeur())).limit(MAXIMUM).toList();
    }
}
