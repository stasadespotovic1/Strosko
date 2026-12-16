export type Kategorija = {
  id: number;
  naziv: string;
  budzet: number | null;
};

export type Strosek = {
  id: number;
  opis: string;
  znesek: number;
  datum: string;
  samodejnoVnesen?: boolean;
  kategorija: Kategorija | null;
};

export type StrosekInput = Omit<Strosek, "id">;

export type KategorijaInput = Omit<Kategorija, "id">;

export type Uporabnik = {
  id: number;
  ime: string;
  email: string;
  vloga: "UPORABNIK" | "ADMINISTRATOR";
};

export type PrijavaInput = {
  email: string;
  geslo: string;
};

export type RegistracijaInput = PrijavaInput & {
  ime: string;
};

export type PrijavaResponse = {
  token: string;
  uporabnik: Uporabnik;
};

export type PostavkaPregleda = {
  kategorijaId: number | null;
  naziv: string;
  budzet: number | null;
  porabljeno: number;
  porabljenoPrejsnji: number;
  delez: number;
  preseceno: boolean;
};

export type PregledPorabeOdgovor = {
  mesec: string;
  skupaj: number;
  skupajPrejsnji: number;
  prihodki: number;
  mesecniBudzet: number | null;
  // mesečni budget − poraba; brez budgeta prihodki − poraba
  preostanek: number;
  postavke: PostavkaPregleda[];
};

export type StopnjaOpozorila = "PRIBLIZEVANJE" | "PRESEGANJE";

export type Opozorilo = {
  id: number;
  // null pri opozorilu za mesečni budget
  kategorijaId: number | null;
  naziv: string;
  stopnja: StopnjaOpozorila;
  poraba: number;
  budzet: number;
  delez: number;
  leto: number;
  mesec: number;
  prebrano: boolean;
  ustvarjeno: string;
};

export type MesecniBudzet = {
  budzet: number | null;
};

// račun, kot ga vidi administrator (brez finančnih podatkov)
export type AdminUporabnik = {
  id: number;
  ime: string;
  email: string;
  datumRegistracije: string | null;
  vloga: Uporabnik["vloga"];
  blokiran: boolean;
};

export type VirPrihodka = "STIPENDIJA" | "STUDENTSKO_DELO" | "ZEPNINA" | "DRUGO";

export type Prihodek = {
  id: number;
  znesek: number;
  datum: string;
  vir: VirPrihodka;
  opis: string | null;
};

export type PrihodekInput = Omit<Prihodek, "id">;

export type PrihodkiOdgovor = {
  mesec: string;
  skupaj: number;
  prihodki: Prihodek[];
};


export type PonavljajociStrosek = {
  id: number;
  opis: string;
  znesek: number;
  danVMesecu: number;
  // oblika YYYY-MM
  zacetniMesec: string;
  koncniMesec: string | null;
  aktiven: boolean;
  kategorija: Kategorija;
};

export type PonavljajociStrosekInput = Omit<PonavljajociStrosek, "id" | "aktiven" | "kategorija"> & {
  kategorija: Kategorija | null;
};

export type MesecStatistike = {
  mesec: string;
  skupaj: number;
};

export type KategorijaStatistike = {
  kategorijaId: number | null;
  naziv: string;
  skupaj: number;
  delez: number;
  povprecjeNaMesec: number;
};

export type StatistikaOdgovor = {
  od: string;
  do: string;
  skupaj: number;
  povprecjeNaMesec: number;
  meseci: MesecStatistike[];
  kategorije: KategorijaStatistike[];
};

// ena vrstica primerjave: kategorija (ali »Brez kategorije«) v mesecu A in mesecu B
export type PostavkaPrimerjave = {
  kategorijaId: number | null;
  naziv: string;
  znesekA: number;
  znesekB: number;
  // B − A
  razlika: number;
  // (B − A) / A × 100 na eno decimalko; null, kadar je A = 0 (»nova poraba«)
  razlikaOdstotek: number | null;
};

export type PrimerjavaMesecev = {
  mesecA: string;
  mesecB: string;
  skupajA: number;
  skupajB: number;
  razlika: number;
  razlikaOdstotek: number | null;
  postavke: PostavkaPrimerjave[];
};
