package ca.vinaitsolution.pci.soutien.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.locataire.application.port.LocataireLecture;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.ChangerStatutBilletGestionnaire;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.ConsulterCaptureGestionnaire;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.OutilsSoutienGestionnaire;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.ReclasserBilletGestionnaire;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.RepondreDemandeurGestionnaire;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.RepondreEditeurGestionnaire;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.SignalerBilletGestionnaire;
import ca.vinaitsolution.pci.soutien.application.port.BilletsDemandeurLecture;
import ca.vinaitsolution.pci.soutien.application.port.BilletsPlateforme;
import ca.vinaitsolution.pci.soutien.application.port.BilletsPlateformeLecture;
import ca.vinaitsolution.pci.soutien.application.port.CapturesLecture;
import ca.vinaitsolution.pci.soutien.application.port.CapturesPlateforme;
import ca.vinaitsolution.pci.soutien.application.port.ChiffrementCapture;
import ca.vinaitsolution.pci.soutien.application.requete.gestionnaire.LireBilletDemandeurGestionnaire;
import ca.vinaitsolution.pci.soutien.application.requete.gestionnaire.LireBilletPlateformeGestionnaire;
import ca.vinaitsolution.pci.soutien.application.requete.gestionnaire.LireCaptureDemandeurGestionnaire;
import ca.vinaitsolution.pci.soutien.application.requete.gestionnaire.LireSyntheseBilletsGestionnaire;
import ca.vinaitsolution.pci.soutien.application.requete.gestionnaire.ListerBilletsDemandeurGestionnaire;
import ca.vinaitsolution.pci.soutien.application.requete.gestionnaire.ListerBilletsPlateformeGestionnaire;
import ca.vinaitsolution.pci.soutien.application.validator.SaisieBilletValidator;
import ca.vinaitsolution.pci.soutien.domaine.port.BilletRepository;
import ca.vinaitsolution.pci.soutien.domaine.service.CalculEcheances;
import ca.vinaitsolution.pci.soutien.infrastructure.proprietes.ProprietesSoutien;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Assemblage du module soutien (ST-68) : gestionnaires sans cadriciel, services injectés. */
@Configuration
public class ConfigurationSoutien {

    @Bean
    OutilsSoutienGestionnaire outilsSoutien(Horloge horloge, GenerateurIdentifiant identifiants, ProprietesSoutien proprietes) {
        return new OutilsSoutienGestionnaire(horloge, identifiants, new CalculEcheances(proprietes.fuseau()));
    }

    @Bean
    SignalerBilletGestionnaire signalerBilletGestionnaire(BilletRepository billets, ChiffrementCapture chiffrement,
                                                          OutilsSoutienGestionnaire outils) {
        return new SignalerBilletGestionnaire(new SaisieBilletValidator(), billets, chiffrement, outils);
    }

    @Bean
    RepondreDemandeurGestionnaire repondreDemandeurGestionnaire(BilletRepository billets, OutilsSoutienGestionnaire outils) {
        return new RepondreDemandeurGestionnaire(billets, outils);
    }

    @Bean
    RepondreEditeurGestionnaire repondreEditeurGestionnaire(BilletsPlateforme billets, OutilsSoutienGestionnaire outils) {
        return new RepondreEditeurGestionnaire(billets, outils);
    }

    @Bean
    ReclasserBilletGestionnaire reclasserBilletGestionnaire(BilletsPlateforme billets, OutilsSoutienGestionnaire outils) {
        return new ReclasserBilletGestionnaire(billets, outils);
    }

    @Bean
    ChangerStatutBilletGestionnaire changerStatutBilletGestionnaire(BilletsPlateforme billets, OutilsSoutienGestionnaire outils) {
        return new ChangerStatutBilletGestionnaire(billets, outils);
    }

    @Bean
    ConsulterCaptureGestionnaire consulterCaptureGestionnaire(CapturesPlateforme captures, ChiffrementCapture chiffrement,
                                                              OutilsSoutienGestionnaire outils) {
        return new ConsulterCaptureGestionnaire(captures, chiffrement, outils);
    }

    @Bean
    ListerBilletsDemandeurGestionnaire listerBilletsDemandeurGestionnaire(BilletsDemandeurLecture lecture, Horloge horloge) {
        return new ListerBilletsDemandeurGestionnaire(lecture, horloge);
    }

    @Bean
    LireBilletDemandeurGestionnaire lireBilletDemandeurGestionnaire(BilletsDemandeurLecture lecture, Horloge horloge) {
        return new LireBilletDemandeurGestionnaire(lecture, horloge);
    }

    @Bean
    LireCaptureDemandeurGestionnaire lireCaptureDemandeurGestionnaire(CapturesLecture captures, ChiffrementCapture chiffrement) {
        return new LireCaptureDemandeurGestionnaire(captures, chiffrement);
    }

    @Bean
    ListerBilletsPlateformeGestionnaire listerBilletsPlateformeGestionnaire(BilletsPlateformeLecture lecture,
                                                                            LocataireLecture registre, Horloge horloge) {
        return new ListerBilletsPlateformeGestionnaire(lecture, registre, horloge);
    }

    @Bean
    LireBilletPlateformeGestionnaire lireBilletPlateformeGestionnaire(BilletsPlateformeLecture lecture, LocataireLecture registre,
                                                                      Horloge horloge) {
        return new LireBilletPlateformeGestionnaire(lecture, registre, horloge);
    }

    @Bean
    LireSyntheseBilletsGestionnaire lireSyntheseBilletsGestionnaire(BilletsPlateformeLecture lecture, Horloge horloge) {
        return new LireSyntheseBilletsGestionnaire(lecture, horloge);
    }
}
