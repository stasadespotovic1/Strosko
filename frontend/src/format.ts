const valuta = new Intl.NumberFormat("sl-SI", { style: "currency", currency: "EUR" });
const datum = new Intl.DateTimeFormat("sl-SI", { day: "numeric", month: "numeric", year: "numeric" });

export const formatZnesek = (znesek: number): string => valuta.format(znesek);

export const formatDatum = (iso: string): string => (iso ? datum.format(new Date(iso)) : "-");

// današnji datum po lokalnem času (toISOString bi po polnoči vrnil včerajšnjega)
export const danes = (): string => {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
};

export const VIRI_PRIHODKA: { vrednost: "STIPENDIJA" | "STUDENTSKO_DELO" | "ZEPNINA" | "DRUGO"; naziv: string }[] = [
  { vrednost: "STIPENDIJA", naziv: "Štipendija" },
  { vrednost: "STUDENTSKO_DELO", naziv: "Študentsko delo" },
  { vrednost: "ZEPNINA", naziv: "Žepnina" },
  { vrednost: "DRUGO", naziv: "Drugo" },
];

export const nazivVira = (vir: string): string => VIRI_PRIHODKA.find((v) => v.vrednost === vir)?.naziv ?? vir;
