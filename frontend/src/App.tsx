import { useCallback, useEffect, useState } from "react";
import type { PrijavaInput, RegistracijaInput, Uporabnik } from "./types";
import { getJaz, getToken, odjava, prijava, registracija, setOnUnauthorized } from "./api";
import { Pregled } from "./components/Pregled";
import { Prihodki } from "./components/Prihodki";
import { PrijavaForm } from "./components/PrijavaForm";
import { RegistracijaForm } from "./components/RegistracijaForm";
import { Uporabniki } from "./components/Uporabniki";
import { Statistika } from "./components/Statistika";
import "./App.css";

const App = () => {
  const [uporabnik, setUporabnik] = useState<Uporabnik | null>(null);
  // dokler preverjamo shranjen žeton, ne prikažemo ničesar (brez utripa prijavnega obrazca)
  const [preverjam, setPreverjam] = useState(() => getToken() !== null);
  const [zaslon, setZaslon] = useState<"prijava" | "registracija">("prijava");
  // zaslon prijavljenega uporabnika; "uporabniki" je samo za administratorja (PU10)
  const [stran, setStran] = useState<"pregled" | "uporabniki" | "prihodki" | "statistika">("pregled");
  const naPregled = useCallback(() => setStran("pregled"), []);

  useEffect(() => {
    setOnUnauthorized(() => {
      setUporabnik(null);
      setStran("pregled");
      setZaslon("prijava");
    });
    if (!getToken()) return;
    getJaz()
      .then(setUporabnik)
      // ob 401 žeton pobriše že api.ts; ob izpadu strežnika mora ostati, da uporabnik ni odjavljen
      .catch(() => undefined)
      .finally(() => setPreverjam(false));
  }, []);

  const handlePrijava = async (p: PrijavaInput) => {
    setUporabnik(await prijava(p));
  };

  const handleRegistracija = async (r: RegistracijaInput) => {
    setUporabnik(await registracija(r));
  };

  const handleOdjava = async () => {
    try {
      await odjava();
    } catch {
      // žeton je lokalno vseeno pobrisan
    }
    setUporabnik(null);
    setZaslon("prijava");
    setStran("pregled");
  };

  if (preverjam) return null;

  if (uporabnik) {
    if (stran === "uporabniki" && uporabnik.vloga === "ADMINISTRATOR") {
      return <Uporabniki uporabnik={uporabnik} onNazaj={naPregled} />;
    }
    if (stran === "prihodki") {
      return <Prihodki uporabnik={uporabnik} onNazaj={naPregled} />;
    }
    if (stran === "statistika") {
      return <Statistika onNazaj={naPregled} />;
    }
    return (
      <Pregled
        key={uporabnik.id}
        uporabnik={uporabnik}
        onOdjava={handleOdjava}
        onUporabniki={() => setStran("uporabniki")}
        onPrihodki={() => setStran("prihodki")}
        onStatistika={() => setStran("statistika")}
      />
    );
  }

  return (
    <>
      <header className="header">
        <h1>$troško</h1>
        <p className="header__info">Pregled nad tvojimi stroški.</p>
      </header>
      {zaslon === "prijava" ? (
        <PrijavaForm onPrijava={handlePrijava} onRegistracija={() => setZaslon("registracija")} />
      ) : (
        <RegistracijaForm onRegistracija={handleRegistracija} onPrijava={() => setZaslon("prijava")} />
      )}
    </>
  );
};

export default App;
