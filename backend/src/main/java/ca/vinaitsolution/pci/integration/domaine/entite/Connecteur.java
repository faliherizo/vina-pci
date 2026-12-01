package ca.vinaitsolution.pci.integration.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.domaine.exception.ConnecteurDejaActif;
import ca.vinaitsolution.pci.integration.domaine.exception.ConnecteurDesactive;
import ca.vinaitsolution.pci.integration.domaine.exception.EtablissementInconnu;
import ca.vinaitsolution.pci.integration.domaine.valeur.ConnecteurId;
import ca.vinaitsolution.pci.integration.domaine.valeur.DefinitionConnecteur;
import ca.vinaitsolution.pci.integration.domaine.valeur.ParametresConnecteur;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

/** Point d'entrée d'un système source du tenant (ST-01). Invariant : désactivé, il refuse tout message. */
public final class Connecteur {

    private final ConnecteurId id;
    private final LocataireId locataire;
    private final DefinitionConnecteur definition;
    private final ParametresConnecteur parametres;
    private boolean actif;

    /** Un connecteur reconstitué : définition, paramètres et état. */
    public record Etat(DefinitionConnecteur definition, ParametresConnecteur parametres, boolean actif) {

        public Etat {
            Objects.requireNonNull(definition, "definition");
            Objects.requireNonNull(parametres, "parametres");
        }
    }

    public Connecteur(ConnecteurId id, LocataireId locataire, Etat etat) {
        this.id = Objects.requireNonNull(id, "id");
        this.locataire = Objects.requireNonNull(locataire, "locataire");
        this.definition = etat.definition();
        this.parametres = etat.parametres();
        this.actif = etat.actif();
    }

    public void exigerActif() {
        if (!actif) {
            throw new ConnecteurDesactive();
        }
    }

    public void desactiver() {
        exigerActif();
        actif = false;
    }

    public void reactiver() {
        if (actif) {
            throw new ConnecteurDejaActif();
        }
        actif = true;
    }

    /**
     * Installation d'un message (ST-30) : celle du connecteur, sauf pour un connecteur à installation déterminée par message qui reçoit
     * un établissement ; celui-ci doit être le code d'une installation du tenant, sinon le message est refusé (jamais de rattachement
     * par défaut).
     */
    public UUID installationDe(Optional<String> etablissement, Function<String, Optional<UUID>> installationsParCode) {
        if (!parametres.estInstallationParMessage() || etablissement.isEmpty()) {
            return parametres.installation();
        }
        return installationsParCode.apply(etablissement.get()).orElseThrow(EtablissementInconnu::new);
    }

    public ConnecteurId id() {
        return id;
    }

    public LocataireId locataire() {
        return locataire;
    }

    public DefinitionConnecteur definition() {
        return definition;
    }

    public ParametresConnecteur parametres() {
        return parametres;
    }

    public boolean estActif() {
        return actif;
    }
}
