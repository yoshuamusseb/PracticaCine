package utils;

// Metodos utilitarios para validar entradas del usuario.
// Todos son static asi los puedo llamar como Validador.textoValido(...)
// sin tener que crear un objeto Validador.
public class Validador {

    // true si el texto no es null ni esta vacio (ni solo espacios)
    public static boolean textoValido(String texto) {
        if (texto == null) return false;
        if (texto.trim().equals("")) return false;
        return true;
    }

    public static boolean numeroPositivo(int num) {
        return num > 0;
    }

    // chequea que num este entre min y max (inclusive)
    public static boolean enRango(int num, int min, int max) {
        if (num < min) return false;
        if (num > max) return false;
        return true;
    }

    // valida que la fecha sea "dd/MM/yyyy" con valores razonables
    public static boolean fechaValida(String fecha) {
        if (!textoValido(fecha)) return false;
        String[] partes = fecha.split("/");
        if (partes.length != 3) return false;
        try {
            int dia = Integer.parseInt(partes[0]);
            int mes = Integer.parseInt(partes[1]);
            int anio = Integer.parseInt(partes[2]);
            if (!enRango(dia, 1, 31)) return false;
            if (!enRango(mes, 1, 12)) return false;
            if (!enRango(anio, 2025, 2030)) return false;
            return true;
        } catch (NumberFormatException e) {
            // si alguna parte no es numero (ej: "abc")
            return false;
        }
    }

    // hora en formato 24h "HH:mm"
    public static boolean horaValida(String hora) {
        if (!textoValido(hora)) return false;
        String[] partes = hora.split(":");
        if (partes.length != 2) return false;
        try {
            int h = Integer.parseInt(partes[0]);
            int m = Integer.parseInt(partes[1]);
            if (!enRango(h, 0, 23)) return false;
            if (!enRango(m, 0, 59)) return false;
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
