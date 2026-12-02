import { useEffect, useState } from "react";
import type { FormEvent } from "react";
import type { Kategorija, PonavljajociStrosek, PonavljajociStrosekInput } from "../types";
import {
  createPonavljajoci,
  deletePonavljajoci,
  getPonavljajoci,
  nadaljujPonavljajoci,
  preveriPonavljajoce,
  updatePonavljajoci,
  ustaviPonavljajoci,
} from "../api";
import { formatZnesek } from "../format";

type Props = {
  kategorije: Kategorija[];
  // po samodejnem vnosu je treba znova naložiti stroške in opozorila
  onStroskiSpremenjeni: () => void | Promise<void>;
};

const trenutniMesec = () => {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}`;
};

export const PonavljajociStroski = ({ kategorije, onStroskiSpremenjeni }: Props) => {
  const [seznam, setSeznam] = useState<PonavljajociStrosek[]>([]);
  const [napaka, setNapaka] = useState<string | null>(null);
  const [urejan, setUrejan] = useState<PonavljajociStrosek | null>(null);
  const [opis, setOpis] = useState("");
  const [znesek, setZnesek] = useState("");
  const [kategorijaId, setKategorijaId] = useState("");
  const [dan, setDan] = useState("");
  const [zacetni, setZacetni] = useState(trenutniMesec);
  const [koncni, setKoncni] = useState("");
  const [posilja, setPosilja] = useState(false);

  const nalozi = async () => {
    try {
      setSeznam(await getPonavljajoci());
    } catch (e) {
      setNapaka((e as Error).message);
    }
  };

  // ob odprtju: ustvari zapadle stroške (PU8, scenarij B), nato naloži seznam
  useEffect(() => {
    preveriPonavljajoce()
      .catch(() => undefined)
      .then(() => Promise.all([getPonavljajoci().then(setSeznam), onStroskiSpremenjeni()]))
      .catch((e) => setNapaka((e as Error).message));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const ponastavi = () => {
    setUrejan(null);
    setOpis("");
    setZnesek("");
    setKategorijaId("");
    setDan("");
    setZacetni(trenutniMesec());
    setKoncni("");
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!zacetni) {
      setNapaka("Začetni mesec je obvezen.");
      return;
    }
    const vnos: PonavljajociStrosekInput = {
      opis: opis.trim(),
      znesek: Number(znesek.replace(",", ".")),
      kategorija: kategorije.find((k) => String(k.id) === kategorijaId) ?? null,
      danVMesecu: Number(dan),
      zacetniMesec: zacetni,
      koncniMesec: koncni || null,
    };
    setPosilja(true);
    try {
      if (urejan) await updatePonavljajoci(urejan.id, vnos);
      else await createPonavljajoci(vnos);
      ponastavi();
      setNapaka(null);
      await preveriPonavljajoce().catch(() => undefined);
      await nalozi();
      await onStroskiSpremenjeni();
    } catch (err) {
      // podatki ostanejo v obrazcu
      setNapaka((err as Error).message);
    } finally {
      setPosilja(false);
    }
  };

  const handleEdit = (p: PonavljajociStrosek) => {
    setUrejan(p);
    setOpis(p.opis);
    setZnesek(String(p.znesek));
    setKategorijaId(String(p.kategorija.id));
    setDan(String(p.danVMesecu));
    setZacetni(p.zacetniMesec);
    setKoncni(p.koncniMesec ?? "");
    setNapaka(null);
  };

  const izvedi = async (dejanje: () => Promise<unknown>) => {
    try {
      await dejanje();
      setNapaka(null);
      await nalozi();
    } catch (e) {
      setNapaka((e as Error).message);
    }
  };

  const handleDelete = (p: PonavljajociStrosek) => {
    if (!window.confirm("Ali res želiš izbrisati ta ponavljajoči se strošek? Že ustvarjeni stroški ostanejo.")) return;
    if (urejan?.id === p.id) ponastavi();
    izvedi(() => deletePonavljajoci(p.id));
  };

  return (
    <>
      {napaka && (
        <div className="alert" role="alert">
          {napaka}
          <button className="link" onClick={() => setNapaka(null)}>zapri</button>
        </div>
      )}

      <form className="pon-form" onSubmit={handleSubmit}>
        <div className="pon-polje pon-polje--siroko">
          <label htmlFor="pon-opis">{urejan ? "Opis (urejanje)" : "Opis"}</label>
          <input
            id="pon-opis"
            className="input"
            placeholder="npr. Netflix"
            value={opis}
            onChange={(e) => setOpis(e.target.value)}
          />
        </div>
        <div className="pon-polje">
          <label htmlFor="pon-znesek">Znesek (€)</label>
          <input
            id="pon-znesek"
            className="input"
            type="number"
            step="0.01"
            placeholder="12,99"
            value={znesek}
            onChange={(e) => setZnesek(e.target.value)}
          />
        </div>
        <div className="pon-polje">
          <label htmlFor="pon-kategorija">Kategorija</label>
          <select
            id="pon-kategorija"
            className="input"
            value={kategorijaId}
            onChange={(e) => setKategorijaId(e.target.value)}
          >
            <option value="">Izberi…</option>
            {kategorije.map((k) => (
              <option key={k.id} value={k.id}>{k.naziv}</option>
            ))}
          </select>
        </div>
        <div className="pon-polje">
          <label htmlFor="pon-dan">Dan v mesecu (1–31)</label>
          <input
            id="pon-dan"
            className="input"
            type="number"
            min="1"
            max="31"
            placeholder="15"
            value={dan}
            onChange={(e) => setDan(e.target.value)}
          />
        </div>
        <div className="pon-polje">
          <label htmlFor="pon-zacetni">Začetni mesec</label>
          <input
            id="pon-zacetni"
            className="input"
            type="month"
            value={zacetni}
            onChange={(e) => setZacetni(e.target.value)}
          />
        </div>
        <div className="pon-polje">
          <label htmlFor="pon-koncni">Končni mesec (neobvezno)</label>
          <input
            id="pon-koncni"
            className="input"
            type="month"
            value={koncni}
            onChange={(e) => setKoncni(e.target.value)}
          />
        </div>
        <div className="pon-gumbi">
          <button className="btn" type="submit" disabled={posilja}>{urejan ? "Shrani" : "Dodaj"}</button>
          {urejan && (
            <button className="btn btn--secondary" type="button" onClick={ponastavi}>Prekliči</button>
          )}
        </div>
      </form>

      {seznam.length === 0 ? (
        <p className="pon-prazno">Ni ponavljajočih se stroškov.</p>
      ) : (
        <ul className="pon-seznam">
          {seznam.map((p) => (
            <li key={p.id} className={p.aktiven ? "pon-vrstica" : "pon-vrstica pon-vrstica--ustavljen"}>
              <div>
                <div className="pon-naslov">{p.opis} · {formatZnesek(p.znesek)}</div>
                <div className="pon-podrobnosti">
                  {p.kategorija.naziv} · vsakega {p.danVMesecu}. v mesecu · {p.zacetniMesec} – {p.koncniMesec ?? "brez konca"} · {p.aktiven ? "aktiven" : "ustavljen"}
                </div>
              </div>
              <div className="pon-akcije">
                <button className="link" onClick={() => handleEdit(p)}>uredi</button>
                {p.aktiven ? (
                  <button className="link" onClick={() => izvedi(() => ustaviPonavljajoci(p.id))}>ustavi</button>
                ) : (
                  <button className="link" onClick={() => izvedi(() => nadaljujPonavljajoci(p.id))}>nadaljuj</button>
                )}
                <button className="link" onClick={() => handleDelete(p)}>izbriši</button>
              </div>
            </li>
          ))}
        </ul>
      )}
    </>
  );
};