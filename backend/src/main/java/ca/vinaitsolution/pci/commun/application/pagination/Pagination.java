package ca.vinaitsolution.pci.commun.application.pagination;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

/** Page demandée (à partir de 1) et taille bornée : aucune lecture de collection n'est illimitée (normes §5). */
public record Pagination(int page, int taille) {

    public static final int TAILLE_MAXIMALE = 100;
    public static final int TAILLE_PAR_DEFAUT = 20;
    static final String PAGE_INVALIDE = "commun.pagination.page-invalide";
    static final String TAILLE_INVALIDE = "commun.pagination.taille-invalide";

    public Pagination {
        if (page < 1) {
            throw ValidationEchouee.surLeChamp("page", PAGE_INVALIDE);
        }
        if (taille < 1 || taille > TAILLE_MAXIMALE) {
            throw ValidationEchouee.surLeChamp("taille", TAILLE_INVALIDE);
        }
    }

    public int decalage() {
        return (page - 1) * taille;
    }
}
