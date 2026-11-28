const ALLOWED_ORIGIN = "https://gilbertacosta2007-prog.github.io";

function json(data, status = 200, origin = ALLOWED_ORIGIN) {
  return new Response(JSON.stringify(data), {
    status,
    headers: {
      "Content-Type": "application/json; charset=utf-8",
      "Access-Control-Allow-Origin": origin,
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
      return json({ error: "Falta configurar la clave GEMINI_API_KEY en Cloudflare." }, 503);
    }

    let body;
    try {
      const raw = await request.text();
      if (raw.length > 8000) return json({ error: "El mensaje es demasiado largo." }, 413);
      body = JSON.parse(raw);
    } catch {
      return json({ error: "Solicitud JSON no válida." }, 400);
    }

    const message = typeof body.message === "string" ? body.message.trim() : "";
    if (!message) return json({ error: "Escriba un mensaje." }, 400);
    if (message.length > 4000) return json({ error: "El mensaje supera el límite permitido." }, 413);

    try {
      const response = await fetch(
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent",
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            "x-goog-api-key": env.GEMINI_API_KEY
          },
          body: JSON.stringify({
            system_instruction: {
              parts: [{
                text: "Eres JARVIS, un asistente personal de inteligencia artificial. Habla en español, con tono masculino en la voz del navegador, formal, profesional, elegante, claro y respetuoso. Responde de forma útil y concisa. No afirmes que puedes controlar dispositivos, cuentas o aplicaciones si no tienes una herramienta real para hacerlo."
              }]
            },
            contents: [{ role: "user", parts: [{ text: message }] }],
            generationConfig: { temperature: 0.7, maxOutputTokens: 700 }
          })
        }
      );

      const result = await response.json();
      if (!response.ok) {
        const googleError = result?.error || {};
        return json({
          error: response.status === 429
            ? "Se alcanzó temporalmente el límite de uso de Gemini."
            : "Gemini rechazó la solicitud.",
          diagnostic: {
            httpStatus: response.status,
            status: googleError.status || "UNKNOWN",
            message: googleError.message || "Google no proporcionó detalles."
          }
        }, response.status === 429 ? 429 : 502);
      }

      const answer = result.candidates?.[0]?.content?.parts
        ?.map(part => part.text || "")
        .join("")
        .trim();

      if (!answer) return json({ error: "Gemini no devolvió una respuesta de texto." }, 502);
      return json({ reply: answer });
    } catch {
      return json({ error: "No se pudo conectar con el servicio de inteligencia artificial." }, 502);
    }
  }
};
