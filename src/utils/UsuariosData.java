package utils;

import models.Administrador;
import models.Cajero;

import java.util.ArrayList;

// Clase contenedora simple. Junta las dos listas de usuarios
// (administradores y cajeros) en un solo objeto para poder guardarlas
// dentro del mismo archivo usuarios.json.
public class UsuariosData {

    public ArrayList<Administrador> administradores;
    public ArrayList<Cajero> cajeros;

    public UsuariosData() {
        this.administradores = new ArrayList<>();
        this.cajeros = new ArrayList<>();
    }
}
