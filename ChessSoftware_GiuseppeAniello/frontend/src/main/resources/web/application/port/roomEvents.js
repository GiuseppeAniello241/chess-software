// Puerto para recibir los avisos de una sala.
export class RoomEvents {

    // Llama a listener(type, data) con cada aviso y devuelve una función para dejar de escuchar.
    // Además de los avisos del servidor, envía OFFLINE y ONLINE si se corta o vuelve la conexión.
    subscribe(code, userId, listener) { throw new Error("Sin implementar"); }
}
