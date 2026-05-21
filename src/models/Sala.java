package models;

// Sala fisica del cine. Tiene filas x columnas de asientos.
// Las filas se identifican con letras (A, B, C...) y las columnas con numeros,
// asi cada asiento queda como "A1", "B4", etc.
public class Sala {

    private int idSala;
    private String nombre;
    private int filas;
    private int columnas;
    private String tipo; // 2D / 3D / Dolby

    public Sala() {
        this.idSala = 0;
        this.nombre = "Sala 1";
        this.filas = 5;
        this.columnas = 8;
        this.tipo = "2D";
    }

    public Sala(int idSala, String nombre, int filas, int columnas, String tipo) {
        this.idSala = idSala;
        this.nombre = nombre;
        this.filas = filas;
        this.columnas = columnas;
        this.tipo = tipo;
    }

    public int getIdSala() { return idSala; }
    public void setIdSala(int idSala) { this.idSala = idSala; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getFilas() { return filas; }
    public void setFilas(int filas) { this.filas = filas; }

    public int getColumnas() { return columnas; }
    public void setColumnas(int columnas) { this.columnas = columnas; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    // total de asientos = filas * columnas
    // lo usa VentaService para validar que la sala no este llena
    public int getCapacidad() {
        return filas * columnas;
    }

    @Override
    public String toString() {
        return "ID: " + idSala + " | " + nombre + " | " + filas + "x" + columnas
                + " | Tipo: " + tipo + " | Capacidad: " + getCapacidad();
    }
}
