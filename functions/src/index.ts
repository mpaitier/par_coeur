// Sends an e-mail for each report written by the app in reports/{reportId},
// so that no report waits in the console unseen.
//
// Setup once:
//   firebase functions:secrets:set GMAIL_APP_PASSWORD
// with an app password of the Gmail account below (Google account >
// Security > App passwords, two-step verification required).

import { logger } from "firebase-functions";
import { onDocumentCreated } from "firebase-functions/firestore";
import { defineSecret } from "firebase-functions/params";
import { createTransport } from "nodemailer";
import { buildReportEmail, type ReportData } from "./reportEmail.js";

// Sends the e-mails and receives them
const MODERATION_EMAIL = "mpaitier.apps@gmail.com";

// Must be the location of the Firestore database, or the closest functions
// region to it (eur3 and europe-west1 give europe-west1)
const REGION = "europe-west1";

const gmailAppPassword = defineSecret("GMAIL_APP_PASSWORD");

export const notifyReport = onDocumentCreated(
  { document: "reports/{reportId}", region: REGION, secrets: [gmailAppPassword] },
  async (event) => {
    const data = event.data?.data() as ReportData | undefined;
    if (!data) return;
    const email = buildReportEmail(event.params.reportId, data, process.env.GCLOUD_PROJECT ?? "par-coeur-83");
    const transport = createTransport({
      service: "gmail",
      auth: { user: MODERATION_EMAIL, pass: gmailAppPassword.value() },
    });
    // A thrown error is only logged: a lost e-mail does not lose the report,
    // which stays in the console
    try {
      await transport.sendMail({
        from: `Par cœur <${MODERATION_EMAIL}>`,
        to: MODERATION_EMAIL,
        subject: email.subject,
        text: email.text,
      });
    } catch (error) {
      logger.error("Sending the report e-mail failed", { reportId: event.params.reportId, error });
    }
  },
);
