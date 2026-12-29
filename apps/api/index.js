import { createRemoteJWKSet, jwtVerify } from "jose";

const keys = createRemoteJWKSet(new URL("https://www.googleapis.com/oauth2/v3/certs"));
const audience = "366344968940-at41uv710p3ajkm9lrpk73jpl5c7o8ka.apps.googleusercontent.com";

async function identity(request, keySet) {
  const authorization = request.headers.get("Authorization");
  if (!authorization?.startsWith("Bearer ")) return null;

  try {
    const { payload } = await jwtVerify(authorization.slice(7), keySet, {
      algorithms: ["RS256"],
      issuer: ["https://accounts.google.com", "accounts.google.com"],
      audience,
      requiredClaims: ["exp", "sub", "iat"],
    });
    return payload.sub;
  } catch {
    return null;
  }
}

export async function sync(request, db, keySet = keys) {
  if (request.method !== "POST" || new URL(request.url).pathname !== "/progress") {
    return new Response(null, { status: 404 });
  }

  const subject = await identity(request, keySet);
  if (!subject) return new Response(null, { status: 401 });

  const body = await request.json().catch(() => null);
  const completed = body?.completed;
  if (!Number.isInteger(completed) || completed < 0 || completed > 18) {
    return new Response(null, { status: 400 });
  }

  const progress = await db.prepare(`
    INSERT INTO learners (google_subject, completed) VALUES (?, ?)
    ON CONFLICT (google_subject) DO UPDATE SET completed = max(completed, excluded.completed)
    RETURNING completed
  `).bind(subject, completed).first();

  return Response.json(progress, { headers: { "Cache-Control": "no-store" } });
}

export default {
  fetch(request, env) {
    return sync(request, env.DB);
  },
};
