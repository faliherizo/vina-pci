package ca.vinaitsolution.pci.analytique.infrastructure.export.adaptateur;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentCatalog;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.documentinterchange.logicalstructure.PDStructureElement;
import org.apache.pdfbox.pdmodel.documentinterchange.logicalstructure.PDStructureNode;
import org.apache.pdfbox.pdmodel.documentinterchange.taggedpdf.PDTableAttributeObject;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Ce qu'un lecteur (technologie d'assistance, validateur) retient d'un PDF produit : catalogue, structure, pages,
 * polices et texte. Relu avec PDFBox, indépendamment de l'implémentation qui l'a produit.
 */
public record PdfLu(boolean estMarque, boolean aUnArbreParent, int cleSuivante, String langue, String titre,
             boolean afficheLeTitre, String xmp, List<String> types, List<String> porteesDesEntetes, int pages,
             List<String> ordresDeTabulation, List<Integer> parentsDeStructure, boolean policesIntegrees,
             String texte, boolean aDuContenuActif) {

    public static PdfLu lire(byte[] contenu) {
        try (PDDocument pdf = Loader.loadPDF(contenu)) {
            PDDocumentCatalog catalogue = pdf.getDocumentCatalog();
            List<PDStructureElement> elements = elements(catalogue.getStructureTreeRoot());
            List<PDPage> pages = new ArrayList<>();
            pdf.getPages().forEach(pages::add);
            return new PdfLu(catalogue.getMarkInfo().isMarked(), catalogue.getStructureTreeRoot().getParentTree() != null,
                    catalogue.getStructureTreeRoot().getParentTreeNextKey(), catalogue.getLanguage(),
                    pdf.getDocumentInformation().getTitle(), catalogue.getViewerPreferences().displayDocTitle(),
                    new String(catalogue.getMetadata().toByteArray(), StandardCharsets.UTF_8),
                    elements.stream().map(PDStructureElement::getStructureType).toList(), portees(elements),
                    pdf.getNumberOfPages(), pages.stream().map(page -> page.getCOSObject().getNameAsString("Tabs")).toList(),
                    pages.stream().map(PDPage::getStructParents).toList(), policesIntegrees(pages),
                    new PDFTextStripper().getText(pdf), contenuActif(catalogue, pages));
        } catch (IOException erreur) {
            throw new UncheckedIOException(erreur);
        }
    }

    private static List<PDStructureElement> elements(PDStructureNode noeud) {
        List<PDStructureElement> elements = new ArrayList<>();
        noeud.getKids().stream().filter(PDStructureElement.class::isInstance).map(PDStructureElement.class::cast)
                .forEach(element -> {
                    elements.add(element);
                    elements.addAll(elements(element));
                });
        return elements;
    }

    private static List<String> portees(List<PDStructureElement> elements) {
        return elements.stream().filter(element -> "TH".equals(element.getStructureType()))
                .map(element -> element.getAttributes().getObject(0))
                .filter(PDTableAttributeObject.class::isInstance).map(PDTableAttributeObject.class::cast)
                .map(PDTableAttributeObject::getScope).toList();
    }

    private static boolean policesIntegrees(List<PDPage> pages) throws IOException {
        boolean integrees = true;
        int nombre = 0;
        for (PDPage page : pages) {
            PDResources ressources = page.getResources();
            for (COSName nom : ressources.getFontNames()) {
                integrees &= ressources.getFont(nom).isEmbedded();
                nombre++;
            }
        }
        return integrees && nombre > 0;
    }

    private static boolean contenuActif(PDDocumentCatalog catalogue, List<PDPage> pages) throws IOException {
        boolean annotations = false;
        for (PDPage page : pages) {
            annotations |= !page.getAnnotations().isEmpty();
        }
        return annotations || catalogue.getCOSObject().containsKey(COSName.OPEN_ACTION) || catalogue.getNames() != null
                || catalogue.getAcroForm() != null;
    }

    /** Largeur de la première page, en points (orientation, ST-08 bis H-1). */
    public static float largeurPremierePage(byte[] contenu) {
        return premierePage(contenu)[0];
    }

    public static float hauteurPremierePage(byte[] contenu) {
        return premierePage(contenu)[1];
    }

    private static float[] premierePage(byte[] contenu) {
        try (PDDocument pdf = Loader.loadPDF(contenu)) {
            PDRectangle format = pdf.getPage(0).getMediaBox();
            return new float[] {format.getWidth(), format.getHeight()};
        } catch (IOException erreur) {
            throw new UncheckedIOException(erreur);
        }
    }
}
