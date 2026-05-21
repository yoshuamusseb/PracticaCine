package services;

import models.Administrador;
import models.Cajero;
import models.Persona;
import utils.CineException;
import utils.JsonHelper;
import utils.UsuariosData;

import java.util.ArrayList;

// Servicio de autenticacion.
// Carga los usuarios al iniciar y los busca cuando alguien intenta loguearse.
public class LoginService {

    private ArrayList<Cajero> cajeros;
    private ArrayList<Administrador> administradores;

    public LoginService() {
        // los usuarios estan todos en un solo archivo (usuarios.json)
        // que tiene dos listas adentro: administradores y cajeros
        UsuariosData datos = JsonHelper.cargarUsuarios();
        this.administradores = datos.administradores;
        this.cajeros = datos.cajeros;
    }

    // busca primero entre admins, luego entre cajeros
    // si no encuentra ninguno con esa combinacion, lanza excepcion
    public Persona iniciarSesion(String usuario, String contrasena) throws CineException {

        for (Administrador a : administradores) {
            if (a.getUsuario().equals(usuario) && a.getContrasena().equals(contrasena)) {
                return a;
            }
        }

        for (Cajero c : cajeros) {
            if (c.getUsuario().equals(usuario) && c.getContrasena().equals(contrasena)) {
                return c;
            }
        }

        throw new CineException("Usuario o contrasena incorrectos.");
    }

    public ArrayList<Cajero> getCajeros() { return cajeros; }
    public ArrayList<Administrador> getAdministradores() { return administradores; }
}
