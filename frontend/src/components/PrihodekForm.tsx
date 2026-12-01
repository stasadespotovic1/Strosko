import { useState } from "react";
import type { FormEvent } from "react";
import type { PrihodekInput, VirPrihodka } from "../types";
import { VIRI_PRIHODKA } from "../format";

type PrihodekFormProps = {
  // vrne true, če je bil prihodek shranjen; sicer podatki ostanejo v obrazcu
  onSave: (p: PrihodekInput) => Promise<boolean>;
  onCancel: () => void;
};

const danes = () => new Date().toISOString().slice(0, 10);

export const PrihodekForm = ({ onSave, onCancel }: PrihodekFormProps) => {
  const [znesek, setZnesek] = useState("");
  const [datum, setDatum] = useState(danes());
  const [vir, setVir] = useState<VirPrihodka | "">("");
  const [opis, setOpis] = useState("");
  const [napake, setNapake] = useState<{ znesek?: string; datum?: string; vir?: string }>({});

  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const n: typeof napake = {};
    const stevilo = Number(znesek);
    if (znesek.trim() === "" || !Number.isFinite(stevilo) || stevilo <= 0) n.znesek = "Znesek mora biti večji od 0.";
    if (!datum) n.datum = "Datum je obvezen.";
    if (!vir) n.vir = "Izberite vir prihodka.";
    setNapake(n);
    if (Object.keys(n).length > 0 || !vir) return;

    await onSave({ znesek: stevilo, datum, vir, opis: opis.trim() === "" ? null : opis.trim() });
  };

  return (
    <form className="form" onSubmit={handleSubmit} noValidate>
      <div className="form__field">
        <label className="form__label" htmlFor="prihodek-datum">Datum</label>
        <input id="prihodek-datum" className="input" type="date" value={datum} onChange={(e) => setDatum(e.target.value)} aria-invalid={!!napake.datum} />
        {napake.datum && <span className="over" role="alert">{napake.datum}</span>}
      </div>
      <div className="form__field">
        <label className="form__label" htmlFor="prihodek-vir">Vir prihodka</label>
        <select id="prihodek-vir" className="input" value={vir} onChange={(e) => setVir(e.target.value as VirPrihodka | "")} aria-invalid={!!napake.vir}>
          <option value="">– izberi –</option>
          {VIRI_PRIHODKA.map((v) => (
            <option key={v.vrednost} value={v.vrednost}>{v.naziv}</option>
          ))}
        </select>
        {napake.vir && <span className="over" role="alert">{napake.vir}</span>}
      </div>
      <div className="form__field form__field--wide">
        <label className="form__label" htmlFor="prihodek-opis">Opis (neobvezno)</label>
        <input id="prihodek-opis" className="input" value={opis} maxLength={255} onChange={(e) => setOpis(e.target.value)} />
      </div>
      <div className="form__field">
        <label className="form__label" htmlFor="prihodek-znesek">Znesek (€)</label>
        <input id="prihodek-znesek" className="input input--znesek" type="number" step="0.01" value={znesek} onChange={(e) => setZnesek(e.target.value)} aria-invalid={!!napake.znesek} />
        {napake.znesek && <span className="over" role="alert">{napake.znesek}</span>}
      </div>
      <button className="btn" type="submit">Dodaj</button>
      <button className="btn btn--secondary" type="button" onClick={onCancel}>Prekliči</button>
    </form>
  );
};
