package ca.vinaitsolution.pci.patient.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.pagination.Tri;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.patient.application.critere.ChampTriPatient;
import ca.vinaitsolution.pci.patient.application.critere.CriteresLecturePatients;
import ca.vinaitsolution.pci.patient.application.critere.CriteresRecherchePatients;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementNoms;
import ca.vinaitsolution.pci.patient.application.port.PatientLecture;
import ca.vinaitsolution.pci.patient.application.vue.PatientResumeVue;
import ca.vinaitsolution.pci.patient.application.vue.PatientVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.depot.IdentifiantPatientDepot;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.depot.PatientDepot;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa.FusionPatientsJpa;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa.IdentifiantPatientJpa;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa.PatientJpa;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.mappeur.PatientVueMappeur;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Projections des patients, toujours restreintes au tenant, noms déchiffrés (ST-70 d, Spring Data JPA). Seuls les critères présents
 * deviennent des prédicats : un filtre facultatif écrit « :x IS NULL OR … » empêchait PostgreSQL d'utiliser un index (16 s mesurées
 * sur le jeu « volume »). Le tri vient d'une correspondance codée champ → attribut, jamais du texte reçu.
 */
@Repository
public class PatientLectureAdaptateur implements PatientLecture {

    private final PatientDepot patients;
    private final IdentifiantPatientDepot identifiants;
    private final PorteeLocataire portee;
    private final ChiffrementNoms noms;

    public PatientLectureAdaptateur(PatientDepot patients, IdentifiantPatientDepot identifiants, PorteeLocataire portee,
                                    ChiffrementNoms noms) {
        this.patients = patients;
        this.identifiants = identifiants;
        this.portee = portee;
        this.noms = noms;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PatientVue> consulter(LocataireId locataire, PatientId patient) {
        portee.appliquer(locataire);
        return patients.findById(new PatientJpa.Cle(locataire.valeur(), patient.valeur()))
                .map(ligne -> PatientVueMappeur.fiche(ligne, locataire, noms, identifiants
                        .findByLocataireIdAndPatientIdOrderByTypeIdentifiantIdAscIdAsc(locataire.valeur(), patient.valeur()).stream()
                        .map(PatientVueMappeur::identifiant).toList()));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PatientResumeVue> rechercher(LocataireId locataire, CriteresLecturePatients criteres) {
        portee.appliquer(locataire);
        Pagination pagination = criteres.page().pagination();
        org.springframework.data.domain.Page<PatientJpa> page = patients.findAll(filtres(locataire.valeur(), criteres),
                PageRequest.of(pagination.page() - 1, pagination.taille(), ordre(criteres.page().tri())));
        return new Page<>(page.map(ligne -> PatientVueMappeur.resume(ligne, locataire, noms)).getContent(), pagination.page(),
                pagination.taille(), page.getTotalElements());
    }

    static Specification<PatientJpa> filtres(UUID locataire, CriteresLecturePatients criteres) {
        Specification<PatientJpa> filtre = (patient, requete, cb) -> cb.equal(patient.get("locataireId"), locataire);
        if (criteres.page().perimetre() == CriteresRecherchePatients.Perimetre.DOSSIERS_COURANTS) {
            filtre = filtre.and(nonAbsorbe());
        }
        Optional<Specification<PatientJpa>> nom = criteres.empreinteNom().map(empreinte -> egal("empreinteNom", octets(empreinte.encodee())));
        Optional<Specification<PatientJpa>> naissance = criteres.dateNaissance().map(date -> egal("dateNaissance", date));
        Optional<Specification<PatientJpa>> identifiant = criteres.identifiant().map(PatientLectureAdaptateur::porteLIdentifiant);
        for (Optional<Specification<PatientJpa>> critere : List.of(nom, naissance, identifiant)) {
            filtre = critere.map(filtre::and).orElse(filtre);
        }
        return filtre;
    }

    private static Specification<PatientJpa> egal(String attribut, Object valeur) {
        return (patient, requete, cb) -> cb.equal(patient.get(attribut), valeur);
    }

    /** Dossiers courants seulement : un dossier absorbé par une fusion active n'est plus proposé à l'écran (ST-38, ADR 0041). */
    private static Specification<PatientJpa> nonAbsorbe() {
        return (patient, requete, cb) -> {
            Subquery<Integer> fusion = requete.subquery(Integer.class);
            Root<FusionPatientsJpa> f = fusion.from(FusionPatientsJpa.class);
            fusion.select(cb.literal(1)).where(cb.equal(f.get("locataireId"), patient.get("locataireId")),
                    cb.equal(f.get("absorbeId"), patient.get("id")), cb.isNull(f.get("defaiteLe")));
            return cb.not(cb.exists(fusion));
        };
    }

    /** Valeur exacte d'un identifiant d'un type donné, par son empreinte (ADR 0006). */
    private static Specification<PatientJpa> porteLIdentifiant(CriteresLecturePatients.Empreintes recherche) {
        return (patient, requete, cb) -> {
            Subquery<Integer> sous = requete.subquery(Integer.class);
            Root<IdentifiantPatientJpa> i = sous.from(IdentifiantPatientJpa.class);
            sous.select(cb.literal(1)).where(cb.equal(i.get("locataireId"), patient.get("locataireId")),
                    cb.equal(i.get("patientId"), patient.get("id")),
                    cb.equal(i.get("typeIdentifiantId"), recherche.type().valeur()),
                    cb.equal(i.get("empreinte"), octets(recherche.empreinte().encodee())));
            return cb.exists(sous);
        };
    }

    private static byte[] octets(String base64) {
        return Base64.getDecoder().decode(base64);
    }

    /**
     * Correspondance codée en dur champ → attributs, identifiant en dernier pour un ordre stable entre les pages. Le nom, chiffré
     * (ADR 0040), ne se trie pas en base ; la création est servie par l'index (locataire_id, cree_le, id).
     */
    static Sort ordre(Tri<ChampTriPatient> tri) {
        Sort.Direction sens = tri.estDecroissant() ? Sort.Direction.DESC : Sort.Direction.ASC;
        String attribut = switch (tri.champ()) {
            case CREATION -> "creeLe";
            case DATE_NAISSANCE -> "dateNaissance";
        };
        return Sort.by(sens, attribut).and(Sort.by(sens, "id"));
    }
}
