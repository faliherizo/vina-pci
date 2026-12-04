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
import ca.vinaitsolution.pci.patient.infrastructure.persistance.mappeur.PatientVueMappeur;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.sql.PatientLectureSql;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;
import java.util.Optional;

/** Projections des patients, toujours restreintes au tenant, noms déchiffrés ; tri par correspondance codée champ → colonne. */
@Repository
public class PatientLectureAdaptateur implements PatientLecture {

    private final JdbcClient jdbc;
    private final PorteeLocataire portee;
    private final ChiffrementNoms noms;

    public PatientLectureAdaptateur(JdbcClient jdbc, PorteeLocataire portee, ChiffrementNoms noms) {
        this.jdbc = jdbc;
        this.portee = portee;
        this.noms = noms;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PatientVue> consulter(LocataireId locataire, PatientId patient) {
        portee.appliquer(locataire);
        return jdbc.sql(PatientLectureSql.PATIENT)
                .param("locataire", locataire.valeur()).param("id", patient.valeur())
                .query((ligne, rang) -> PatientVueMappeur.fiche(ligne, locataire, noms)).optional()
                .map(fiche -> PatientVueMappeur.avecIdentifiants(fiche, jdbc.sql(PatientLectureSql.IDENTIFIANTS)
                        .param("locataire", locataire.valeur()).param("patient", patient.valeur())
                        .query((ligne, rang) -> PatientVueMappeur.identifiant(ligne)).list()));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PatientResumeVue> rechercher(LocataireId locataire, CriteresLecturePatients criteres) {
        portee.appliquer(locataire);
        Pagination pagination = criteres.page().pagination();
        String filtres = filtres(criteres);
        String selection = PatientLectureSql.RECHERCHE + filtres + " ORDER BY " + ordre(criteres.page().tri())
                + PatientLectureSql.PAGINATION;
        var elements = parametrer(selection, locataire, criteres)
                .param("taille", pagination.taille()).param("decalage", pagination.decalage())
                .query((ligne, rang) -> PatientVueMappeur.resume(ligne, locataire, noms)).list();
        long total = parametrer(PatientLectureSql.DENOMBREMENT + filtres, locataire, criteres).query(Long.class)
                .single();
        return new Page<>(elements, pagination.page(), pagination.taille(), total);
    }

    /** Seuls des fragments constants sont assemblés ; les valeurs restent des paramètres nommés. */
    static String filtres(CriteresLecturePatients criteres) {
        return PatientLectureSql.FILTRE_LOCATAIRE
                + (criteres.page().perimetre() == CriteresRecherchePatients.Perimetre.DOSSIERS_COURANTS ? PatientLectureSql.FILTRE_NON_ABSORBE : "")
                + (criteres.empreinteNom().isPresent() ? PatientLectureSql.FILTRE_NOM : "")
                + (criteres.dateNaissance().isPresent() ? PatientLectureSql.FILTRE_NAISSANCE : "")
                + (criteres.identifiant().isPresent() ? PatientLectureSql.FILTRE_IDENTIFIANT : "");
    }

    private JdbcClient.StatementSpec parametrer(String sql, LocataireId locataire, CriteresLecturePatients criteres) {
        JdbcClient.StatementSpec requete = jdbc.sql(sql).param("locataire", locataire.valeur());
        criteres.empreinteNom().ifPresent(nom -> requete.param("empreinteNom",
                Base64.getDecoder().decode(nom.encodee())));
        criteres.dateNaissance().ifPresent(naissance -> requete.param("naissance", naissance));
        criteres.identifiant().ifPresent(identifiant -> requete.param("type", identifiant.type().valeur())
                .param("empreinte", Base64.getDecoder().decode(identifiant.empreinte().encodee())));
        return requete;
    }

    /**
     * Correspondance codée en dur champ → colonnes, identifiant en dernier pour un ordre stable entre les pages. Le nom, chiffré
     * (ADR 0040), ne se trie pas en base ; la création est servie par l'index (locataire_id, cree_le, id).
     */
    static String ordre(Tri<ChampTriPatient> tri) {
        String sens = tri.estDecroissant() ? " DESC" : " ASC";
        String colonnes = switch (tri.champ()) {
            case CREATION -> "p.cree_le" + sens;
            case DATE_NAISSANCE -> "p.date_naissance" + sens;
        };
        return colonnes + ", p.id" + sens;
    }
}
