import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import type { Contact } from "../../domaine/modele/Alerte";
import { heuresMinutes } from "../../domaine/regle/duree";

interface Proprietes {
  readonly contacts: readonly Contact[];
  readonly choisis: ReadonlySet<string>;
  readonly onBasculer: (patient: string) => void;
}

interface ProprietesLigne {
  readonly contact: Contact;
  readonly rang: number;
  readonly estChoisi: boolean;
  readonly onBasculer: (patient: string) => void;
}

/** Un contact : sélection (sauf s'il est déjà suivi), durée totale, expositions par unité, statut, lien vers la fiche. */
function LigneContact({ contact, rang, estChoisi, onBasculer }: ProprietesLigne) {
  const { t, i18n } = useTranslation();
  const moment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "short", timeStyle: "short" });
  return (
    <tr>
      <td>
        {contact.estSuivi ? t("alerte.contact.dejaSuivi") : (
          <label className="case">
            <input type="checkbox" checked={estChoisi} onChange={() => onBasculer(contact.patientId)} />
            {` ${t("alerte.contact.choisir", { rang })}`}
          </label>
        )}
      </td>
      <td>{t("alerte.contact.duree", heuresMinutes(contact.minutes))}</td>
      <td>
        <ul>
          {contact.expositions.map((exposition) => (
            <li key={`${exposition.unite}-${exposition.debut}`}>
              {t("alerte.contact.exposition", { unite: exposition.unite, debut: moment.format(new Date(exposition.debut)),
                fin: moment.format(new Date(exposition.fin)) })}
            </li>
          ))}
        </ul>
      </td>
      <td>{contact.estSuivi ? t("alerte.contact.sousSuivi") : t("alerte.contact.nonSuivi")}</td>
      <td><Link to={`/patients/${encodeURIComponent(contact.patientId)}`}>{t("alerte.action.fiche")}</Link></td>
    </tr>
  );
}

/** Contacts d'une page, sans donnée nominative (la fiche est un lien) ; un contact déjà suivi n'est pas proposé à la sélection. */
export function TableauContacts({ contacts, choisis, onBasculer }: Proprietes) {
  const { t } = useTranslation();
  return (
    <table>
      <caption>{t("alerte.contact.titreTableau")}</caption>
      <thead>
        <tr>
          <th scope="col">{t("alerte.contact.colonne.selection")}</th>
          <th scope="col">{t("alerte.contact.colonne.duree")}</th>
          <th scope="col">{t("alerte.contact.colonne.expositions")}</th>
          <th scope="col">{t("alerte.contact.colonne.suivi")}</th>
          <th scope="col">{t("alerte.colonne.actions")}</th>
        </tr>
      </thead>
      <tbody>
        {contacts.map((contact, rang) => (
          <LigneContact key={contact.patientId} contact={contact} rang={rang + 1} estChoisi={choisis.has(contact.patientId)}
            onBasculer={onBasculer} />
        ))}
      </tbody>
    </table>
  );
}
