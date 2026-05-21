package models;

// Ticket que se le entrega al cliente al comprar.
// Se guarda en boletos.json para tener historial de ventas.
public class Boleto {

    private int idBoleto;
    private int idFuncion;
    private int idCliente;   // 0 si el cliente no esta registrado
    private String asiento;  // "A1", "B4"...
    private String categoria; // Nino / Adulto / Mayor
    private double precio;
    private String fechaVenta;
    private String nombreCliente; // guardo el nombre aparte por si despues borran el cliente

    public Boleto() {
        this.idBoleto = 0;
        this.idFuncion = 0;
        this.idCliente = 0;
        this.asiento = "";
        this.categoria = "Adulto";
        this.precio = 0.0;
        this.fechaVenta = "";
        this.nombreCliente = "Cliente";
    }

    // constructor para cuando el cliente NO esta registrado
    public Boleto(int idBoleto, int idFuncion, String asiento, String categoria,
                  double precio, String fechaVenta, String nombreCliente) {
        this.idBoleto = idBoleto;
        this.idFuncion = idFuncion;
        this.idCliente = 0;
        this.asiento = asiento;
        this.categoria = categoria;
        this.precio = precio;
        this.fechaVenta = fechaVenta;
        this.nombreCliente = nombreCliente;
    }

    // sobrecarga: misma idea pero recibe ademas el idCliente
    // (se usa cuando el cajero selecciono un cliente registrado del combo)
    public Boleto(int idBoleto, int idFuncion, int idCliente, String asiento, String categoria,
                  double precio, String fechaVenta, String nombreCliente) {
        this.idBoleto = idBoleto;
        this.idFuncion = idFuncion;
        this.idCliente = idCliente;
        this.asiento = asiento;
        this.categoria = categoria;
        this.precio = precio;
        this.fechaVenta = fechaVenta;
        this.nombreCliente = nombreCliente;
    }

    public int getIdBoleto() { return idBoleto; }
    public void setIdBoleto(int idBoleto) { this.idBoleto = idBoleto; }

    public int getIdFuncion() { return idFuncion; }
    public void setIdFuncion(int idFuncion) { this.idFuncion = idFuncion; }

    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }

    public String getAsiento() { return asiento; }
    public void setAsiento(String asiento) { this.asiento = asiento; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public String getFechaVenta() { return fechaVenta; }
    public void setFechaVenta(String fechaVenta) { this.fechaVenta = fechaVenta; }

    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }

    @Override
    public String toString() {
        return "Boleto #" + idBoleto + " | Funcion: " + idFuncion + " | Asiento: " + asiento
                + " | " + categoria + " | $" + precio + " | " + fechaVenta + " | " + nombreCliente;
    }
}
