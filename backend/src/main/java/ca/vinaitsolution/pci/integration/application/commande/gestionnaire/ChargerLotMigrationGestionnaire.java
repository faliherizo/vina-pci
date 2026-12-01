package ca.vinaitsolution.pci.integration.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ExceptionMetier;
import ca.vinaitsolution.pci.integration.application.commande.ChargerLotMigrationCommande;
import ca.vinaitsolution.pci.integration.application.commande.RecevoirMessageCommande;
import ca.vinaitsolution.pci.integration.application.mappeur.LotMigrationMappeur;
import ca.vinaitsolution.pci.integration.application.vue.LotMigrationVue;
import ca.vinaitsolution.pci.integration.application.vue.ReceptionVue;
import ca.vinaitsolution.pci.integration.domaine.entite.LotMigration;
import ca.vinaitsolution.pci.integration.domaine.exception.ConnecteurIntrouvable;
import ca.vinaitsolution.pci.integration.domaine.port.ConnecteurRepository;
import ca.vinaitsolution.pci.integration.domaine.port.LotMigrationRepository;
import ca.vinaitsolution.pci.integration.application.mappeur.DescriptionCsvMappeur;
import ca.vinaitsolution.pci.integration.domaine.service.ConversionCsvAdt;
import ca.vinaitsolution.pci.integration.domaine.service.DecoupageLotHl7;
import ca.vinaitsolution.pci.integration.domaine.valeur.LigneLot;
import ca.vinaitsolution.pci.integration.domaine.valeur.BilanLot;
import ca.vinaitsolution.pci.integration.domaine.valeur.CodeConnecteur;
import ca.vinaitsolution.pci.integration.domaine.valeur.IssueMessageLot;
import ca.vinaitsolution.pci.integration.domaine.valeur.LotMigrationId;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageLot;
import ca.vinaitsolution.pci.integration.domaine.valeur.StatutMessage;

import java.util.List;
import java.util.Optional;

/**
 * Rejoue un lot de migration dans la réception courante (ST-10, ADR 0023) : mêmes validations, correspondances et exceptions que le
 * flux, chaque message dans sa propre transaction ; un message déjà traité compte comme doublon. Un CSV décrit est d'abord converti
 * en messages ADT, ses lignes fautives comptées rejetées (ST-29). Le rapport est conservé.
 */
public class ChargerLotMigrationGestionnaire {

    private final ConnecteurRepository connecteurs;
    private final RecevoirMessageGestionnaire reception;
    private final LotMigrationRepository lots;
    private final Outils outils;

    public ChargerLotMigrationGestionnaire(ConnecteurRepository connecteurs, RecevoirMessageGestionnaire reception, LotMigrationRepository lots,
                                           Outils outils) {
        this.connecteurs = connecteurs;
        this.reception = reception;
        this.lots = lots;
        this.outils = outils;
    }

    public LotMigrationVue traiter(ChargerLotMigrationCommande commande) {
        List<LigneLot> lignes = lignes(commande);
        CodeConnecteur code = new CodeConnecteur(commande.codeConnecteur());
        connecteurs.parCode(commande.locataire(), code).orElseThrow(ConnecteurIntrouvable::new).exigerActif();
        BilanLot bilan = BilanLot.VIDE;
        for (LigneLot ligne : lignes) {
            bilan = switch (ligne) {
                case LigneLot.Convertie convertie -> compter(bilan, commande, convertie.message());
                case LigneLot.Refusee refusee -> bilan.compter(IssueMessageLot.REJETE, Optional.of(refusee.motif()), refusee.controle());
            };
        }
        LotMigration lot = new LotMigration(new LotMigrationId(outils.generateur().nouveau()), commande.locataire(),
                new LotMigration.Chargement(code, outils.horloge().maintenant()), bilan);
        lots.ajouter(lot);
        return LotMigrationMappeur.vue(lot);
    }

    /** Messages HL7 du fichier (ST-10), ou lignes du CSV converties en messages ADT (ST-29). */
    private static List<LigneLot> lignes(ChargerLotMigrationCommande commande) {
        return commande.csv().map(saisie -> ConversionCsvAdt.convertir(commande.contenu(), DescriptionCsvMappeur.description(saisie)))
                .orElseGet(() -> DecoupageLotHl7.decouper(commande.contenu()).stream().<LigneLot>map(LigneLot.Convertie::new).toList());
    }

    private BilanLot compter(BilanLot bilan, ChargerLotMigrationCommande commande, MessageLot message) {
        try {
            ReceptionVue issue = reception.traiter(new RecevoirMessageCommande(commande.locataire(), commande.codeConnecteur(), message.contenu()));
            return bilan.compter(issue(issue), issue.motif(), message.controle());
        } catch (ExceptionMetier refus) {
            return bilan.compter(IssueMessageLot.REJETE, Optional.of(RecevoirMessageGestionnaire.motif(refus)), message.controle());
        }
    }

    private static IssueMessageLot issue(ReceptionVue reception) {
        if (reception.estDoublon()) {
            return IssueMessageLot.DOUBLON;
        }
        return switch (StatutMessage.valueOf(reception.statut())) {
            case TRAITE -> IssueMessageLot.TRAITE;
            case SANS_EFFET -> IssueMessageLot.SANS_EFFET;
            case EXCEPTION -> IssueMessageLot.REJETE;
        };
    }

    /** Horloge et identifiants injectés. */
    public record Outils(Horloge horloge, GenerateurIdentifiant generateur) {
    }
}
