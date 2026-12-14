import assert from "node:assert/strict";
import { test } from "node:test";
import { buildReportEmail } from "./reportEmail.js";

test("a reported item gives its title, reason and console links", () => {
  const email = buildReportEmail(
    "r1",
    {
      target: "CONTENT",
      reason: "SPAM",
      comment: "  pub  ",
      reportedUserId: "u-frakas",
      reportedUsername: "Frakas",
      itemType: "DEFINITION",
      itemId: "d1",
      title: "Mitose",
      createdAt: 0,
      ownerId: "u-me",
    },
    "par-coeur-83",
  );

  assert.equal(email.subject, "[Par cœur] Contenu signalé : Mitose (Publicité ou spam)");
  assert.match(email.text, /Commentaire : pub\n/);
  assert.match(email.text, /Utilisateur visé : Frakas \(u-frakas\)/);
  assert.match(email.text, /data\/%2Freports%2Fr1/);
  assert.match(email.text, /data\/%2Fdefinitions%2Fd1/);
});

test("a reported user is named in the subject", () => {
  const email = buildReportEmail("r2", { target: "AUTHOR", reason: "HARASSMENT", reportedUsername: "Frakas" }, "p");

  assert.equal(email.subject, "[Par cœur] Utilisateur signalé : Frakas (Insultes, harcèlement ou propos haineux)");
  assert.match(email.text, /Commentaire : aucun/);
});

test("an unexpected document still gives a readable e-mail", () => {
  const email = buildReportEmail("r3", {}, "p");

  assert.match(email.subject, /Contenu signalé : élément \(inconnu\)/);
  assert.doesNotMatch(email.text, /Élément dans la console/);
});
