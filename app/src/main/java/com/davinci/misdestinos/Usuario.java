package com.davinci.misdestinos;

/**
 * Modelo del documento que se guarda en la colección "usuarios" de Firestore.
 * Necesita un constructor vacío para que Firestore pueda deserializarlo automáticamente.
 */
public class Usuario {
    public String nombre;
    public String email;
    public String paisOrigen;
    public String destinoSonado;

    public Usuario() {
        // Requerido por Firestore
    }

    public Usuario(String nombre, String email, String paisOrigen, String destinoSonado) {
        this.nombre = nombre;
        this.email = email;
        this.paisOrigen = paisOrigen;
        this.destinoSonado = destinoSonado;
    }
}
