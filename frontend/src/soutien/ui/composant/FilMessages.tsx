import { useTranslation } from "react-i18next";
import type { AuteurMessage, MessageBillet } from "../../domaine/modele/Billet";
import { useFormatMoment } from "./useFormatMoment";

interface Proprietes {
  readonly messages: readonly MessageBillet[];
  /** Le demandeur lit « Vous » pour ses messages ; l'éditeur lit « Demandeur ». */
  readonly portee: "tenant" | "plateforme";
}

/** Fil des messages du billet, du plus ancien au plus récent ; l'auteur est écrit en toutes lettres (jamais la seule couleur). */
export function FilMessages({ messages, portee }: Proprietes) {
  const { t } = useTranslation();
  const moment = useFormatMoment();
  const auteur = (qui: AuteurMessage) => t(qui === "EDITEUR" ? "soutien.fil.editeur" : `soutien.fil.demandeur.${portee}`);
  return (
    <section aria-labelledby="titre-fil">
      <h2 id="titre-fil">{t("soutien.fil.titre")}</h2>
      {messages.length === 0 ? <p>{t("soutien.fil.aucun")}</p> : (
        <ol className="fil-messages">
          {messages.map((message, rang) => (
            <li key={`${String(rang)}-${message.envoyeLe}`} className={message.auteur === "EDITEUR" ? "message-editeur" : "message-demandeur"}>
              <p><strong>{auteur(message.auteur)}</strong> — {moment(message.envoyeLe)}</p>
              <p className="texte-message">{message.texte}</p>
            </li>
          ))}
        </ol>
      )}
    </section>
  );
}
