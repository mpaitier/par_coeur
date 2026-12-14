// Builds the e-mail sent for each bug report or idea sent from the settings.
// No Firebase here, so it is tested with node:test.

import { consoleLink } from "./consoleLink.js";
import type { OutgoingEmail } from "./resend.js";

// The fields written by the app (FeedbackModel.kt)
export interface FeedbackData {
  type?: string;
  message?: string;
  contactEmail?: string;
  appVersion?: string;
  androidVersion?: string;
  device?: string;
  createdAt?: number;
  ownerId?: string;
}

const SUBJECT_LENGTH = 60;

export function buildFeedbackEmail(feedbackId: string, feedback: FeedbackData, projectId: string): OutgoingEmail {
  const isBug = feedback.type === "BUG";
  const message = feedback.message?.trim() ?? "";
  // The first line of the message, cut, so the inbox lists them apart
  const firstLine = message.split("\n")[0] ?? "";
  const summary = firstLine.length > SUBJECT_LENGTH ? `${firstLine.slice(0, SUBJECT_LENGTH)}…` : firstLine;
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
    subject: `[Par cœur] ${isBug ? "Bug" : "Idée"} : ${summary || "sans titre"}`,
    text: lines.join("\n"),
    ...(contact ? { replyTo: contact } : {}),
  };
}
