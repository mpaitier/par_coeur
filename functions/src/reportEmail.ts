// Builds the e-mail sent for each new report. No Firebase here, so it is
// tested with node:test.

// The fields written by the app (ReportModel.kt), all optional: a document
// that does not match still gives a readable e-mail
export interface ReportData {
  target?: string;
  reason?: string;
  comment?: string;
  reportedUserId?: string;
  reportedUsername?: string;
  itemType?: string;
  itemId?: string;
  title?: string;
  createdAt?: number;
  ownerId?: string;
}

export interface ReportEmail {
  subject: string;
  text: string;
}

const REASONS: Record<string, string> = {
  INAPPROPRIATE: "Contenu sexuel, violent ou choquant",
  HARASSMENT: "Insultes, harcèlement ou propos haineux",
  PERSONAL_DATA: "Informations personnelles sur quelqu'un",
  COPYRIGHT: "Contenu protégé",
  SPAM: "Publicité ou spam",
  OTHER: "Autre chose",
};

const ITEM_TYPES: Record<string, string> = {
  COURSE: "cours",
  CHAPTER: "chapitre",
  DEFINITION: "définition",
  FLASHCARD: "flashcard",
};

// Firestore collection of each item type, to open the item in the console
const COLLECTIONS: Record<string, string> = {
  COURSE: "courses",
  CHAPTER: "chapters",
  DEFINITION: "definitions",
  FLASHCARD: "flashcards",
};

function consoleLink(projectId: string, collection: string, documentId: string): string {
  const path = encodeURIComponent(`/${collection}/${documentId}`);
  return `https://console.firebase.google.com/project/${projectId}/firestore/databases/-default-/data/${path}`;
}

export function buildReportEmail(reportId: string, report: ReportData, projectId: string): ReportEmail {
  const isAuthor = report.target === "AUTHOR";
  const reason = REASONS[report.reason ?? ""] ?? report.reason ?? "inconnu";
  const itemType = ITEM_TYPES[report.itemType ?? ""] ?? report.itemType ?? "élément";
  const username = report.reportedUsername || "sans nom";
  const subject = isAuthor
    ? `[Par cœur] Utilisateur signalé : ${username} (${reason})`
    : `[Par cœur] Contenu signalé : ${report.title || itemType} (${reason})`;

  const date = report.createdAt ? new Date(report.createdAt).toISOString() : "inconnue";
  const lines = [
    isAuthor ? "Un utilisateur a été signalé dans la librairie." : "Un contenu a été signalé dans la librairie.",
    "",
    `Motif : ${reason}`,
    `Commentaire : ${report.comment?.trim() || "aucun"}`,
    "",
    `Utilisateur visé : ${username} (${report.reportedUserId || "uid inconnu"})`,
    `Élément : ${itemType} « ${report.title || "sans titre"} » (${report.itemId || "id inconnu"})`,
    `Envoyé par : ${report.ownerId || "inconnu"}, le ${date}`,
    "",
    `Signalement : ${consoleLink(projectId, "reports", reportId)}`,
  ];
  const collection = COLLECTIONS[report.itemType ?? ""];
  if (collection && report.itemId) {
    lines.push(`Élément dans la console : ${consoleLink(projectId, collection, report.itemId)}`);
  }
  lines.push(
    "",
    "Pour retirer un contenu : le supprimer, ou passer sa visibility à PRIVATE et supprimer sa fiche library.",
  );
  return { subject, text: lines.join("\n") };
}
