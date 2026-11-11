package ca.vinaitsolution.pci.laboratoire.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.laboratoire.application.commande.RecevoirResultatCommande;
import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatRecuVue;
import ca.vinaitsolution.pci.laboratoire.domaine.entite.Resultat;
import ca.vinaitsolution.pci.laboratoire.domaine.port.ResultatRepository;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.OrigineResultat;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.ResultatId;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.SejourRef;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.StatutResultat;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.VersionResultat;

import java.util.Optional;
import java.util.UUID;

/** Réception d'un résultat (ST-01 bis, règles 5 et 6) : traduction, puis création du résultat ou ajout d'une version. */
public class RecevoirResultatGestionnaire {

    private final ResultatRepository resultats;
    private final TraductionResultatGestionnaire traduction;
    private final GenerateurIdentifiant generateur;
    private final Horloge horloge;

    public RecevoirResultatGestionnaire(ResultatRepository resultats, TraductionResultatGestionnaire traduction,
                                        GenerateurIdentifiant generateur, Horloge horloge) {
        this.resultats = resultats;
        this.traduction = traduction;
        this.generateur = generateur;
        this.horloge = horloge;
    }

    public void traiter(RecevoirResultatCommande commande) {
        LocataireId locataire = commande.locataire();
        ResultatRecuVue recu = commande.resultat();
        OrigineResultat origine = new OrigineResultat(recu.systemeSource(), recu.identifiantSource());
        PatientRef patient = new PatientRef(UUID.fromString(recu.patientId()));
        VersionResultat version = new VersionResultat(StatutResultat.valueOf(recu.statut()),
                recu.sejourId().map(sejour -> new SejourRef(UUID.fromString(sejour))),
                traduction.constats(locataire, recu), horloge.maintenant());
        Optional<Resultat> existant = resultats.parOrigine(locataire, origine);
        if (existant.isPresent()) {
            existant.get().reviser(patient, version);
            resultats.mettreAJour(existant.get());
            return;
        }
        resultats.ajouter(Resultat.recevoir(new ResultatId(generateur.nouveau()), locataire,
                new Resultat.Rattachement(patient, origine), version));
    }
}
