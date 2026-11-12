package ca.vinaitsolution.pci.surveillance.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.entite.CasCandidat;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.exception.CodeDefinitionDejaUtilise;
import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.DefinitionRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.EvaluationRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Evaluation;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Version;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Doublure en mémoire des ports du module ; mêmes contrats que les adaptateurs JPA (SurveillanceRepositoryContrat). */
public final class SurveillanceMemoire implements DefinitionRepository, ParametresSurveillanceRepository, CasRepository,
        EvaluationRepository {

    private final Map<DefinitionId, Definition> definitions = new HashMap<>();
    private final Map<LocataireId, ParametresSurveillance> parametres = new HashMap<>();
    private final List<CasCandidat> cas = new ArrayList<>();
    private final List<Evaluation> evaluations = new ArrayList<>();

    @Override
    public void ajouter(Definition definition) {
        boolean estPris = definitions.values().stream().anyMatch(existante -> existante.locataire().equals(definition.locataire())
                && existante.identite().code().equals(definition.identite().code()));
        if (estPris) {
            throw new CodeDefinitionDejaUtilise();
        }
        definitions.put(definition.id(), copie(definition));
    }

    @Override
    public void mettreAJour(Definition definition) {
        definitions.put(definition.id(), copie(definition));
    }

    @Override
    public Optional<Definition> charger(LocataireId locataire, DefinitionId id) {
        return Optional.ofNullable(definitions.get(id)).filter(definition -> definition.locataire().equals(locataire))
                .map(SurveillanceMemoire::copie);
    }

    @Override
    public List<Definition> publiees(LocataireId locataire) {
        return definitions.values().stream().filter(definition -> definition.locataire().equals(locataire)
                        && definition.versions().stream().anyMatch(Version::estPubliee))
                .sorted(Comparator.comparing(definition -> definition.identite().code().valeur())).map(SurveillanceMemoire::copie)
                .toList();
    }

    @Override
    public ParametresSurveillance charger(LocataireId locataire) {
        return Optional.ofNullable(parametres.get(locataire))
                .map(courants -> new ParametresSurveillance(locataire, courants.programmes()))
                .orElseGet(() -> ParametresSurveillance.initiaux(locataire));
    }

    @Override
    public void enregistrer(ParametresSurveillance courants) {
        parametres.put(courants.locataire(), new ParametresSurveillance(courants.locataire(), courants.programmes()));
    }

    @Override
    public void ajouter(CasCandidat candidat) {
        cas.add(candidat);
    }

    @Override
    public boolean existe(LocataireId locataire, DefinitionId definition, ResultatRef resultat) {
        return cas.stream().anyMatch(candidat -> candidat.locataire().equals(locataire)
                && candidat.origine().definition().equals(definition) && candidat.origine().resultat().equals(resultat));
    }

    @Override
    public void ajouter(LocataireId locataire, Evaluation evaluation) {
        evaluations.add(evaluation);
    }

    public List<CasCandidat> cas() {
        return List.copyOf(cas);
    }

    public List<Evaluation> evaluations() {
        return List.copyOf(evaluations);
    }

    private static Definition copie(Definition definition) {
        return new Definition(definition.id(), definition.locataire(), definition.identite(), definition.versions());
    }
}
