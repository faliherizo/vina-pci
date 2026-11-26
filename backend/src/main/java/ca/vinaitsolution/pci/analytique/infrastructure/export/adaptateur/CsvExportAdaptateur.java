package ca.vinaitsolution.pci.analytique.infrastructure.export.adaptateur;

import ca.vinaitsolution.pci.analytique.application.port.FormatExport;
import ca.vinaitsolution.pci.analytique.application.vue.TableauExportVue;
import ca.vinaitsolution.pci.analytique.domaine.valeur.FormatFichier;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * CSV (règle 3) : UTF-8 avec marque d'ordre (ouverture correcte dans Excel), séparateur point-virgule, fins de ligne CRLF.
 * Une cellule commençant par = + - @, tabulation ou retour chariot est préfixée d'une apostrophe (injection de formule, OWASP).
 */
@Component
public class CsvExportAdaptateur implements FormatExport {

    private static final String MARQUE_UTF8 = "﻿";

    private final TraductionExportAdaptateur traduction;

    public CsvExportAdaptateur(TraductionExportAdaptateur traduction) {
        this.traduction = traduction;
    }

    @Override
    public FormatFichier format() {
        return FormatFichier.CSV;
    }

    @Override
    public byte[] produire(TableauExportVue tableau) {
        String texte = Stream.concat(Stream.of(traduction.entetes(tableau)), tableau.lignes().stream())
                .map(CsvExportAdaptateur::ligne).collect(Collectors.joining("\r\n", MARQUE_UTF8, "\r\n"));
        return texte.getBytes(StandardCharsets.UTF_8);
    }

    private static String ligne(List<String> cellules) {
        return cellules.stream().map(CsvExportAdaptateur::cellule).collect(Collectors.joining(";"));
    }

    static String cellule(String valeur) {
        String sure = !valeur.isEmpty() && "=+-@\t\r".indexOf(valeur.charAt(0)) >= 0 ? "'" + valeur : valeur;
        return "\"" + sure.replace("\"", "\"\"") + "\"";
    }
}
