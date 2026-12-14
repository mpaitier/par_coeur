// Sends an e-mail for each report written by the app in reports/{reportId},
// so that no report waits in the console unseen.
//
// The e-mails go through Resend (resend.com). Without a domain of our own,
// Resend sends from onboarding@resend.dev, and only to the address of the
// Resend account: that account is the moderation address below.
//
// Setup once:
//   firebase functions:secrets:set RESEND_API_KEY
// with an API key created in the Resend dashboard (API Keys, "Sending access").

import { logger } from "firebase-functions";
import { onDocumentCreated } from "firebase-functions/firestore";
import { defineSecret } from "firebase-functions/params";
import { buildReportEmail, type ReportData } from "./reportEmail.js";

// Receives the e-mails: the address of the Resend account
const MODERATION_EMAIL = "mpaitier.apps@gmail.com";

// The only sender Resend allows until a domain is verified
const SENDER = "Par cœur <onboarding@resend.dev>";

// Must be the location of the Firestore database, or the closest functions
// region to it (eur3 and europe-west1 give europe-west1)
const REGION = "europe-west1";

const resendApiKey = defineSecret("RESEND_API_KEY");

export const notifyReport = onDocumentCreated(
  { document: "reports/{reportId}", region: REGION, secrets: [resendApiKey] },
  async (event) => {
    const data = event.data?.data() as ReportData | undefined;
    if (!data) return;
    const reportId = event.params.reportId;
    const email = buildReportEmail(reportId, data, process.env.GCLOUD_PROJECT ?? "par-coeur-83");
    // A failure is only logged: a lost e-mail does not lose the report,
    // which stays in the console
    try {
      const response = await fetch("https://api.resend.com/emails", {
        method: "POST",
        headers: {
          Authorization: `Bearer ${resendApiKey.value()}`,
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ from: SENDER, to: [MODERATION_EMAIL], subject: email.subject, text: email.text }),
      });
      if (!response.ok) {
        logger.error("Resend refused the report e-mail", {
          reportId,
          status: response.status,
          body: await response.text(),
        });
      }
    } catch (error) {
      logger.error("Sending the report e-mail failed", { reportId, error });
    }
  },
);
