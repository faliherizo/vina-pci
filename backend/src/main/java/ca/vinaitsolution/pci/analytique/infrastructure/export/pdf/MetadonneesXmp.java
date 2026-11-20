package ca.vinaitsolution.pci.analytique.infrastructure.export.pdf;

/**
 * Paquet XMP d'un PDF accessible : titre ({@code dc:title}, identique à {@code /Info /Title}), langue
 * ({@code dc:language}) et identification PDF/UA ({@code pdfuaid:part 1}). Les valeurs sont échappées pour XML.
 */
public final class MetadonneesXmp {

    private static final String MODELE = """
            <?xpacket begin="﻿" id="W5M0MpCehiHzreSzNTczkc9d"?>
            <x:xmpmeta xmlns:x="adobe:ns:meta/">
             <rdf:RDF xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#">
              <rdf:Description rdf:about="" xmlns:dc="http://purl.org/dc/elements/1.1/"
                  xmlns:pdfuaid="http://www.aiim.org/pdfua/ns/id/">
               <dc:title><rdf:Alt><rdf:li xml:lang="x-default">%s</rdf:li></rdf:Alt></dc:title>
               <dc:language><rdf:Bag><rdf:li>%s</rdf:li></rdf:Bag></dc:language>
               <pdfuaid:part>1</pdfuaid:part>
              </rdf:Description>
             </rdf:RDF>
            </x:xmpmeta>
            <?xpacket end="w"?>""";

    private MetadonneesXmp() {
    }

    public static String pour(String titre, String langue) {
        return MODELE.formatted(echapper(titre), echapper(langue));
    }

    static String echapper(String texte) {
        return texte.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
