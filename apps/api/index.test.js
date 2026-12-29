import { expect, test } from "bun:test";
import { Database } from "bun:sqlite";
import { generateKeyPair, SignJWT } from "jose";
import { sync } from "./index.js";

const { publicKey, privateKey } = await generateKeyPair("RS256");
const database = new Database(":memory:");
database.run(await Bun.file(import.meta.dir + "/schema.sql").text());

const db = {
  prepare(sql) {
    return { bind: (...args) => ({ first: () => database.query(sql).get(...args) }) };
  },
};

async function send(subject, completed, expiry = "5m") {
  const token = await new SignJWT({})
    .setProtectedHeader({ alg: "RS256" })
    .setIssuer("https://accounts.google.com")
    .setAudience("366344968940-at41uv710p3ajkm9lrpk73jpl5c7o8ka.apps.googleusercontent.com")
    .setSubject(subject)
    .setIssuedAt()
    .setExpirationTime(expiry)
    .sign(privateKey);

  const request = new Request("https://example.org/radio-mar/progress", {
    method: "POST",
    headers: { Authorization: "Bearer " + token },
    body: JSON.stringify({ completed }),
  });
  return sync(request, db, publicKey);
}

test("a second device restores progress without overwriting newer work", async () => {
  expect(await (await send("first", 8)).json()).toEqual({ completed: 8 });
  expect(await (await send("first", 0)).json()).toEqual({ completed: 8 });
  expect(await (await send("second", 0)).json()).toEqual({ completed: 0 });
});

test("rejects expired tokens and impossible counts", async () => {
  expect((await send("first", 10, 1)).status).toBe(401);
  expect((await send("first", 288)).status).toBe(200);
  expect((await send("first", 289)).status).toBe(400);
});
