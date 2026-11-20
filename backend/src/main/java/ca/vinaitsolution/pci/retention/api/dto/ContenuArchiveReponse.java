package ca.vinaitsolution.pci.retention.api.dto;

/** Document de l'archive et son contenu tel qu'archivé, en texte JSON (MT-08 c). */
public record ContenuArchiveReponse(DocumentArchiveReponse document, String contenu) {
}
