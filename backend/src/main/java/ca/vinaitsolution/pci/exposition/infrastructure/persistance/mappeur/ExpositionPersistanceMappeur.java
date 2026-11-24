package ca.vinaitsolution.pci.exposition.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.vue.ExpositionVue;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.entite.ParametresExposition;
import ca.vinaitsolution.pci.exposition.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Denombrements;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ExpositionId;
import ca.vinaitsolution.pci.exposition.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ModeDenombrement;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PrecisionsIntervention;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Provenance;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Signature;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.exposition.infrastructure.persistance.jpa.ExpositionJpa;
import ca.vinaitsolution.pci.exposition.infrastructure.persistance.jpa.ParametresExpositionJpa;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

/** Agrégats du module exposition ⇄ entités JPA ; modes de dénombrement en JSON typé (type → mode) ; vue d'une exposition. */
@Component
public class ExpositionPersistanceMappeur {

    private static final TypeReference<Map<UUID, String>> MODES = new TypeReference<>() {
    };

    private final JsonMapper json;

    public ExpositionPersistanceMappeur(JsonMapper json) {
        this.json = json;
    }

    public static Exposition exposition(ExpositionJpa jpa) {
        Exposition exposition = new Exposition(new Exposition.Identite(new ExpositionId(jpa.id()), new LocataireId(jpa.locataireId())),
                new Exposition.Declaration(new PatientRef(jpa.patientId()), new ValeurRef(jpa.typeId()),
                        new InstallationRef(jpa.installationId()), jpa.debut(), new Exposition.Origine(
                        Provenance.valueOf(jpa.provenance()), new Signature(new Acteur(jpa.declarePar()), jpa.declareLe()))),
                Optional.ofNullable(jpa.fin()).map(fin -> new Exposition.Retrait(fin, new Signature(new Acteur(jpa.retirePar()),
                        jpa.retireLe()))));
        exposition.preciser(new PrecisionsIntervention(Optional.ofNullable(jpa.chirurgienCode()).map(code -> new PrecisionsIntervention.Chirurgien(
                code, jpa.chirurgienNom() == null ? "" : jpa.chirurgienNom())), Optional.ofNullable(jpa.typeChirurgieCode())));
        return exposition;
    }

    public static ExpositionVue vue(ExpositionJpa jpa) {
        return new ExpositionVue(jpa.id(), jpa.patientId(), new ExpositionVue.Lieu(jpa.typeId(), jpa.installationId()),
                new ExpositionVue.Periode(jpa.debut(), Optional.ofNullable(jpa.fin())),
                new ExpositionVue.Trace(jpa.provenance(), jpa.declarePar(), jpa.declareLe()), new ExpositionVue.Precisions(
                Optional.ofNullable(jpa.chirurgienCode()), Optional.ofNullable(jpa.chirurgienNom()).filter(nom -> !nom.isEmpty()),
                Optional.ofNullable(jpa.typeChirurgieCode())));
    }

    public ParametresExposition parametres(LocataireId locataire, ParametresExpositionJpa jpa) {
        Map<UUID, String> modes = json.readValue(jpa.denombrements(), MODES);
        return new ParametresExposition(locataire, Optional.ofNullable(jpa.catalogueTypesId()).map(CatalogueRef::new),
                new Denombrements(modes.entrySet().stream().collect(Collectors.toMap(entree -> new ValeurRef(entree.getKey()),
                        entree -> ModeDenombrement.valueOf(entree.getValue())))));
    }

    public ParametresExpositionJpa versJpa(ParametresExposition parametres) {
        Map<UUID, String> modes = new TreeMap<>();
        parametres.denombrements().modes().forEach((type, mode) -> modes.put(type.valeur(), mode.name()));
        return new ParametresExpositionJpa(parametres.locataire().valeur(), parametres.types().map(CatalogueRef::valeur).orElse(null),
                json.writeValueAsString(modes));
    }
}
