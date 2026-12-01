package ca.vinaitsolution.pci.integration.api.mappeur;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.integration.api.dto.ConnecteurReponse;
import ca.vinaitsolution.pci.integration.api.dto.DescriptionCsvDemande;
import ca.vinaitsolution.pci.integration.api.dto.LotMigrationDemande;
import ca.vinaitsolution.pci.integration.api.dto.EcouteurReponse;
import ca.vinaitsolution.pci.integration.api.dto.LotMigrationReponse;
import ca.vinaitsolution.pci.integration.api.dto.MessageReponse;
import ca.vinaitsolution.pci.integration.api.dto.NouveauConnecteurDemande;
import ca.vinaitsolution.pci.integration.api.dto.ReceptionReponse;
import ca.vinaitsolution.pci.integration.application.commande.CreerConnecteurCommande;
import ca.vinaitsolution.pci.integration.application.vue.ConnecteurVue;
import ca.vinaitsolution.pci.integration.application.vue.EcouteurVue;
import ca.vinaitsolution.pci.integration.application.vue.LotMigrationVue;
import ca.vinaitsolution.pci.integration.application.vue.MessageVue;
import ca.vinaitsolution.pci.integration.application.vue.ReceptionVue;
import ca.vinaitsolution.pci.integration.application.vue.SaisieCsvVue;

import java.util.Optional;

public final class IntegrationMappeur {

    static final String FORMAT_HL7 = "HL7";
    static final String FORMAT_CSV = "CSV";
    static final String FORMAT_INCONNU = "integration.lot.format-inconnu";

    private IntegrationMappeur() {
    }

    public static CreerConnecteurCommande.Configuration configuration(NouveauConnecteurDemande demande) {
        return new CreerConnecteurCommande.Configuration(demande.systemeSource(), Optional.ofNullable(demande.installationId()),
                demande.typeDossier(), Optional.ofNullable(demande.typeProvincial()).filter(type -> !type.isBlank()),
                Boolean.TRUE.equals(demande.installationParMessage()));
    }

    public static ConnecteurReponse connecteur(ConnecteurVue vue) {
        return new ConnecteurReponse(vue.id(), vue.code(), vue.nom(), vue.systemeSource(), vue.installationId(),
                vue.typeDossier(), vue.typeProvincial().orElse(null), vue.estInstallationParMessage(), vue.estActif());
    }

    public static PageReponse<MessageReponse> exceptions(Page<MessageVue> page) {
        return new PageReponse<>(page.elements().stream().map(vue -> new MessageReponse(vue.id(), vue.connecteurId(),
                vue.controle(), vue.evenement(), vue.statut(), vue.motif().orElse(null), vue.recuLe())).toList(),
                page.page(), page.taille(), page.total(), page.totalPages());
    }

    public static LotMigrationReponse lot(LotMigrationVue vue) {
        LotMigrationVue.Volumes volumes = vue.volumes();
        return new LotMigrationReponse(vue.id(), vue.connecteur(), vue.chargeLe(), volumes.lus(), volumes.traites(), volumes.sansEffet(),
                volumes.doublons(), volumes.rejetes(), vue.tauxRejet(), vue.causes().stream().map(cause -> new LotMigrationReponse.Cause(
                cause.code(), cause.nombre(), cause.echantillons())).toList());
    }

    public static PageReponse<LotMigrationReponse> lots(Page<LotMigrationVue> page) {
        return new PageReponse<>(page.elements().stream().map(IntegrationMappeur::lot).toList(), page.page(), page.taille(), page.total(),
                page.totalPages());
    }

    public static ReceptionReponse reception(ReceptionVue vue) {
        return new ReceptionReponse(vue.statut(), vue.motif().orElse(null), vue.estDoublon());
    }

    public static EcouteurReponse ecouteur(EcouteurVue vue) {
        return new EcouteurReponse(vue.connecteur(), vue.port(), vue.estChiffre(), vue.estMutuel(), vue.estALEcoute(), vue.connexionsActives(),
                vue.dernierMessage().orElse(null));
    }

    /** Format du lot (ST-29) : HL7 par défaut, sans description ; CSV avec sa description ; autre format refusé. */
    public static Optional<SaisieCsvVue> csv(LotMigrationDemande demande) {
        String format = Optional.ofNullable(demande.format()).orElse(FORMAT_HL7);
        if (FORMAT_HL7.equals(format)) {
            return Optional.empty();
        }
        if (!FORMAT_CSV.equals(format)) {
            throw ValidationEchouee.surLeChamp("format", FORMAT_INCONNU);
        }
        DescriptionCsvDemande description = Optional.ofNullable(demande.description())
                .orElse(new DescriptionCsvDemande(null, null, null, null, null));
        return Optional.of(new SaisieCsvVue(description.separateur(), description.colonnes(), description.evenements(),
                description.formatMoment(), description.formatNaissance()));
    }
}
