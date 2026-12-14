// E-mails sent to the moderation address, through Resend (see resend.ts):
// one for each report of the library, one for each feedback of the settings.
//
// Setup once:
//   firebase functions:secrets:set RESEND_API_KEY
// with an API key created in the Resend dashboard (API Keys, "Sending access").

import { onDocumentCreated } from "firebase-functions/firestore";
import { defineSecret } from "firebase-functions/params";
import { buildFeedbackEmail, type FeedbackData } from "./feedbackEmail.js";
import { buildReportEmail, type ReportData } from "./reportEmail.js";
import { sendEmail } from "./resend.js";

// Must be the location of the Firestore database, or the closest functions
// region to it (the database is in eur3, which gives europe-west1)
const REGION = "europe-west1";

const resendApiKey = defineSecret("RESEND_API_KEY");

function projectId(): string {
  return process.env.GCLOUD_PROJECT ?? "par-coeur-83";
}

export const notifyReport = onDocumentCreated(
  { document: "reports/{reportId}", region: REGION, secrets: [resendApiKey] },
  async (event) => {
    const data = event.data?.data() as ReportData | undefined;
    if (!data) return;
    const reportId = event.params.reportId;
    await sendEmail(resendApiKey.value(), buildReportEmail(reportId, data, projectId()), { reportId });
  },
);

export const notifyFeedback = onDocumentCreated(
  { document: "feedback/{feedbackId}", region: REGION, secrets: [resendApiKey] },
  async (event) => {
    const data = event.data?.data() as FeedbackData | undefined;
    if (!data) return;
    const feedbackId = event.params.feedbackId;
    await sendEmail(resendApiKey.value(), buildFeedbackEmail(feedbackId, data, projectId()), { feedbackId });
  },
);
