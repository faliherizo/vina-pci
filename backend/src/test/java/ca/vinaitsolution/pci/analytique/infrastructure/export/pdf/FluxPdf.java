package ca.vinaitsolution.pci.analytique.infrastructure.export.pdf;

import org.apache.pdfbox.contentstream.operator.Operator;
import org.apache.pdfbox.cos.COSBase;
import org.apache.pdfbox.cos.COSDictionary;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.cos.COSNumber;
import org.apache.pdfbox.cos.COSString;
import org.apache.pdfbox.pdfparser.PDFStreamParser;
import org.apache.pdfbox.pdmodel.PDPage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Opérations de dessin d'une page, une par ligne, opérandes d'abord (« 36 740 Td ») : ce que le lecteur exécute réellement, pour vérifier
 * positions, contenus marqués et filets sans dépendre du rendu.
 */
final class FluxPdf {

    private FluxPdf() {
    }

    static List<String> operations(PDPage page) {
        try {
            List<String> operations = new ArrayList<>();
            List<String> operandes = new ArrayList<>();
            for (Object jeton : new PDFStreamParser(page).parse()) {
                if (jeton instanceof Operator operateur) {
                    operandes.add(operateur.getName());
                    operations.add(String.join(" ", operandes));
                    operandes.clear();
                } else {
                    operandes.add(texte((COSBase) jeton));
                }
            }
            return operations;
        } catch (IOException erreur) {
            throw new UncheckedIOException(erreur);
        }
    }

    /** Nombre d'octets de chaque chaîne affichée (Tj) : deux par glyphe en police composite (Identity-H). */
    static List<Integer> octetsDesTextes(PDPage page) {
        try {
            return new PDFStreamParser(page).parse().stream().filter(COSString.class::isInstance).map(COSString.class::cast)
                    .map(chaine -> chaine.getBytes().length).toList();
        } catch (IOException erreur) {
            throw new UncheckedIOException(erreur);
        }
    }

    private static String texte(COSBase valeur) {
        return switch (valeur) {
            case COSNumber nombre -> new BigDecimal(Float.toString(nombre.floatValue())).stripTrailingZeros().toPlainString();
            case COSName nom -> "/" + nom.getName();
            case COSString chaine -> "(" + chaine.getString() + ")";
            case COSDictionary dictionnaire -> dictionnaire.entrySet().stream()
                    .map(entree -> entree.getKey().getName() + "=" + texte(entree.getValue()))
                    .reduce((gauche, droite) -> gauche + "," + droite).map(contenu -> "<<" + contenu + ">>").orElse("<<>>");
            default -> "?";
        };
    }
}
