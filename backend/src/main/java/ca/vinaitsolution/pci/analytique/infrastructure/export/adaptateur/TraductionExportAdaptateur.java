package ca.vinaitsolution.pci.analytique.infrastructure.export.adaptateur;

import ca.vinaitsolution.pci.analytique.application.vue.TableauExportVue;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;

/** Titre et en-têtes d'un export, traduits dans la langue de la requête (règle 13 : aucun libellé en dur côté serveur). */
@Component
public class TraductionExportAdaptateur {

    private final MessageSource messages;

    public TraductionExportAdaptateur(MessageSource messages) {
        this.messages = messages;
    }

    public String titre(TableauExportVue tableau) {
        return traduire(tableau.titre());
    }

    public List<String> entetes(TableauExportVue tableau) {
        return tableau.entetes().stream().map(this::traduire).toList();
    }

    private String traduire(String code) {
        return messages.getMessage(code, null, code, LocaleContextHolder.getLocale());
    }
}
