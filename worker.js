const ALLOWED_ORIGIN = "https://gilbertacosta2007-prog.github.io";

function json(data, status = 200) {
  return new Response(JSON.stringify(data), {
    status,
    headers: {
      "Content-Type": "application/json; charset=utf-8",
      "Access-Control-Allow-Origin": ALLOWED_ORIGIN,
      "Access-Control-Allow-Methods": "POST, GET, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type",
      "Vary": "Origin"
    }
  });
}

export default {
  async fetch(request, env) {
    const origin = request.headers.get("Origin") || "";
    if (origin && origin !== ALLOWED_ORIGIN) {
      return new Response("Origin not allowed", { status: 403 });
    }

    if (request.method === "OPTIONS") {
      return new Response(null, {
        status: 204,
        headers: {
          "Access-Control-Allow-Origin": ALLOWED_ORIGIN,
          "Access-Control-Allow-Methods": "POST, GET, OPTIONS",
          "Access-Control-Allow-Headers": "Content-Type",
          "Access-Control-Max-Age": "86400",
          "Vary": "Origin"
        }
      });
    }

    if (request.method === "GET") {
      return json({ ok: true, service: "JARVIS AI", status: "online" });
    }

    if (request.method !== "POST") {
      return json({ error: "Método no permitido." }, 405);
    }

    if (!env.GEMINI_API_KEY) {
      return json({
        error: "Falta configurar GEMINI_API_KEY en los secretos de producción de Cloudflare.",
        diagnostic: { stage: "cloudflare-secret", configured: false }
      }, 503);
    }

    let body;
    try {
      const raw = await request.text();
      if (raw.length > 8000) return json({ error: "El mensaje es demasiado largo." }, 413);
      body = JSON.parse(raw);
    } catch {
      return json({ error: "La solicitud recibida no es JSON válido." }, 400);
    }

    const message = typeof body.message === "string" ? body.message.trim() : "";
    if (!message) return json({ error: "Escriba un mensaje." }, 400);
    if (message.length > 4000) return json({ error: "El mensaje supera el límite permitido." }, 413);

    try {
      // Reintenta únicamente los errores 503 de saturación temporal de Gemini.
      let googleResponse;
      for (let attempt = 0; attempt < 3; attempt++) {
        const geminiController = new AbortController();
        const geminiTimeout = setTimeout(() => geminiController.abort(), 18000);
        try {
          googleResponse = await fetch(
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent",
            {
              method: "POST",
              headers: {
                "Content-Type": "application/json",
                "x-goog-api-key": env.GEMINI_API_KEY
              },
              body: JSON.stringify({
                system_instruction: {
                  parts: [{
                    text: "Eres JARVIS, un asistente personal de inteligencia artificial. Habla en español, con tono formal, profesional, elegante, claro y respetuoso. Responde de forma útil y concisa. No afirmes que puedes controlar dispositivos, cuentas o aplicaciones si no tienes una herramienta real para hacerlo."
                  }]
                },
                contents: [{ role: "user", parts: [{ text: message }] }],
                generationConfig: { temperature: 0.7, maxOutputTokens: 700 }
              }),
              signal: geminiController.signal
            }
          );
        } finally {
          clearTimeout(geminiTimeout);
        }
        if (googleResponse.status !== 503 || attempt === 2) break;
        const delayMs = 1000 * (2 ** attempt) + Math.floor(Math.random() * 400);
        await new Promise(resolve => setTimeout(resolve, delayMs));
      }

      const rawResult = await googleResponse.text();
      let result;
      try {
        result = JSON.parse(rawResult);
      } catch {
        return json({
          error: "Google Gemini devolvió una respuesta que no se pudo interpretar.",
          diagnostic: {
            stage: "google-response-parse",
            httpStatus: googleResponse.status,
            contentType: googleResponse.headers.get("content-type") || "unknown",
            responsePreview: rawResult.slice(0, 300)
          }
        }, 502);
      }

      if (!googleResponse.ok) {
        const googleError = result?.error || {};
        return json({
          error: googleResponse.status === 429
            ? "Se alcanzó el límite temporal de solicitudes de Gemini."
            : "Google Gemini rechazó la solicitud.",
          diagnostic: {
            stage: "google-api",
            httpStatus: googleResponse.status,
            status: googleError.status || "UNKNOWN",
            message: googleError.message || "Google no proporcionó detalles."
          }
        }, 502);
      }

      const candidate = result?.candidates?.[0];
      const answer = candidate?.content?.parts
        ?.map(part => typeof part.text === "string" ? part.text : "")
        .join("")
        .trim();

      if (!answer) {
        return json({
          error: "Gemini recibió la solicitud, pero no devolvió texto.",
          diagnostic: {
            stage: "empty-model-response",
            httpStatus: googleResponse.status,
            candidateCount: Array.isArray(result?.candidates) ? result.candidates.length : 0,
            finishReason: candidate?.finishReason || null,
            blockReason: result?.promptFeedback?.blockReason || null,
            responseKeys: Object.keys(result || {})
          }
        }, 502);
      }

      return json({ ok: true, reply: answer });
    } catch (error) {
      const timedOut = error instanceof Error && error.name === "AbortError";
      return json({
        error: timedOut
          ? "Google Gemini tardó más de 18 segundos en responder."
          : "Cloudflare no pudo completar la conexión con Google Gemini.",
        diagnostic: {
          stage: timedOut ? "google-timeout" : "worker-fetch",
          message: error instanceof Error ? error.message : String(error)
        }
      }, 502);
    }
  }
};
