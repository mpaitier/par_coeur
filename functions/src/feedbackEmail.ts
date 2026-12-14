// Builds the e-mail sent for each bug report or idea sent from the settings.
// No Firebase here, so it is tested with node:test.

import { consoleLink } from "./consoleLink.js";
import type { OutgoingEmail } from "./resend.js";

// The fields written by the app (FeedbackModel.kt)
export interface FeedbackData {
  type?: string;
  subject?: string;
  message?: string;
  contactEmail?: string;
  appVersion?: string;
  androidVersion?: string;
  device?: string;
  createdAt?: number;
  ownerId?: string;
}

export function buildFeedbackEmail(feedbackId: string, feedback: FeedbackData, projectId: string): OutgoingEmail {
  const isBug = feedback.type === "BUG";
  const subject = feedback.subject?.trim() ?? "";
  const message = feedback.message?.trim() ?? "";
  const contact = feedback.contactEmail?.trim() ?? "";
  const date = feedback.createdAt ? new Date(feedback.createdAt).toISOString() : "inconnue";
  const lines = [
    message || "(message vide)",
    "",
    "---",
    `App : ${feedback.appVersion || "?"}`,
    `Android : ${feedback.androidVersion || "?"}`,
    `Téléphone : ${feedback.device || "?"}`,
    `Utilisateur : ${feedback.ownerId || "inconnu"}, le ${date}`,
    contact
      ? `Accepte d'être recontacté : ${contact} (répondre à cet e-mail lui écrit)`
      : "Ne souhaite pas être recontacté",
    "",
    `Dans la console : ${consoleLink(projectId, "feedback", feedbackId)}`,
  ];
  return {
    subject: `[Par cœur] ${isBug ? "Bug" : "Idée"} : ${subject || "sans objet"}`,
    text: lines.join("\n"),
    ...(contact ? { replyTo: contact } : {}),
  };
}
