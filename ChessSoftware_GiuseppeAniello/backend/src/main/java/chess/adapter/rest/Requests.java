package chess.adapter.rest;

import io.javalin.http.Context;

// Lectura de los datos comunes a todas las peticiones
class Requests {

    private Requests() {
    }

    static String userId(Context ctx) {
        return ctx.header("X-User-Id");
    }

    static <T> T body(Context ctx, Class<T> type) {
        String text = ctx.body().trim();
        if (text.isEmpty() || text.equals("null"))
            throw new IllegalArgumentException("Faltan los datos de la petición");
        return ctx.bodyAsClass(type);
    }
}
