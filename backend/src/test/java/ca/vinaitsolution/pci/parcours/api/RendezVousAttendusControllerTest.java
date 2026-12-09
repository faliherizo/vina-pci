package ca.vinaitsolution.pci.parcours.api;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.domaine.entite.RendezVous;
import ca.vinaitsolution.pci.parcours.domaine.port.RendezVousRepository;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Planification;
import ca.vinaitsolution.pci.parcours.doublure.RendezVousFabrique;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import ca.vinaitsolution.pci.support.JourPlateforme;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Optional;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Liste des porteurs attendus en clinique sur PostgreSQL réel (ST-51, CA-8, grille OWASP) : réponse sans nom ni identifiant du
 * patient, taille de page bornée, aucun rendez-vous d'un autre tenant (RLS), installations limitées à la portée de la personne.
 */
class RendezVousAttendusControllerTest extends IntegrationPostgres {

    private static final String ATTENDUS = "/api/v1/parcours/rendez-vous-attendus";
    private final UUID locataire = UUID.randomUUID();
    private final UUID hull = UUID.randomUUID();
    private final UUID gatineau = UUID.randomUUID();

    @Autowired
    private RendezVousRepository rendezVous;

    @BeforeEach
    void signalerDeuxRendezVous() {
        signaler(locataire, hull, "CLIN-ORTHO");
        signaler(locataire, gatineau, "CLIN-DIAB");
    }

    @Test
    void doitListerLesPorteursAttendusSansRenseignementNominatif() throws Exception {
        // Act
        ResultActions reponse = lire(Jetons.porteur(locataire, "parcours.lire"), ATTENDUS);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.elements[0].clinique").exists()).andExpect(jsonPath("$.elements[0].patientId").exists())
                .andExpect(jsonPath("$.elements[0].nom").doesNotExist()).andExpect(jsonPath("$.elements[0].identifiants").doesNotExist());
    }

    @Test
    void doitLimiterLaListeAuxInstallationsDeLaPortee() throws Exception {
        // Act
        ResultActions reponse = lire(Jetons.porteurLimite(locataire, hull, "parcours.lire"), ATTENDUS);

        // Assert
        reponse.andExpect(jsonPath("$.total").value(1)).andExpect(jsonPath("$.elements[0].installationId").value(hull.toString()));
    }

    @Test
    void doitNeRienMontrerDUnAutreTenant() throws Exception {
        // Act
        ResultActions reponse = lire(Jetons.porteur(UUID.randomUUID(), "parcours.lire"), ATTENDUS);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void doitRefuserUneTailleDePageHorsBornes() throws Exception {
        // Act
        ResultActions reponse = lire(Jetons.porteur(locataire, "parcours.lire"), ATTENDUS + "?taille=101");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("taille"));
    }

    private void signaler(UUID tenant, UUID installation, String clinique) {
        Planification planification = new Planification(JourPlateforme.aujourdhui().plusDays(10).atTime(9, 0), new InstallationRef(installation),
                Optional.of(clinique));
        RendezVous signale = RendezVousFabrique.rendezVous(new LocataireId(tenant), new PatientRef(UUID.randomUUID()), planification);
        signale.signaler(JourPlateforme.aujourdhui());
        rendezVous.ajouter(signale);
    }

    private ResultActions lire(String jeton, String chemin) throws Exception {
        return mvc.perform(get(chemin).header(HttpHeaders.AUTHORIZATION, jeton));
    }
}
