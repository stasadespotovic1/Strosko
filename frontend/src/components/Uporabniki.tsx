import { useEffect, useState } from "react";
import type { AdminUporabnik, Uporabnik } from "../types";
import { blokirajUporabnika, getUporabniki, izbrisiUporabnika, odblokirajUporabnika } from "../api";
import { formatDatum } from "../format";

type UporabnikiProps = {
  uporabnik: Uporabnik; // prijavljeni administrator
  onNazaj: () => void;
};

const DOSTOP_ZAVRNJEN = "Do te strani nimate dostopa.";

export const Uporabniki = ({ uporabnik, onNazaj }: UporabnikiProps) => {
  const [seznam, setSeznam] = useState<AdminUporabnik[] | null>(null);
  const [iskanje, setIskanje] = useState("");
  const [napaka, setNapaka] = useState<string | null>(null);
  const [osvezi, setOsvezi] = useState(0);

  const q = iskanje.trim();

  // naloži seznam ob spremembi iskanja (z zamikom) ali po dejanju
  useEffect(() => {
    let preklicano = false;
    const timer = setTimeout(async () => {
      try {
        const rezultat = await getUporabniki(q);
        if (preklicano) return;
        setSeznam(rezultat);
        setNapaka(null);
      } catch (e) {
        if (preklicano) return;
        const sporocilo = (e as Error).message;
        if (sporocilo === DOSTOP_ZAVRNJEN) {
          window.alert(sporocilo);
          onNazaj();
          return;
        }
        setNapaka(sporocilo);
      }
    }, 300);
    return () => {
      preklicano = true;
      clearTimeout(timer);
    };
  }, [q, osvezi, onNazaj]);

  const izvedi = async (dejanje: () => Promise<unknown>) => {
    try {
      await dejanje();
      setNapaka(null);
      setOsvezi((n) => n + 1);
    } catch (e) {
      setNapaka((e as Error).message);
    }
  };

  const handleBlokiraj = (u: AdminUporabnik) => {
    if (!window.confirm(`Blokiram račun ${u.ime} (${u.email})? Uporabnik bo odjavljen, podatki ostanejo shranjeni.`)) return;
    izvedi(() => blokirajUporabnika(u.id));
  };

  const handleOdblokiraj = (u: AdminUporabnik) => {
    if (!window.confirm(`Odblokiram račun ${u.ime} (${u.email})?`)) return;
    izvedi(() => odblokirajUporabnika(u.id));
  };

  const handleIzbrisi = (u: AdminUporabnik) => {
    if (!window.confirm(
      `Trajno izbrišem račun ${u.ime} (${u.email})? Izbrisani bodo tudi vsi njegovi podatki (stroški, prihodki, kategorije, cilji).`,
    )) return;
    izvedi(() => izbrisiUporabnika(u.id));
  };

  return (
    <>
      <header className="header header--user">
        <div>
          <h1>Uporabniki</h1>
          <p className="header__info">Upravljanje uporabniških računov</p>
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
        <input
          className="input search"
          type="search"
          placeholder="Išči po imenu ali e-poštnem naslovu…"
          value={iskanje}
          onChange={(e) => setIskanje(e.target.value)}
        />

        {seznam && seznam.length === 0 && <p className="empty">Ni najdenih uporabnikov.</p>}

        {seznam && seznam.length > 0 && (
          <table className="table">
            <thead>
              <tr>
                <th>Ime</th>
                <th>E-pošta</th>
                <th>Registriran</th>
                <th>Vloga</th>
                <th>Stanje</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {seznam.map((u) => (
                <tr key={u.id}>
                  <td>{u.ime}</td>
                  <td>{u.email}</td>
                  <td className="table__muted">{u.datumRegistracije ? formatDatum(u.datumRegistracije) : "–"}</td>
                  <td>{u.vloga === "ADMINISTRATOR" ? "Administrator" : "Uporabnik"}</td>
                  <td className={u.blokiran ? "over" : ""}>{u.blokiran ? "Blokiran" : "Aktiven"}</td>
                  <td className="table__actions">
                    {u.id === uporabnik.id ? (
                      <span className="table__muted">(vi)</span>
                    ) : (
                      <>
                        {u.blokiran ? (
                          <button className="link" onClick={() => handleOdblokiraj(u)}>odblokiraj</button>
                        ) : (
                          <button className="link" onClick={() => handleBlokiraj(u)}>blokiraj</button>
                        )}
                        <button className="link link--danger" onClick={() => handleIzbrisi(u)}>izbriši</button>
                      </>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
    </>
  );
};
