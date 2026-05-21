package models;

// Representa un asiento individual.
// La dejo como modelo pero en la practica los asientos ocupados se guardan
// como una lista de codigos dentro de cada Funcion (es mas liviano que
// tener un objeto Asiento por cada uno).
// Esta clase la dejo por si despues quiero meterle "asiento VIP" u otras
// variantes con precio distinto.
public class Asiento {

    private String codigo;       // "A1", "B4"...
    private String tipoAsiento;  // Normal / VIP
    private boolean ocupado;

    public Asiento() {
        this.codigo = "A1";
        this.tipoAsiento = "Normal";
        this.ocupado = false;
    }

    public Asiento(String codigo, String tipoAsiento) {
        this.codigo = codigo;
        this.tipoAsiento = tipoAsiento;
        this.ocupado = false;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getTipoAsiento() { return tipoAsiento; }
    public void setTipoAsiento(String tipoAsiento) { this.tipoAsiento = tipoAsiento; }

    public boolean isOcupado() { return ocupado; }
    public void setOcupado(boolean ocupado) { this.ocupado = ocupado; }

    @Override
    public String toString() {
        String estado = ocupado ? "Ocupado" : "Libre";
        return codigo + " (" + tipoAsiento + ") - " + estado;
    }
}
