import { useEffect, useState } from "react";
import type { MesecStatistike, StatistikaOdgovor } from "../types";
import { getStatistika } from "../api";
import { formatZnesek } from "../format";
import { PrimerjavaMesecev } from "./PrimerjavaMesecev";

type StatistikaProps = {
  onNazaj: () => void;
};

const MAKS_MESECEV = 24;
const SPOROCILO_NAPAKE = "Statistike ni bilo mogoče naložiti. Poskusite znova.";

const IMENA_MESECEV = [
  "januar", "februar", "marec", "april", "maj", "junij",
  "julij", "avgust", "september", "oktober", "november", "december",
];
const KRATKA_IMENA = ["jan", "feb", "mar", "apr", "maj", "jun", "jul", "avg", "sep", "okt", "nov", "dec"];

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

const kratkoImeMeseca = (mesec: string) => {
  const [leto, m] = mesec.split("-").map(Number);
  return `${KRATKA_IMENA[m - 1]} ${leto}`;
};

const formatDelez = (delez: number) =>
  `${delez.toLocaleString("sl-SI", { minimumFractionDigits: 1, maximumFractionDigits: 1 })} %`;

// odjemalska validacija obdobja (AC-8.7a, AC-8.7b); vrne sporočilo napake ali null
const preveriObdobje = (od: string, doMeseca: string): string | null => {
  if (!od || !doMeseca) return "Izberite začetni in končni mesec.";
  if (od > doMeseca) return "Začetni mesec ne sme biti po končnem.";
  const [l1, m1] = od.split("-").map(Number);
  const [l2, m2] = doMeseca.split("-").map(Number);
  const stMesecev = (l2 - l1) * 12 + (m2 - m1) + 1;
  if (stMesecev > MAKS_MESECEV) return `Obdobje je lahko dolgo največ ${MAKS_MESECEV} mesecev.`;
  return null;
};

// najde mesec z največjo ali najmanjšo porabo (pri enakih zneskih prvega)
const najdiMesec = (meseci: MesecStatistike[], najvecji: boolean): MesecStatistike =>
  meseci.reduce((izbran, m) => ((najvecji ? m.skupaj > izbran.skupaj : m.skupaj < izbran.skupaj) ? m : izbran));

export const Statistika = ({ onNazaj }: StatistikaProps) => {
  // privzeto: zadnjih 6 mesecev, vključno s tekočim (AC-8.5)
  const [od, setOd] = useState(() => pomakni(tekociMesec(), -5));
  const [doMeseca, setDoMeseca] = useState(tekociMesec);
  const [podatki, setPodatki] = useState<StatistikaOdgovor | null>(null);
  // obdobje, za katero nalaganje ni uspelo
  const [napakaObdobje, setNapakaObdobje] = useState<string | null>(null);
  const [poskus, setPoskus] = useState(0);

  const kljuc = `${od}|${doMeseca}`;
  const napakaObdobja = preveriObdobje(od, doMeseca);
  const napaka = napakaObdobje === kljuc ? SPOROCILO_NAPAKE : null;

  useEffect(() => {
    if (preveriObdobje(od, doMeseca) !== null) return;
    let preklicano = false;
    getStatistika(od, doMeseca)
      .then((p) => {
        if (!preklicano) {
          setPodatki(p);
          setNapakaObdobje(null);
        }
      })
      .catch(() => {
        // ob napaki prejšnji podatki niso prikazani (AC-8.9)
        if (!preklicano) {
          setPodatki(null);
          setNapakaObdobje(`${od}|${doMeseca}`);
        }
      });
    return () => {
      preklicano = true;
    };
  }, [od, doMeseca, poskus]);

  // prikažemo samo podatke za trenutno izbrano obdobje
  const prikaz = podatki && podatki.od === od && podatki.do === doMeseca ? podatki : null;
  const imaStroske = prikaz !== null && prikaz.kategorije.length > 0;
  const najvecji = prikaz ? najdiMesec(prikaz.meseci, true) : null;
  const najmanjsi = prikaz ? najdiMesec(prikaz.meseci, false) : null;

  // hitre izbire (AC-8.5)
  const izberiZadnje = (stMesecev: number) => {
    setOd(pomakni(tekociMesec(), -(stMesecev - 1)));
    setDoMeseca(tekociMesec());
  };
  const izberiLetos = () => {
    setOd(`${new Date().getFullYear()}-01`);
    setDoMeseca(tekociMesec());
  };

  return (
    <>
      <header className="header header--user">
        <div>
          <h1>Statistika porabe</h1>
          <p className="header__info">Poraba po mesecih in kategorijah za izbrano obdobje.</p>
        </div>
        <div className="header__user">
          <button className="btn btn--secondary" onClick={onNazaj}>Nazaj</button>
        </div>
      </header>

      <section>
        <h2>Obdobje</h2>
        <div className="form">
          <div className="form__field">
            <label className="form__label" htmlFor="stat-od">Od meseca</label>
            <input id="stat-od" className="input" type="month" value={od} onChange={(e) => setOd(e.target.value)} />
          </div>
          <div className="form__field">
            <label className="form__label" htmlFor="stat-do">Do meseca</label>
            <input
              id="stat-do"
              className="input"
              type="month"
              value={doMeseca}
              onChange={(e) => setDoMeseca(e.target.value)}
            />
          </div>
        </div>
        <div className="stat-hitre">
          <button className="btn btn--secondary" onClick={() => izberiZadnje(3)}>Zadnji 3 meseci</button>
          <button className="btn btn--secondary" onClick={() => izberiZadnje(6)}>Zadnjih 6 mesecev</button>
          <button className="btn btn--secondary" onClick={() => izberiZadnje(12)}>Zadnjih 12 mesecev</button>
          <button className="btn btn--secondary" onClick={izberiLetos}>Letos</button>
        </div>
        {napakaObdobja && <div className="alert" role="alert">{napakaObdobja}</div>}
      </section>

      {!napakaObdobja && napaka && (
        <div className="alert" role="alert">
          {napaka}
          <button className="link" onClick={() => setPoskus((n) => n + 1)}>Poskusi znova</button>
        </div>
      )}

      {!napakaObdobja && !napaka && !prikaz && <p className="empty">Nalaganje …</p>}

      {!napakaObdobja && prikaz && !imaStroske && <p className="empty">V izbranem obdobju ni stroškov.</p>}

      {!napakaObdobja && prikaz && najvecji && najmanjsi && imaStroske && (
        <>
          <section>
            <h2>Povzetek</h2>
            <div className="stat-povzetek">
              <div className="stat-kartica">
                <span className="stat-kartica__oznaka">Skupaj</span>
                <strong>{formatZnesek(prikaz.skupaj)}</strong>
              </div>
              <div className="stat-kartica">
                <span className="stat-kartica__oznaka">Povprečje na mesec</span>
                <strong>{formatZnesek(prikaz.povprecjeNaMesec)}</strong>
              </div>
              <div className="stat-kartica">
                <span className="stat-kartica__oznaka">Največ</span>
                <strong>{imeMeseca(najvecji.mesec)}</strong>
                <span className="stat-kartica__podatek">{formatZnesek(najvecji.skupaj)}</span>
              </div>
              <div className="stat-kartica">
                <span className="stat-kartica__oznaka">Najmanj</span>
                <strong>{imeMeseca(najmanjsi.mesec)}</strong>
                <span className="stat-kartica__podatek">{formatZnesek(najmanjsi.skupaj)}</span>
              </div>
            </div>
          </section>

          <section>
            <h2>Poraba po mesecih</h2>
            <div className="stat-graf" role="img" aria-label="Stolpični graf porabe po mesecih">
              {prikaz.meseci.map((m) => (
                <div key={m.mesec} className="stat-stolpec">
                  <span className="stat-znesek">{formatZnesek(m.skupaj)}</span>
                  <div className="stat-bar-okvir">
                    <div
                      className="stat-bar"
                      style={{ height: `${najvecji.skupaj > 0 ? (m.skupaj / najvecji.skupaj) * 100 : 0}%` }}
                    />
                  </div>
                  <span className="stat-mesec">{kratkoImeMeseca(m.mesec)}</span>
                </div>
              ))}
            </div>
          </section>

          <section>
            <h2>Poraba po kategorijah</h2>
            <table className="table">
              <thead>
                <tr>
                  <th>Kategorija</th>
                  <th className="table__num">Znesek</th>
                  <th className="table__num">Delež</th>
                  <th className="table__num">Povprečje na mesec</th>
                </tr>
              </thead>
              <tbody>
                {prikaz.kategorije.map((k) => (
                  <tr key={k.kategorijaId ?? "brez"}>
                    <td className={k.kategorijaId === null ? "table__muted" : ""}>{k.naziv}</td>
                    <td className="table__num">{formatZnesek(k.skupaj)}</td>
                    <td className="table__num">{formatDelez(k.delez)}</td>
                    <td className="table__num">{formatZnesek(k.povprecjeNaMesec)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </section>
        </>
      )}

      <PrimerjavaMesecev />
    </>
  );
};
