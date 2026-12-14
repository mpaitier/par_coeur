import assert from "node:assert/strict";
import { test } from "node:test";
import { buildFeedbackEmail } from "./feedbackEmail.js";

test("a bug gives its subject, its message and the versions of the phone", () => {
  const email = buildFeedbackEmail(
    "f1",
    {
      type: "BUG",
      subject: "  Plantage à l'ouverture d'un chapitre  ",
      message: "  L'app plante quand j'ouvre un chapitre\nAvec des images  ",
      appVersion: "0.3.0-beta.1",
      androidVersion: "16 (API 36)",
      device: "Google Pixel 9",
      createdAt: 0,
      ownerId: "u-me",
    },
    "par-coeur-83",
  );

  assert.equal(email.subject, "[Par cœur] Bug : Plantage à l'ouverture d'un chapitre");
  assert.match(email.text, /^L'app plante quand j'ouvre un chapitre\nAvec des images\n/);
  assert.match(email.text, /App : 0\.3\.0-beta\.1\nAndroid : 16 \(API 36\)\nTéléphone : Google Pixel 9/);
  assert.match(email.text, /Ne souhaite pas être recontacté/);
  assert.match(email.text, /data\/%2Ffeedback%2Ff1/);
  assert.equal(email.replyTo, undefined);
});

test("an idea with a contact address can be answered directly", () => {
  const email = buildFeedbackEmail(
    "f2",
    { type: "IDEA", subject: "Thème", message: "Un mode sombre plus contrasté", contactEmail: " moi@example.com " },
    "p",
  );

  assert.equal(email.subject, "[Par cœur] Idée : Thème");
  assert.equal(email.replyTo, "moi@example.com");
  assert.match(email.text, /Accepte d'être recontacté : moi@example\.com/);
});

test("a feedback without subject still has a readable e-mail", () => {
  assert.equal(buildFeedbackEmail("f3", { type: "BUG" }, "p").subject, "[Par cœur] Bug : sans objet");
});
