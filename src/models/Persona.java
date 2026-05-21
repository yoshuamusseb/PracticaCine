package models;

// Clase base de los usuarios del sistema.
// De aqui heredan Cajero y Administrador.
// La hice abstracta porque no tiene sentido crear una Persona "generica":
// siempre va a ser un Cajero o un Admin.
public abstract class Persona {

    // datos basicos comunes a cualquier usuario
    private int idPersona;
    private String nombre;
    private String usuario;
    private String contrasena;

    // constructor vacio, por si despues le asigno los valores con setters
    public Persona() {
        this.idPersona = 0;
        this.nombre = "Sin Nombre";
        this.usuario = "usuario";
        this.contrasena = "1234";
    }

    public Persona(int idPersona, String nombre, String usuario, String contrasena) {
        this.idPersona = idPersona;
        this.nombre = nombre;
        this.usuario = usuario;
        this.contrasena = contrasena;
    }

    // metodo abstracto: obliga a las hijas a decir cual es su rol
    public abstract String getRol();

    public int getIdPersona() { return idPersona; }
    public void setIdPersona(int idPersona) { this.idPersona = idPersona; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    // sobrescribo toString para imprimir los datos bonitos
    // OJO: usa getRol() que es abstracto, asi cada hija "se imprime" con su rol
    @Override
    public String toString() {
        return "ID: " + idPersona + " | Nombre: " + nombre + " | Usuario: " + usuario + " | Rol: " + getRol();
    }
}
