// Sends an e-mail to the moderation address through Resend (resend.com).
// Without a domain of our own, Resend sends from onboarding@resend.dev, and
// only to the address of the Resend account: that account is MODERATION_EMAIL.

import { logger } from "firebase-functions";

// Receives the e-mails: the address of the Resend account
export const MODERATION_EMAIL = "mpaitier.apps@gmail.com";

// The only sender Resend allows until a domain is verified
const SENDER = "Par cœur <onboarding@resend.dev>";

export interface OutgoingEmail {
  subject: string;
  text: string;
  // Answering the e-mail writes to this address
  replyTo?: string;
}

// A failure is only logged: the document that triggered the e-mail stays in
// the console, nothing is lost
export async function sendEmail(apiKey: string, email: OutgoingEmail, context: Record<string, unknown>): Promise<void> {
  try {
    const response = await fetch("https://api.resend.com/emails", {
      method: "POST",
      headers: { Authorization: `Bearer ${apiKey}`, "Content-Type": "application/json" },
      body: JSON.stringify({
        from: SENDER,
        to: [MODERATION_EMAIL],
        subject: email.subject,
        text: email.text,
        ...(email.replyTo ? { reply_to: email.replyTo } : {}),
      }),
    });
    if (!response.ok) {
      logger.error("Resend refused the e-mail", { ...context, status: response.status, body: await response.text() });
    }
  } catch (error) {
    logger.error("Sending the e-mail failed", { ...context, error });
  }
}
