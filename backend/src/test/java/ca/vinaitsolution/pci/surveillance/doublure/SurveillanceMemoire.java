package ca.vinaitsolution.pci.surveillance.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.exception.CasIntrouvable;
import ca.vinaitsolution.pci.surveillance.domaine.exception.CodeDefinitionDejaUtilise;
import ca.vinaitsolution.pci.surveillance.domaine.exception.VersionCasPerimee;
import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.DefinitionRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.EvaluationRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DecisionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Evaluation;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Version;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Doublure en mémoire des ports du module ; mêmes contrats que les adaptateurs JPA (SurveillanceRepositoryContrat). */
public final class SurveillanceMemoire implements DefinitionRepository, ParametresSurveillanceRepository, CasRepository,
        EvaluationRepository {

    private final Map<DefinitionId, Definition> definitions = new HashMap<>();
    private final Map<LocataireId, ParametresSurveillance> parametres = new HashMap<>();
    private final Map<CasId, Cas> cas = new LinkedHashMap<>();
    private final List<DecisionCas> decisions = new ArrayList<>();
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
                .map(SurveillanceMemoire::copie)
                .orElseGet(() -> ParametresSurveillance.initiaux(locataire));
    }

    @Override
    public void enregistrer(ParametresSurveillance courants) {
        parametres.put(courants.locataire(), copie(courants));
    }

    private static ParametresSurveillance copie(ParametresSurveillance courants) {
        ParametresSurveillance copie = new ParametresSurveillance(courants.locataire(), courants.programmes(), courants.workflow());
        copie.fixerSeuilNosocomial(courants.acquisition().seuilHeures());
        return copie;
    }

    @Override
    public void ajouter(Cas nouveau) {
        cas.put(nouveau.id(), copie(nouveau));
    }

    @Override
    public boolean existe(LocataireId locataire, DefinitionId definition, ResultatRef resultat) {
        return cas.values().stream().anyMatch(candidat -> candidat.locataire().equals(locataire) && candidat.application()
                .filter(application -> application.definition().equals(definition) && application.resultat().equals(resultat))
                .isPresent());
    }

    @Override
    public boolean existe(LocataireId locataire, PatientRef patient, ValeurRef programme, LocalDate debut) {
        return cas.values().stream().anyMatch(candidat -> candidat.locataire().equals(locataire)
                && candidat.identite().patient().equals(patient) && candidat.constat().programme().equals(programme)
                && candidat.constat().debut().equals(debut));
    }

    @Override
    public Optional<Cas> charger(LocataireId locataire, CasId id) {
        return Optional.ofNullable(cas.get(id)).filter(trouve -> trouve.locataire().equals(locataire)).map(SurveillanceMemoire::copie);
    }

    @Override
    public void mettreAJour(Cas modifie, Optional<DecisionCas> decision) {
        Cas stocke = charger(modifie.locataire(), modifie.id()).orElseThrow(CasIntrouvable::new);
        if (stocke.suivi().version() + 1 != modifie.suivi().version()) {
            throw new VersionCasPerimee();
        }
        cas.put(modifie.id(), copie(modifie));
        decision.ifPresent(decisions::add);
    }

    @Override
    public void ajouter(LocataireId locataire, Evaluation evaluation) {
        evaluations.add(evaluation);
    }

    public List<Cas> cas() {
        return cas.values().stream().map(SurveillanceMemoire::copie).toList();
    }

    public List<DecisionCas> decisions() {
        return List.copyOf(decisions);
    }

    public List<Evaluation> evaluations() {
        return List.copyOf(evaluations);
    }

    private static Cas copie(Cas original) {
        return new Cas(original.identite(), original.signalement(), original.constat(), original.suivi());
    }

    private static Definition copie(Definition definition) {
        return new Definition(definition.id(), definition.locataire(), definition.identite(), definition.versions());
    }
}
