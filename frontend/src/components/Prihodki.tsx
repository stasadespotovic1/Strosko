import { useEffect, useState } from "react";
import type { Prihodek, PrihodekInput, Uporabnik } from "../types";
import { createPrihodek, deletePrihodek, getPrihodki, updatePrihodek } from "../api";
import { formatDatum, formatZnesek, nazivVira } from "../format";
import { PrihodekForm } from "./PrihodekForm";

type PrihodkiProps = {
  uporabnik: Uporabnik;
  onNazaj: () => void;
};

const tekociMesec = () => {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}`;
};

export const Prihodki = ({ uporabnik, onNazaj }: PrihodkiProps) => {
  const [mesec, setMesec] = useState(tekociMesec);
  const [prihodki, setPrihodki] = useState<Prihodek[]>([]);
  const [skupaj, setSkupaj] = useState(0);
  const [napaka, setNapaka] = useState<string | null>(null);
  const [formaOdprta, setFormaOdprta] = useState(false);
  const [urejan, setUrejan] = useState<Prihodek | null>(null);
  const [naloženo, setNaloženo] = useState(false);

  const [osvezi, setOsvezi] = useState(0);

  // naloži prihodke ob spremembi meseca ali po novem vnosu
  useEffect(() => {
    let preklicano = false;
    (async () => {
      try {
        const odg = await getPrihodki(mesec);
        if (preklicano) return;
        setPrihodki(odg.prihodki);
        setSkupaj(odg.skupaj);
        setNapaka(null);
      } catch (e) {
        if (!preklicano) setNapaka((e as Error).message);
      } finally {
        if (!preklicano) setNaloženo(true);
      }
    })();
    return () => {
      preklicano = true;
    };
  }, [mesec, osvezi]);

  const zapriFormo = () => {
    setFormaOdprta(false);
    setUrejan(null);
  };

  const handleDelete = async (p: Prihodek) => {
    if (!window.confirm("Ali res želiš izbrisati ta prihodek?")) return;
    try {
      await deletePrihodek(p.id);
      setNapaka(null);
      if (urejan?.id === p.id) zapriFormo();
      setOsvezi((n) => n + 1);
    } catch (e) {
      setNapaka((e as Error).message);
    }
  };

  const handleSave = async (p: PrihodekInput, id?: number): Promise<boolean> => {
    try {
      if (id) await updatePrihodek(id, p);
      else await createPrihodek(p);
      setNapaka(null);
      zapriFormo();
      // seznam prikaže mesec shranjenega prihodka, da je novi vnos takoj viden
      const mesecPrihodka = p.datum.slice(0, 7);
      if (mesecPrihodka === mesec) setOsvezi((n) => n + 1);
      else setMesec(mesecPrihodka);
      return true;
    } catch (e) {
      const sporocilo = (e as Error).message;
      // PU4: ob nedosegljivem strežniku ostanejo vneseni podatki v obrazcu
      setNapaka(sporocilo.startsWith("Strežnik trenutno ni dosegljiv") ? "Prihodka ni bilo mogoče shraniti. Poskusite znova." : sporocilo);
      return false;
    }
  };

  return (
    <>
      <header className="header header--user">
        <div>
          <h1>Prihodki</h1>
          <p className="header__info">Štipendija, študentsko delo, žepnina …</p>
        </div>
        <div className="header__user">
          <span>{uporabnik.ime}</span>
          <button className="btn btn--secondary" onClick={onNazaj}>Nazaj na pregled</button>
        </div>
      </header>

      {napaka && (
        <div className="alert" role="alert">
          {napaka}
          <button className="link" onClick={() => setNapaka(null)}>zapri</button>
        </div>
      )}

      <section>
        <h2>{urejan ? "Urejanje prihodka" : "Nov prihodek"}</h2>
        {formaOdprta || urejan ? (
          <PrihodekForm key={urejan?.id ?? "nov"} urejan={urejan} onSave={handleSave} onCancel={zapriFormo} />
        ) : (
          <div className="form">
            <button className="btn" onClick={() => setFormaOdprta(true)}>Dodaj prihodek</button>
          </div>
        )}
      </section>

      <section>
        <h2>Prihodki v mesecu</h2>
        <div className="form">
          <div className="form__field">
            <label className="form__label" htmlFor="prihodki-mesec">Mesec</label>
            <input id="prihodki-mesec" className="input" type="month" value={mesec} onChange={(e) => setMesec(e.target.value)} />
          </div>
        </div>

        {naloženo && prihodki.length === 0 && <p className="empty">V tem mesecu še ni prihodkov.</p>}

        {prihodki.length > 0 && (
          <table className="table">
            <thead>
              <tr>
                <th>Datum</th>
                <th>Vir</th>
                <th>Opis</th>
                <th className="table__num">Znesek</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {prihodki.map((p) => (
                <tr key={p.id} className={p.id === urejan?.id ? "table__row--active" : ""}>
                  <td className="table__muted">{formatDatum(p.datum)}</td>
                  <td>{nazivVira(p.vir)}</td>
                  <td className={p.opis ? "" : "table__muted"}>{p.opis || "—"}</td>
                  <td className="table__num">{formatZnesek(p.znesek)}</td>
                  <td className="table__actions">
                    <button className="link" onClick={() => setUrejan(p)}>uredi</button>
                    <button className="link link--danger" onClick={() => handleDelete(p)}>izbriši</button>
                  </td>
                </tr>
              ))}
            </tbody>
            <tfoot>
              <tr>
                <td colSpan={3}>Skupni prihodki</td>
                <td className="table__num">{formatZnesek(skupaj)}</td>
                <td></td>
              </tr>
            </tfoot>
          </table>
        )}
      </section>
    </>
  );
};
