package models;

// Cajero hereda de Persona: tiene todos sus atributos
// + el turno (que solo tiene sentido para un cajero).
public class Cajero extends Persona {

    private String turno; // "Manana", "Tarde" o "Noche"

    public Cajero() {
        super(); // llamamos al constructor de Persona
        this.turno = "Tarde";
    }

    public Cajero(int idPersona, String nombre, String usuario, String contrasena, String turno) {
        super(idPersona, nombre, usuario, contrasena);
        this.turno = turno;
    }

    public String getTurno() { return turno; }
    public void setTurno(String turno) { this.turno = turno; }

    // implementacion del metodo abstracto de Persona
    @Override
    public String getRol() {
        return "Cajero";
    }

    // reuso el toString del padre y le pego el turno
    @Override
    public String toString() {
        return super.toString() + " | Turno: " + turno;
    }
}
