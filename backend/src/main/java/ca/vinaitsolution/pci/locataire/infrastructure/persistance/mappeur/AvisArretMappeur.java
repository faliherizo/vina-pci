package ca.vinaitsolution.pci.locataire.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.vue.ArretEnVigueurVue;
import ca.vinaitsolution.pci.locataire.application.vue.AvisArretVue;
import ca.vinaitsolution.pci.locataire.domaine.entite.AvisArret;
import ca.vinaitsolution.pci.locataire.domaine.valeur.AvisArretId;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CibleAvis;
import ca.vinaitsolution.pci.locataire.domaine.valeur.ContenuAvis;
import ca.vinaitsolution.pci.locataire.domaine.valeur.MessageAvis;
import ca.vinaitsolution.pci.locataire.domaine.valeur.PeriodeArret;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.jpa.AvisArretJpa;

import java.util.Comparator;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Avis d'arrêt ↔ enregistrement JPA ↔ vues. */
public final class AvisArretMappeur {

    private AvisArretMappeur() {
    }

    public static AvisArretJpa enregistrement(AvisArret avis) {
        ContenuAvis contenu = avis.contenu();
        Set<UUID> locataires = contenu.cible().locataires().stream().map(LocataireId::valeur).collect(Collectors.toSet());
        return new AvisArretJpa(avis.id().valeur(), new AvisArretJpa.Contenu(contenu.periode().debut(), contenu.periode().fin(),
                contenu.message().francais(), contenu.message().anglais(), contenu.cible().estTousLesLocataires(), locataires),
                avis.publieLe(), avis.retireLe().orElse(null));
    }

    public static AvisArret avis(AvisArretJpa jpa) {
        AvisArretJpa.Contenu contenu = jpa.contenu();
        CibleAvis cible = contenu.tousLocataires() ? CibleAvis.tous()
                : CibleAvis.designes(contenu.locataires().stream().map(LocataireId::new).toList());
        return AvisArret.reconstituer(new AvisArretId(jpa.avisArretId()), new ContenuAvis(new PeriodeArret(contenu.debut(), contenu.fin()),
                new MessageAvis(contenu.messageFr(), contenu.messageEn()), cible), jpa.publieLe(), Optional.ofNullable(jpa.retireLe()));
    }

    public static AvisArretVue vue(AvisArretJpa jpa) {
        AvisArretJpa.Contenu contenu = jpa.contenu();
        return new AvisArretVue(jpa.avisArretId(), new AvisArretVue.Periode(contenu.debut(), contenu.fin()),
                new AvisArretVue.Message(contenu.messageFr(), contenu.messageEn()),
                new AvisArretVue.Cible(contenu.tousLocataires(), contenu.locataires().stream().sorted(Comparator.naturalOrder()).toList()),
                jpa.publieLe(), Optional.ofNullable(jpa.retireLe()));
    }

    public static ArretEnVigueurVue enVigueur(AvisArretJpa jpa) {
        AvisArretJpa.Contenu contenu = jpa.contenu();
        return new ArretEnVigueurVue(jpa.avisArretId(), contenu.debut(), contenu.fin(), contenu.messageFr(), contenu.messageEn());
    }
}
