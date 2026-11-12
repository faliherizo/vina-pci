package ca.vinaitsolution.pci.analytique.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.analytique.domaine.entite.Indicateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.CodeIndicateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Denominateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Formule;
import ca.vinaitsolution.pci.analytique.domaine.valeur.IndicateurId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Signature;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.analytique.infrastructure.persistance.jpa.IndicateurJpa;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

/** Indicateur ⇄ entité JPA ; libellés et états en JSON typé (états triés). */
@Component
public class AnalytiquePersistanceMappeur {

    private static final TypeReference<Map<String, String>> LIBELLES = new TypeReference<>() {
    };
    private static final TypeReference<List<UUID>> ETATS = new TypeReference<>() {
    };

    private final JsonMapper json;

    public AnalytiquePersistanceMappeur(JsonMapper json) {
        this.json = json;
    }

    public IndicateurJpa versJpa(Indicateur indicateur) {
        return new IndicateurJpa(new IndicateurJpa.Identite(indicateur.id().valeur(), indicateur.locataire().valeur(),
                indicateur.identite().code().valeur(), json.writeValueAsString(new TreeMap<>(indicateur.libelles()))), revision(indicateur));
    }

    public IndicateurJpa.Revision revision(Indicateur indicateur) {
        Formule formule = indicateur.formule();
        UUID type = formule.denominateur() instanceof Denominateur.Exposition exposition ? exposition.type().valeur() : null;
        return new IndicateurJpa.Revision(new IndicateurJpa.Formule(formule.programme().valeur(), json.writeValueAsString(
                formule.etats().stream().map(ValeurRef::valeur).sorted().toList()), formule.denominateur().nom(), type,
                formule.multiplicateur()), indicateur.suivi().version(), indicateur.suivi().signature().auteur().sujet(),
                indicateur.suivi().signature().le());
    }

    public Indicateur indicateur(IndicateurJpa jpa) {
        IndicateurJpa.Identite identite = jpa.identite();
        IndicateurJpa.Revision revision = jpa.revision();
        IndicateurJpa.Formule formule = revision.formule();
        Denominateur denominateur = formule.typeExpositionId() == null ? new Denominateur.PatientsJours()
                : new Denominateur.Exposition(new ValeurRef(formule.typeExpositionId()));
        return new Indicateur(new Indicateur.Identite(new IndicateurId(identite.id()), new LocataireId(identite.locataireId()),
                new CodeIndicateur(identite.code())), json.readValue(identite.libelles(), LIBELLES),
                new Formule(new ValeurRef(formule.programmeId()), json.readValue(formule.etats(), ETATS).stream().map(ValeurRef::new)
                        .collect(Collectors.toSet()), denominateur, formule.multiplicateur()),
                new Indicateur.Suivi(revision.version(), new Signature(new Acteur(revision.signePar()), revision.signeLe())));
    }
}
