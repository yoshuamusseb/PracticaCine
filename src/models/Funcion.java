package models;

import java.util.ArrayList;

// Una funcion es: una pelicula + una sala + fecha + hora.
// Es el "evento" al que el cliente compra el boleto.
//
// Guarda los asientos vendidos como una lista de codigos ("A1", "B4"...).
// No guardo objetos Asiento completos porque seria informacion repetida:
// con saber cuales codigos estan ocupados es suficiente.
public class Funcion {

    private int idFuncion;
    private int idPelicula;
    private int idSala;
    private String fecha; // dd/MM/yyyy
    private String hora;  // HH:mm
    private ArrayList<String> asientosOcupados;

    public Funcion() {
        this.idFuncion = 0;
        this.idPelicula = 0;
        this.idSala = 0;
        this.fecha = "";
        this.hora = "";
        this.asientosOcupados = new ArrayList<>();
    }

    public Funcion(int idFuncion, int idPelicula, int idSala, String fecha, String hora) {
        this.idFuncion = idFuncion;
        this.idPelicula = idPelicula;
        this.idSala = idSala;
        this.fecha = fecha;
        this.hora = hora;
        this.asientosOcupados = new ArrayList<>();
    }

    public int getIdFuncion() { return idFuncion; }
    public void setIdFuncion(int idFuncion) { this.idFuncion = idFuncion; }

    public int getIdPelicula() { return idPelicula; }
    public void setIdPelicula(int idPelicula) { this.idPelicula = idPelicula; }

    public int getIdSala() { return idSala; }
    public void setIdSala(int idSala) { this.idSala = idSala; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }

    // si el JSON viejo no tenia la lista, la inicializo vacia para no romper
    public ArrayList<String> getAsientosOcupados() {
        if (asientosOcupados == null) {
            asientosOcupados = new ArrayList<>();
        }
        return asientosOcupados;
    }

    public void setAsientosOcupados(ArrayList<String> asientosOcupados) {
        this.asientosOcupados = asientosOcupados;
    }

    // marca un asiento como vendido
    public void ocuparAsiento(String codigoAsiento) {
        if (asientosOcupados == null) {
            asientosOcupados = new ArrayList<>();
        }
        asientosOcupados.add(codigoAsiento);
    }

    // true si el asiento esta libre
    public boolean asientoDisponible(String codigoAsiento) {
        if (asientosOcupados == null) return true;
        return !asientosOcupados.contains(codigoAsiento);
    }

    @Override
    public String toString() {
        int vendidos = (asientosOcupados == null) ? 0 : asientosOcupados.size();
        return "Funcion ID: " + idFuncion + " | Pelicula: " + idPelicula
                + " | Sala: " + idSala + " | " + fecha + " " + hora
                + " | Asientos vendidos: " + vendidos;
    }
}
