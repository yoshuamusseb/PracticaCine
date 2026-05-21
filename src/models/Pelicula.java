package models;

// Representa una pelicula del cine.
// No hereda de nada porque no tiene sentido relacionarla con Persona.
public class Pelicula {

    private int idPelicula;
    private String titulo;
    private String sinopsis;
    private int duracion;         // en minutos
    private String idioma;        // Doblada / Subtitulada
    private String genero;
    private String clasificacion; // G / PG / PG-13 / R
    private String director;
    private boolean activa;       // true = en cartelera

    public Pelicula() {
        this.idPelicula = 0;
        this.titulo = "Sin titulo";
        this.sinopsis = "";
        this.duracion = 0;
        this.idioma = "Subtitulada";
        this.genero = "General";
        this.clasificacion = "G";
        this.director = "Desconocido";
        this.activa = true;
    }

    public Pelicula(int idPelicula, String titulo, String sinopsis, int duracion,
                    String idioma, String genero, String clasificacion, String director) {
        this.idPelicula = idPelicula;
        this.titulo = titulo;
        this.sinopsis = sinopsis;
        this.duracion = duracion;
        this.idioma = idioma;
        this.genero = genero;
        this.clasificacion = clasificacion;
        this.director = director;
        this.activa = true; // arranca activa por defecto
    }

    public int getIdPelicula() { return idPelicula; }
    public void setIdPelicula(int idPelicula) { this.idPelicula = idPelicula; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getSinopsis() { return sinopsis; }
    public void setSinopsis(String sinopsis) { this.sinopsis = sinopsis; }

    public int getDuracion() { return duracion; }
    public void setDuracion(int duracion) { this.duracion = duracion; }

    public String getIdioma() { return idioma; }
    public void setIdioma(String idioma) { this.idioma = idioma; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public String getClasificacion() { return clasificacion; }
    public void setClasificacion(String clasificacion) { this.clasificacion = clasificacion; }

    public String getDirector() { return director; }
    public void setDirector(String director) { this.director = director; }

    // por convencion, getters de booleanos usan "is" en lugar de "get"
    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }

    @Override
    public String toString() {
        // operador ternario: si activa = true -> "En cartelera", si no -> "Fuera"
        String estado = activa ? "En cartelera" : "Fuera de cartelera";
        return "ID: " + idPelicula + " | " + titulo + " | " + genero
                + " | " + clasificacion + " | " + duracion + " min | " + estado;
    }
}
