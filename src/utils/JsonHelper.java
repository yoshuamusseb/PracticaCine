package utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import models.Boleto;
import models.Cliente;
import models.Funcion;
import models.Pelicula;
import models.Sala;

import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.util.ArrayList;

// Maneja la lectura/escritura de los archivos JSON donde se guarda todo.
// Uso Gson (libreria de Google) que convierte automaticamente entre
// objetos Java y JSON con una sola linea, asi me ahorro escribir el parser.
//
// El patron se repite para cada entidad: hay un metodo cargarX() que lee
// el archivo y devuelve la lista, y un guardarX() que recibe la lista y
// la escribe en el archivo.
public class JsonHelper {

    // rutas relativas a la carpeta del proyecto
    private static final String RUTA_PELICULAS = "data/peliculas.json";
    private static final String RUTA_SALAS = "data/salas.json";
    private static final String RUTA_FUNCIONES = "data/funciones.json";
    private static final String RUTA_BOLETOS = "data/boletos.json";
    private static final String RUTA_USUARIOS = "data/usuarios.json";
    private static final String RUTA_CLIENTES = "data/clientes.json";

    // un solo objeto Gson reutilizado en todos los metodos.
    // setPrettyPrinting() = JSON con indentacion (mas legible al abrirlo)
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    // ----- PELICULAS -----

    public static ArrayList<Pelicula> cargarPeliculas() {
        try {
            FileReader lector = new FileReader(RUTA_PELICULAS);
            // TypeToken es un truco para decirle a Gson el tipo exacto de la lista
            // (sin esto, Java "olvida" el tipo en runtime por como funcionan los generics)
            Type tipo = new TypeToken<ArrayList<Pelicula>>(){}.getType();
            ArrayList<Pelicula> lista = gson.fromJson(lector, tipo);
            lector.close();
            if (lista == null) return new ArrayList<>();
            return lista;
        } catch (Exception e) {
            // si el archivo no existe o no se puede leer, empiezo con lista vacia
            System.out.println("Aviso: no se pudo cargar peliculas.json, se inicia vacio.");
            return new ArrayList<>();
        }
    }

    public static void guardarPeliculas(ArrayList<Pelicula> lista) {
        try {
            FileWriter escritor = new FileWriter(RUTA_PELICULAS);
            gson.toJson(lista, escritor);
            escritor.close();
        } catch (Exception e) {
            System.out.println("Error guardando peliculas: " + e.getMessage());
        }
    }

    // ----- SALAS -----

    public static ArrayList<Sala> cargarSalas() {
        try {
            FileReader lector = new FileReader(RUTA_SALAS);
            Type tipo = new TypeToken<ArrayList<Sala>>(){}.getType();
            ArrayList<Sala> lista = gson.fromJson(lector, tipo);
            lector.close();
            if (lista == null) return new ArrayList<>();
            return lista;
        } catch (Exception e) {
            System.out.println("Aviso: no se pudo cargar salas.json, se inicia vacio.");
            return new ArrayList<>();
        }
    }

    public static void guardarSalas(ArrayList<Sala> lista) {
        try {
            FileWriter escritor = new FileWriter(RUTA_SALAS);
            gson.toJson(lista, escritor);
            escritor.close();
        } catch (Exception e) {
            System.out.println("Error guardando salas: " + e.getMessage());
        }
    }

    // ----- FUNCIONES -----

    public static ArrayList<Funcion> cargarFunciones() {
        try {
            FileReader lector = new FileReader(RUTA_FUNCIONES);
            Type tipo = new TypeToken<ArrayList<Funcion>>(){}.getType();
            ArrayList<Funcion> lista = gson.fromJson(lector, tipo);
            lector.close();
            if (lista == null) return new ArrayList<>();
            return lista;
        } catch (Exception e) {
            System.out.println("Aviso: no se pudo cargar funciones.json, se inicia vacio.");
            return new ArrayList<>();
        }
    }

    public static void guardarFunciones(ArrayList<Funcion> lista) {
        try {
            FileWriter escritor = new FileWriter(RUTA_FUNCIONES);
            gson.toJson(lista, escritor);
            escritor.close();
        } catch (Exception e) {
            System.out.println("Error guardando funciones: " + e.getMessage());
        }
    }

    // ----- BOLETOS -----

    public static ArrayList<Boleto> cargarBoletos() {
        try {
            FileReader lector = new FileReader(RUTA_BOLETOS);
            Type tipo = new TypeToken<ArrayList<Boleto>>(){}.getType();
            ArrayList<Boleto> lista = gson.fromJson(lector, tipo);
            lector.close();
            if (lista == null) return new ArrayList<>();
            return lista;
        } catch (Exception e) {
            System.out.println("Aviso: no se pudo cargar boletos.json, se inicia vacio.");
            return new ArrayList<>();
        }
    }

    public static void guardarBoletos(ArrayList<Boleto> lista) {
        try {
            FileWriter escritor = new FileWriter(RUTA_BOLETOS);
            gson.toJson(lista, escritor);
            escritor.close();
        } catch (Exception e) {
            System.out.println("Error guardando boletos: " + e.getMessage());
        }
    }

    // ----- USUARIOS -----
    // este es distinto: en lugar de una lista plana, el JSON tiene un objeto
    // con dos listas adentro (administradores y cajeros), por eso uso
    // UsuariosData.class directamente, no TypeToken.
    public static UsuariosData cargarUsuarios() {
        try {
            FileReader lector = new FileReader(RUTA_USUARIOS);
            UsuariosData datos = gson.fromJson(lector, UsuariosData.class);
            lector.close();
            // me aseguro de que las listas no queden null
            if (datos == null) return new UsuariosData();
            if (datos.administradores == null) datos.administradores = new ArrayList<>();
            if (datos.cajeros == null) datos.cajeros = new ArrayList<>();
            return datos;
        } catch (Exception e) {
            System.out.println("Aviso: no se pudo cargar usuarios.json, se inicia vacio.");
            return new UsuariosData();
        }
    }

    public static void guardarUsuarios(UsuariosData datos) {
        try {
            FileWriter escritor = new FileWriter(RUTA_USUARIOS);
            gson.toJson(datos, escritor);
            escritor.close();
        } catch (Exception e) {
            System.out.println("Error guardando usuarios: " + e.getMessage());
        }
    }

    // ----- CLIENTES -----

    public static ArrayList<Cliente> cargarClientes() {
        try {
            FileReader lector = new FileReader(RUTA_CLIENTES);
            Type tipo = new TypeToken<ArrayList<Cliente>>(){}.getType();
            ArrayList<Cliente> lista = gson.fromJson(lector, tipo);
            lector.close();
            if (lista == null) return new ArrayList<>();
            return lista;
        } catch (Exception e) {
            System.out.println("Aviso: no se pudo cargar clientes.json, se inicia vacio.");
            return new ArrayList<>();
        }
    }

    public static void guardarClientes(ArrayList<Cliente> lista) {
        try {
            FileWriter escritor = new FileWriter(RUTA_CLIENTES);
            gson.toJson(lista, escritor);
            escritor.close();
        } catch (Exception e) {
            System.out.println("Error guardando clientes: " + e.getMessage());
        }
    }
}
