package ca.vinaitsolution.pci.patient.api.mappeur;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.pagination.Tri;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.patient.api.dto.RecherchePatientsDemande;
import ca.vinaitsolution.pci.patient.application.critere.ChampTriPatient;
import ca.vinaitsolution.pci.patient.application.critere.CriteresRecherchePatients;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Demande de recherche → critères ; le tri n'accepte que la liste blanche ({@code creation}, {@code -dateNaissance}, …). */
public final class RecherchePatientsMappeur {

    static final String TRI_INVALIDE = "commun.pagination.tri-invalide";
    static final String TRI_PAR_DEFAUT = "-creation";
    private static final Map<String, ChampTriPatient> TRIS = Map.of("creation", ChampTriPatient.CREATION,
            "dateNaissance", ChampTriPatient.DATE_NAISSANCE);

    private RecherchePatientsMappeur() {
    }

    public static CriteresRecherchePatients criteres(RecherchePatientsDemande demande) {
        Pagination pagination = new Pagination(Objects.requireNonNullElse(demande.page(), 1),
                Objects.requireNonNullElse(demande.taille(), Pagination.TAILLE_PAR_DEFAUT));
        Optional<CriteresRecherchePatients.Identifiant> identifiant = Optional.ofNullable(demande.identifiant())
                .map(recherche -> new CriteresRecherchePatients.Identifiant(recherche.codeType(), recherche.valeur()));
        return new CriteresRecherchePatients(Optional.ofNullable(demande.nom()).filter(nom -> !nom.isBlank()),
                Optional.ofNullable(demande.dateNaissance()), identifiant,
                new CriteresRecherchePatients.Page(pagination, tri(Objects.requireNonNullElse(demande.tri(),
                        TRI_PAR_DEFAUT))));
    }

    static Tri<ChampTriPatient> tri(String tri) {
        boolean decroissant = tri.startsWith("-");
        ChampTriPatient champ = TRIS.get(decroissant ? tri.substring(1) : tri);
        if (champ == null) {
            throw ValidationEchouee.surLeChamp("tri", TRI_INVALIDE);
        }
        return new Tri<>(champ, decroissant);
    }
}
