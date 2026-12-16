import { useEffect, useState } from "react";
import type { PrimerjavaMesecev as PrimerjavaOdgovor } from "../types";
import { getPrimerjavaMesecev } from "../api";
import { formatZnesek } from "../format";

const SPOROCILO_NAPAKE = "Primerjave ni bilo mogoče naložiti. Poskusite znova.";
const SPOROCILO_MANJKA = "Izberite oba meseca.";

const IMENA_MESECEV = [
  "januar", "februar", "marec", "april", "maj", "junij",
  "julij", "avgust", "september", "oktober", "november", "december",
];

const oblikujMesec = (leto: number, mesec: number) => `${leto}-${String(mesec).padStart(2, "0")}`;

const tekociMesec = () => {
  const d = new Date();
  return oblikujMesec(d.getFullYear(), d.getMonth() + 1);
};

// pomakne mesec (oblika LLLL-MM) za določeno število mesecev naprej ali nazaj
const pomakni = (mesec: string, razlika: number) => {
  const [leto, m] = mesec.split("-").map(Number);
  const d = new Date(leto, m - 1 + razlika, 1);
  return oblikujMesec(d.getFullYear(), d.getMonth() + 1);
};

const imeMeseca = (mesec: string) => {
  const [leto, m] = mesec.split("-").map(Number);
  return `${IMENA_MESECEV[m - 1]} ${leto}`;
};

// razlika z izrecnim predznakom: +40,00 €, −40,00 €, 0,00 € (brez predznaka)
const formatRazlika = (razlika: number) => {
  if (razlika === 0) return formatZnesek(0);
  return `${razlika > 0 ? "+" : "−"}${formatZnesek(Math.abs(razlika))}`;
};

// odstotek na eno decimalko z izrecnim predznakom: +22,2 %, −100,0 %
const formatOdstotek = (odstotek: number) => {
  const stevilo = Math.abs(odstotek).toLocaleString("sl-SI", { minimumFractionDigits: 1, maximumFractionDigits: 1 });
  if (odstotek === 0) return `${stevilo} %`;
  return `${odstotek > 0 ? "+" : "−"}${stevilo} %`;
};

// A = 0 in B > 0: odstotka ni mogoče izračunati, zato prikažemo »nova poraba«
const prikaziOdstotek = (razlika: number, odstotek: number | null) => {
  if (odstotek !== null) return formatOdstotek(odstotek);
  return razlika > 0 ? "nova poraba" : "–";
};

export const PrimerjavaMesecev = () => {
  // privzeto: prejšnji mesec (A) in tekoči mesec (B)
  const [mesecA, setMesecA] = useState(() => pomakni(tekociMesec(), -1));
  const [mesecB, setMesecB] = useState(tekociMesec);
  const [podatki, setPodatki] = useState<PrimerjavaOdgovor | null>(null);
  // izbira, za katero nalaganje ni uspelo
  const [napakaIzbira, setNapakaIzbira] = useState<string | null>(null);
  const [poskus, setPoskus] = useState(0);

  const manjka = !mesecA || !mesecB;
  const kljuc = `${mesecA}|${mesecB}`;
  const napaka = napakaIzbira === kljuc ? SPOROCILO_NAPAKE : null;

  useEffect(() => {
    if (!mesecA || !mesecB) return;
    let preklicano = false;
    getPrimerjavaMesecev(mesecA, mesecB)
      .then((p) => {
        if (!preklicano) {
          setPodatki(p);
          setNapakaIzbira(null);
        }
      })
      .catch(() => {
        // ob napaki prejšnji podatki niso prikazani
        if (!preklicano) {
          setPodatki(null);
          setNapakaIzbira(`${mesecA}|${mesecB}`);
        }
      });
    return () => {
      preklicano = true;
    };
  }, [mesecA, mesecB, poskus]);

  // prikažemo samo podatke za trenutno izbrana meseca
  const prikaz = podatki && podatki.mesecA === mesecA && podatki.mesecB === mesecB ? podatki : null;
  const imaStroske = prikaz !== null && (prikaz.postavke.length > 0 || prikaz.skupajA > 0 || prikaz.skupajB > 0);

  // povečanje porabe (razlika > 0) je rdeče, enako kot preseženi budget v pregledu porabe
  const razred = (razlika: number) => `table__num ${razlika > 0 ? "over" : ""}`;

  return (
    <section>
      <h2>Primerjava mesecev</h2>
      <div className="form">
        <div className="form__field">
          <label className="form__label" htmlFor="primerjava-a">Mesec A</label>
          <input
            id="primerjava-a"
            className="input"
            type="month"
            value={mesecA}
            onChange={(e) => setMesecA(e.target.value)}
          />
        </div>
        <div className="form__field">
          <label className="form__label" htmlFor="primerjava-b">Mesec B</label>
          <input
            id="primerjava-b"
            className="input"
            type="month"
            value={mesecB}
            onChange={(e) => setMesecB(e.target.value)}
          />
        </div>
      </div>

      {manjka && <div className="alert" role="alert">{SPOROCILO_MANJKA}</div>}

      {!manjka && napaka && (
        <div className="alert" role="alert">
          {napaka}
          <button className="link" onClick={() => setPoskus((n) => n + 1)}>Poskusi znova</button>
        </div>
      )}

      {!manjka && !napaka && !prikaz && <p className="empty">Nalaganje …</p>}

      {!manjka && prikaz && !imaStroske && <p className="empty">V izbranih mesecih ni stroškov.</p>}

      {!manjka && prikaz && imaStroske && (
        <table className="table">
          <thead>
            <tr>
              <th>Kategorija</th>
              <th className="table__num">{imeMeseca(prikaz.mesecA)}</th>
              <th className="table__num">{imeMeseca(prikaz.mesecB)}</th>
              <th className="table__num">Razlika</th>
              <th className="table__num">Razlika v %</th>
            </tr>
          </thead>
          <tbody>
            {prikaz.postavke.map((p) => (
              <tr key={p.kategorijaId ?? "brez"}>
                <td className={p.kategorijaId === null ? "table__muted" : ""}>{p.naziv}</td>
                <td className="table__num">{formatZnesek(p.znesekA)}</td>
                <td className="table__num">{formatZnesek(p.znesekB)}</td>
                <td className={razred(p.razlika)}>{formatRazlika(p.razlika)}</td>
                <td className={razred(p.razlika)}>{prikaziOdstotek(p.razlika, p.razlikaOdstotek)}</td>
              </tr>
            ))}
          </tbody>
          <tfoot>
            <tr>
              <td>Skupaj</td>
              <td className="table__num">{formatZnesek(prikaz.skupajA)}</td>
              <td className="table__num">{formatZnesek(prikaz.skupajB)}</td>
              <td className={razred(prikaz.razlika)}>{formatRazlika(prikaz.razlika)}</td>
              <td className={razred(prikaz.razlika)}>{prikaziOdstotek(prikaz.razlika, prikaz.razlikaOdstotek)}</td>
            </tr>
          </tfoot>
        </table>
      )}
    </section>
  );
};
