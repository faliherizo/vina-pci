package ca.vinaitsolution.pci.parcours.application.commande.gestionnaire;

import ca.vinaitsolution.pci.parcours.application.commande.CompleterSejourCommande;
import ca.vinaitsolution.pci.parcours.application.vue.CompletionVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.domaine.valeur.CodeSource;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ContexteClinique;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NumeroVisite;

import java.util.Optional;
import java.util.UUID;

/** Complète le contexte clinique d'un séjour (ST-16 a, règles 1 et 2 ; ST-33, type d'admission) : A01, A02, A08 ; séjour inconnu : rien, rend faux. */
public class CompleterSejourGestionnaire {

    private final SejourRepository sejours;

    public CompleterSejourGestionnaire(SejourRepository sejours) {
        this.sejours = sejours;
    }

    public boolean traiter(CompleterSejourCommande commande) {
        CompletionVue completion = commande.completion();
        Optional<Sejour> sejour = sejours.parNumero(commande.locataire(), new InstallationRef(UUID.fromString(completion.installationId())),
                new NumeroVisite(completion.numeroVisite()));
        sejour.ifPresent(trouve -> {
            trouve.completerContexte(clinique(completion));
            sejours.mettreAJour(trouve);
        });
        return sejour.isPresent();
    }

    static ContexteClinique clinique(CompletionVue completion) {
        String systeme = completion.systemeSource();
        CompletionVue.Clinique recue = completion.clinique();
        return new ContexteClinique(recue.medecinTraitant().map(medecin -> new ContexteClinique.Medecin(new CodeSource(systeme, medecin.code()),
                medecin.nom())), recue.specialite().map(code -> new CodeSource(systeme, code)),
                recue.raisonAdmission().map(code -> new CodeSource(systeme, code)), recue.diagnostic()
                .map(diagnostic -> new ContexteClinique.Diagnostic(diagnostic.code(), diagnostic.libelle(), diagnostic.systeme())),
                recue.typeAdmission().map(code -> new CodeSource(systeme, code)));
    }
}
