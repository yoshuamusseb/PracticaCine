package models;

// Administrador tambien hereda de Persona.
// Igual que Cajero pero con nivelAcceso en lugar de turno
// y el rol cambia a "Administrador".
public class Administrador extends Persona {

    private String nivelAcceso; // por ahora siempre "Total"

    public Administrador() {
        super();
        this.nivelAcceso = "Total";
    }

    public Administrador(int idPersona, String nombre, String usuario, String contrasena, String nivelAcceso) {
        super(idPersona, nombre, usuario, contrasena);
        this.nivelAcceso = nivelAcceso;
    }

    public String getNivelAcceso() { return nivelAcceso; }
    public void setNivelAcceso(String nivelAcceso) { this.nivelAcceso = nivelAcceso; }

    @Override
    public String getRol() {
        return "Administrador";
    }

    @Override
    public String toString() {
        return super.toString() + " | Nivel: " + nivelAcceso;
    }
}
