package ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.commande.OuvrirEclosionCommande;
import ca.vinaitsolution.pci.eclosion.application.vue.SaisieEclosionVue;
import ca.vinaitsolution.pci.eclosion.domaine.entite.Eclosion;
import ca.vinaitsolution.pci.eclosion.domaine.entite.ParametresEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.exception.NumeroDejaUtilise;
import ca.vinaitsolution.pci.eclosion.domaine.port.EclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.EclosionId;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.NumeroEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Signature;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.ValeurRef;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Ouvre une éclosion (ST-06, règles 1 et 4) : numéro libre et unique, catégorie et mesures en vigueur, agent en vigueur s'il est
 * fourni, début non futur, lieux dans la portée. Toutes les erreurs de champ sont rendues ensemble ; le numéro en double : 409.
 */
public class OuvrirEclosionGestionnaire {

    static final String NUMERO_REQUIS = "eclosion.numero-requis";
    static final String NUMERO_INVALIDE = "eclosion.numero-invalide";
    static final String CATEGORIE_REQUISE = "eclosion.categorie-requise";
    static final String CATEGORIE_INCONNUE = "eclosion.categorie-inconnue";
    static final String AGENT_INCONNU = "eclosion.agent-inconnu";
    static final String DEBUT_REQUIS = "eclosion.debut-requis";
    static final String DEBUT_FUTUR = "eclosion.debut-futur";

    private final EclosionRepository eclosions;
    private final ContexteEclosionGestionnaire contexte;
    private final Services services;

    /** Services techniques injectés : identifiants et horloge. */
    public record Services(GenerateurIdentifiant generateur, Horloge horloge) {
    }

    public OuvrirEclosionGestionnaire(EclosionRepository eclosions, ContexteEclosionGestionnaire contexte, Services services) {
        this.eclosions = eclosions;
        this.contexte = contexte;
        this.services = services;
    }

    public EclosionId traiter(OuvrirEclosionCommande commande) {
        LocataireId locataire = commande.locataire();
        SaisieEclosionVue saisie = commande.saisie();
        ParametresEclosion.Designation designation = contexte.parametres(locataire).designation();
        List<ErreurChamp> erreurs = new ArrayList<>(Stream.of(erreurNumero(saisie), erreurCategorie(locataire, designation, saisie),
                erreurAgent(locataire, designation, saisie), erreurDebut(saisie)).flatMap(Optional::stream).toList());
        erreurs.addAll(contexte.erreursPerimetre(locataire, commande.perimetre()));
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        NumeroEclosion numero = new NumeroEclosion(saisie.numero().orElseThrow());
        if (eclosions.numeroUtilise(locataire, numero)) {
            throw new NumeroDejaUtilise();
        }
        Eclosion eclosion = Eclosion.ouvrir(new Eclosion.Identite(new EclosionId(services.generateur().nouveau()), locataire),
                new Eclosion.Ouverture(numero, new ValeurRef(saisie.categorie().orElseThrow()), saisie.agent().map(ValeurRef::new),
                        saisie.debut().orElseThrow(), new Signature(commande.auteur(), services.horloge().maintenant()), Optional.empty()),
                contexte.perimetre(commande.perimetre()));
        eclosions.ajouter(eclosion);
        return eclosion.id();
    }

    private static Optional<ErreurChamp> erreurNumero(SaisieEclosionVue saisie) {
        if (saisie.numero().filter(numero -> !numero.isBlank()).isEmpty()) {
            return Optional.of(new ErreurChamp("numero", NUMERO_REQUIS));
        }
        return NumeroEclosion.estValide(saisie.numero().get()) ? Optional.empty()
                : Optional.of(new ErreurChamp("numero", NUMERO_INVALIDE));
    }

    private Optional<ErreurChamp> erreurCategorie(LocataireId locataire, ParametresEclosion.Designation designation,
                                                  SaisieEclosionVue saisie) {
        if (saisie.categorie().isEmpty()) {
            return Optional.of(new ErreurChamp("categorieId", CATEGORIE_REQUISE));
        }
        return contexte.estEnVigueur(locataire, designation.categories(), saisie.categorie().get()) ? Optional.empty()
                : Optional.of(new ErreurChamp("categorieId", CATEGORIE_INCONNUE));
    }

    private Optional<ErreurChamp> erreurAgent(LocataireId locataire, ParametresEclosion.Designation designation,
                                              SaisieEclosionVue saisie) {
        return saisie.agent().filter(agent -> !contexte.estEnVigueur(locataire, designation.agents(), agent))
                .map(inconnu -> new ErreurChamp("agentId", AGENT_INCONNU));
    }

    private Optional<ErreurChamp> erreurDebut(SaisieEclosionVue saisie) {
        if (saisie.debut().isEmpty()) {
            return Optional.of(new ErreurChamp("debut", DEBUT_REQUIS));
        }
        return saisie.debut().get().isAfter(services.horloge().aujourdhui())
                ? Optional.of(new ErreurChamp("debut", DEBUT_FUTUR)) : Optional.empty();
    }
}
