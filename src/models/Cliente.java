package models;

// El cliente que compra un boleto.
// No hereda de Persona porque Persona es solo para usuarios que se loguean
// (admin/cajero). El cliente nunca se loguea, solo viene al cine.
public class Cliente {

    private int idCliente;
    private String nombre;
    private String telefono;
    private String email;
    private int edad; // con la edad calculo la categoria automatica

    public Cliente() {
        this.idCliente = 0;
        this.nombre = "Sin Nombre";
        this.telefono = "";
        this.email = "";
        this.edad = 0;
    }

    public Cliente(int idCliente, String nombre, String telefono, String email, int edad) {
        this.idCliente = idCliente;
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
        this.edad = edad;
    }

    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }

    // calcula la categoria segun la edad
    // si el cliente esta registrado el cajero no la elige a mano,
    // la sacamos de aqui
    public String getCategoriaAutomatica() {
        if (edad < 12) return "Nino";
        if (edad >= 60) return "Mayor";
        return "Adulto";
    }

    @Override
    public String toString() {
        return "ID: " + idCliente + " | " + nombre + " | Tel: " + telefono
                + " | Email: " + email + " | Edad: " + edad + " (" + getCategoriaAutomatica() + ")";
    }
}
