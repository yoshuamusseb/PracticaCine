// Main: el punto de entrada del programa.
// Carga los servicios, muestra el menu principal y arma los menus de consola
// segun el rol del usuario. Tambien puede abrir la GUI.

import models.Administrador;
import models.Boleto;
import models.Cajero;
import models.Cliente;
import models.Funcion;
import models.Pelicula;
import models.Persona;
import models.Sala;
import services.CarteleraService;
import services.ClienteService;
import services.FuncionService;
import services.LoginService;
import services.ReporteService;
import services.SalaService;
import services.VentaService;
import utils.CineException;
import utils.Validador;

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {

    // servicios globales, los marco static asi los puedo usar desde cualquier
    // metodo del Main sin tener que ir pasandolos como parametro
    static LoginService loginService;
    static CarteleraService carteleraService;
    static SalaService salaService;
    static FuncionService funcionService;
    static VentaService ventaService;
    static ReporteService reporteService;
    static ClienteService clienteService;

    // un solo Scanner para leer del teclado
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        // OJO con el orden: algunos servicios dependen de otros.
        // - FuncionService necesita CarteleraService (para la duracion de pelis)
        // - VentaService necesita FuncionService y SalaService
        // - ReporteService necesita los tres anteriores
        loginService = new LoginService();
        carteleraService = new CarteleraService();
        salaService = new SalaService();
        funcionService = new FuncionService(carteleraService);
        ventaService = new VentaService(funcionService, salaService);
        reporteService = new ReporteService(ventaService, funcionService, carteleraService);
        clienteService = new ClienteService();

        // loop del menu principal hasta que el usuario escoja salir
        boolean salir = false;
        while (!salir) {
            limpiarPantalla();
            System.out.println("============================");
            System.out.println("  CINE UNIROMANA - SISTEMA");
            System.out.println("============================");
            System.out.println("Hola, Bienvenid@");
            System.out.println();
            System.out.println("1- Iniciar Sesion");
            System.out.println("2- Abrir Interfaz Grafica");
            System.out.println("0- Salir");
            System.out.print("Opcion: ");

            int op = leerEntero();

            switch (op) {
                case 1:
                    iniciarSesion();
                    break;
                case 2:
                    abrirInterfazGrafica();
                    break;
                case 0:
                    salir = true;
                    System.out.println("Gracias por usar el sistema.");
                    break;
                default:
                    System.out.println("Opcion invalida.");
                    pausar();
            }
        }
    }

    // pide credenciales, valida y abre el menu segun el rol
    // (uso instanceof para saber si es admin o cajero -> polimorfismo)
    static void iniciarSesion() {
        limpiarPantalla();
        System.out.println("==== INICIAR SESION ====");
        System.out.print("Usuario: ");
        String usuario = sc.nextLine();
        System.out.print("Contrasena: ");
        String contra = sc.nextLine();

        try {
            Persona p = loginService.iniciarSesion(usuario, contra);
            System.out.println("\nBienvenid@ " + p.getNombre() + " (" + p.getRol() + ")");
            pausar();

            if (p instanceof Administrador) {
                menuAdmin();
            } else if (p instanceof Cajero) {
                menuCajero();
            }
        } catch (CineException e) {
            System.out.println("Error: " + e.getMessage());
            pausar();
        }
    }

    // admin ve los 6 modulos completos
    static void menuAdmin() {
        boolean salir = false;
        while (!salir) {
            limpiarPantalla();
            System.out.println("==== MENU ADMINISTRADOR ====");
            System.out.println("1- Gestionar Cartelera");
            System.out.println("2- Gestionar Salas");
            System.out.println("3- Gestionar Funciones");
            System.out.println("4- Vender Boletos");
            System.out.println("5- Reportes");
            System.out.println("6- Gestionar Clientes");
            System.out.println("0- Cerrar Sesion");
            System.out.print("Opcion: ");

            int op = leerEntero();

            switch (op) {
                case 1: menuCartelera(true); break; // true = es admin
                case 2: menuSalas(); break;
                case 3: menuFunciones(); break;
                case 4: menuVentas(); break;
                case 5: menuReportes(); break;
                case 6: menuClientes(); break;
                case 0: salir = true; break;
                default:
                    System.out.println("Opcion invalida.");
                    pausar();
            }
        }
    }

    // cajero solo ve consultar cartelera, ver funciones y vender
    static void menuCajero() {
        boolean salir = false;
        while (!salir) {
            limpiarPantalla();
            System.out.println("==== MENU CAJERO ====");
            System.out.println("1- Consultar Cartelera");
            System.out.println("2- Ver Funciones");
            System.out.println("3- Vender Boletos");
            System.out.println("0- Cerrar Sesion");
            System.out.print("Opcion: ");

            int op = leerEntero();

            switch (op) {
                case 1: menuCartelera(false); break; // false = no es admin
                case 2: listarFunciones(); pausar(); break;
                case 3: menuVentas(); break;
                case 0: salir = true; break;
                default:
                    System.out.println("Opcion invalida.");
                    pausar();
            }
        }
    }

    // el parametro esAdmin controla que opciones se muestran
    static void menuCartelera(boolean esAdmin) {
        boolean salir = false;
        while (!salir) {
            limpiarPantalla();
            System.out.println("==== CARTELERA ====");
            System.out.println("1- Listar peliculas");
            System.out.println("2- Buscar pelicula por ID");
            System.out.println("3- Buscar por titulo");
            if (esAdmin) {
                System.out.println("4- Agregar pelicula");
                System.out.println("5- Actualizar pelicula");
                System.out.println("6- Eliminar pelicula");
                System.out.println("7- Activar/Desactivar pelicula");
            }
            System.out.println("0- Volver");
            System.out.print("Opcion: ");

            int op = leerEntero();

            try {
                switch (op) {
                    case 1: listarPeliculas(); pausar(); break;
                    case 2: buscarPeliculaPorId(); pausar(); break;
                    case 3: buscarPeliculaPorTitulo(); pausar(); break;
                    case 4:
                        if (esAdmin) { agregarPelicula(); pausar(); }
                        else opcionInvalida();
                        break;
                    case 5:
                        if (esAdmin) { actualizarPelicula(); pausar(); }
                        else opcionInvalida();
                        break;
                    case 6:
                        if (esAdmin) { eliminarPelicula(); pausar(); }
                        else opcionInvalida();
                        break;
                    case 7:
                        if (esAdmin) { cambiarEstadoPelicula(); pausar(); }
                        else opcionInvalida();
                        break;
                    case 0: salir = true; break;
                    default: opcionInvalida();
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                pausar();
            }
        }
    }

    static void listarPeliculas() {
        ArrayList<Pelicula> lista = carteleraService.listarTodas();
        System.out.println("\n== Cartelera completa ==");
        if (lista.isEmpty()) {
            System.out.println("No hay peliculas registradas.");
            return;
        }
        for (Pelicula p : lista) {
            System.out.println(p);
        }
    }

    static void buscarPeliculaPorId() throws CineException {
        System.out.print("Ingrese el ID: ");
        int id = leerEntero();
        Pelicula p = carteleraService.buscarPorId(id);
        System.out.println("\n" + p);
        System.out.println("Sinopsis: " + p.getSinopsis());
        System.out.println("Director: " + p.getDirector());
    }

    static void buscarPeliculaPorTitulo() {
        System.out.print("Ingrese parte del titulo: ");
        String titulo = sc.nextLine();
        ArrayList<Pelicula> resultados = carteleraService.buscarPorTitulo(titulo);
        if (resultados.isEmpty()) {
            System.out.println("No se encontraron peliculas.");
            return;
        }
        for (Pelicula p : resultados) {
            System.out.println(p);
        }
    }

    static void agregarPelicula() throws CineException {
        System.out.print("ID: ");
        int id = leerEntero();
        System.out.print("Titulo: ");
        String titulo = sc.nextLine();
        System.out.print("Sinopsis: ");
        String sinopsis = sc.nextLine();
        System.out.print("Duracion (min): ");
        int duracion = leerEntero();
        System.out.print("Idioma (Doblada/Subtitulada): ");
        String idioma = sc.nextLine();
        System.out.print("Genero: ");
        String genero = sc.nextLine();
        System.out.print("Clasificacion (G/PG/PG-13/R): ");
        String clasificacion = sc.nextLine();
        System.out.print("Director: ");
        String director = sc.nextLine();

        if (!Validador.textoValido(titulo)) throw new CineException("El titulo no puede estar vacio.");
        if (!Validador.numeroPositivo(duracion)) throw new CineException("La duracion debe ser positiva.");

        Pelicula nueva = new Pelicula(id, titulo, sinopsis, duracion, idioma, genero, clasificacion, director);
        carteleraService.agregarPelicula(nueva);
        System.out.println("Pelicula agregada correctamente.");
    }

    // si dejo el campo en blanco, mantengo el valor anterior
    static void actualizarPelicula() throws CineException {
        System.out.print("ID de la pelicula a actualizar: ");
        int id = leerEntero();
        Pelicula p = carteleraService.buscarPorId(id);
        System.out.println("Datos actuales: " + p);

        System.out.print("Nuevo titulo (enter para mantener): ");
        String titulo = sc.nextLine();
        if (Validador.textoValido(titulo)) p.setTitulo(titulo);

        System.out.print("Nueva sinopsis (enter para mantener): ");
        String sinopsis = sc.nextLine();
        if (Validador.textoValido(sinopsis)) p.setSinopsis(sinopsis);

        System.out.print("Nueva duracion (0 para mantener): ");
        int duracion = leerEntero();
        if (duracion > 0) p.setDuracion(duracion);

        carteleraService.actualizarPelicula(p);
        System.out.println("Pelicula actualizada.");
    }

    static void eliminarPelicula() throws CineException {
        System.out.print("ID a eliminar: ");
        int id = leerEntero();
        carteleraService.eliminarPelicula(id);
        System.out.println("Pelicula eliminada.");
    }

    static void cambiarEstadoPelicula() throws CineException {
        System.out.print("ID: ");
        int id = leerEntero();
        System.out.print("Activar? (s/n): ");
        String resp = sc.nextLine();
        boolean activa = resp.equalsIgnoreCase("s");
        carteleraService.cambiarEstado(id, activa);
        System.out.println("Estado cambiado.");
    }

    static void menuSalas() {
        boolean salir = false;
        while (!salir) {
            limpiarPantalla();
            System.out.println("==== SALAS ====");
            System.out.println("1- Listar salas");
            System.out.println("2- Agregar sala");
            System.out.println("3- Actualizar sala");
            System.out.println("4- Eliminar sala");
            System.out.println("0- Volver");
            System.out.print("Opcion: ");

            int op = leerEntero();

            try {
                switch (op) {
                    case 1: listarSalas(); pausar(); break;
                    case 2: agregarSala(); pausar(); break;
                    case 3: actualizarSala(); pausar(); break;
                    case 4: eliminarSala(); pausar(); break;
                    case 0: salir = true; break;
                    default: opcionInvalida();
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                pausar();
            }
        }
    }

    static void listarSalas() {
        ArrayList<Sala> lista = salaService.listarTodas();
        System.out.println("\n== Salas ==");
        if (lista.isEmpty()) {
            System.out.println("No hay salas.");
            return;
        }
        for (Sala s : lista) {
            System.out.println(s);
        }
    }

    static void agregarSala() throws CineException {
        System.out.print("ID: ");
        int id = leerEntero();
        System.out.print("Nombre: ");
        String nombre = sc.nextLine();
        System.out.print("Filas: ");
        int filas = leerEntero();
        System.out.print("Columnas: ");
        int columnas = leerEntero();
        System.out.print("Tipo (2D/3D/Dolby): ");
        String tipo = sc.nextLine();

        if (!Validador.numeroPositivo(filas)) throw new CineException("Filas debe ser positivo.");
        if (!Validador.numeroPositivo(columnas)) throw new CineException("Columnas debe ser positivo.");

        Sala s = new Sala(id, nombre, filas, columnas, tipo);
        salaService.agregarSala(s);
        System.out.println("Sala agregada.");
    }

    static void actualizarSala() throws CineException {
        System.out.print("ID de la sala: ");
        int id = leerEntero();
        Sala s = salaService.buscarPorId(id);
        System.out.println("Actual: " + s);

        System.out.print("Nuevo nombre (enter para mantener): ");
        String nombre = sc.nextLine();
        if (Validador.textoValido(nombre)) s.setNombre(nombre);

        System.out.print("Nuevo tipo (enter para mantener): ");
        String tipo = sc.nextLine();
        if (Validador.textoValido(tipo)) s.setTipo(tipo);

        salaService.actualizarSala(s);
        System.out.println("Sala actualizada.");
    }

    static void eliminarSala() throws CineException {
        System.out.print("ID a eliminar: ");
        int id = leerEntero();
        salaService.eliminarSala(id);
        System.out.println("Sala eliminada.");
    }

    static void menuFunciones() {
        boolean salir = false;
        while (!salir) {
            limpiarPantalla();
            System.out.println("==== FUNCIONES ====");
            System.out.println("1- Listar funciones");
            System.out.println("2- Agregar funcion");
            System.out.println("3- Eliminar funcion");
            System.out.println("0- Volver");
            System.out.print("Opcion: ");

            int op = leerEntero();

            try {
                switch (op) {
                    case 1: listarFunciones(); pausar(); break;
                    case 2: agregarFuncion(); pausar(); break;
                    case 3: eliminarFuncion(); pausar(); break;
                    case 0: salir = true; break;
                    default: opcionInvalida();
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                pausar();
            }
        }
    }

    // al listar, muestro tambien el titulo de la pelicula y el nombre de la sala
    // (mas legible que mostrar puros IDs)
    static void listarFunciones() {
        ArrayList<Funcion> lista = funcionService.listarTodas();
        System.out.println("\n== Funciones programadas ==");
        if (lista.isEmpty()) {
            System.out.println("No hay funciones programadas.");
            return;
        }
        for (Funcion f : lista) {
            try {
                Pelicula pel = carteleraService.buscarPorId(f.getIdPelicula());
                Sala s = salaService.buscarPorId(f.getIdSala());
                System.out.println(f + " | Pelicula: " + pel.getTitulo() + " | Sala: " + s.getNombre());
            } catch (CineException e) {
                // si la pelicula o sala fueron borradas, muestro la funcion pelada
                System.out.println(f);
            }
        }
    }

    static void agregarFuncion() throws CineException {
        System.out.print("ID funcion: ");
        int id = leerEntero();
        System.out.print("ID pelicula: ");
        int idPel = leerEntero();
        System.out.print("ID sala: ");
        int idSala = leerEntero();
        System.out.print("Fecha (dd/MM/yyyy): ");
        String fecha = sc.nextLine();
        System.out.print("Hora (HH:mm): ");
        String hora = sc.nextLine();

        if (!Validador.fechaValida(fecha)) throw new CineException("Fecha invalida.");
        if (!Validador.horaValida(hora)) throw new CineException("Hora invalida.");

        // si no existen, buscarPorId lanza excepcion y no avanzo
        carteleraService.buscarPorId(idPel);
        salaService.buscarPorId(idSala);

        Funcion nueva = new Funcion(id, idPel, idSala, fecha, hora);
        // adentro del service se valida el traslape de horarios
        funcionService.agregarFuncion(nueva);
        System.out.println("Funcion agregada.");
    }

    static void eliminarFuncion() throws CineException {
        System.out.print("ID funcion: ");
        int id = leerEntero();
        funcionService.eliminarFuncion(id);
        System.out.println("Funcion eliminada.");
    }

    static void menuVentas() {
        boolean salir = false;
        while (!salir) {
            limpiarPantalla();
            System.out.println("==== VENTAS ====");
            System.out.println("1- Ver cartelera con horarios");
            System.out.println("2- Ver mapa de asientos");
            System.out.println("3- Vender boleto");
            System.out.println("0- Volver");
            System.out.print("Opcion: ");

            int op = leerEntero();

            try {
                switch (op) {
                    case 1: verCarteleraConHorarios(); pausar(); break;
                    case 2: verMapaAsientos(); pausar(); break;
                    case 3: venderBoleto(); pausar(); break;
                    case 0: salir = true; break;
                    default: opcionInvalida();
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                pausar();
            }
        }
    }

    // muestra cada pelicula activa con todas sus funciones programadas
    static void verCarteleraConHorarios() {
        ArrayList<Pelicula> peliculas = carteleraService.listarEnCartelera();
        System.out.println("\n=== Cartelera con horarios ===");
        for (Pelicula p : peliculas) {
            System.out.println("\n" + p);
            ArrayList<Funcion> funcs = funcionService.listarPorPelicula(p.getIdPelicula());
            if (funcs.isEmpty()) {
                System.out.println("  (Sin funciones programadas)");
            } else {
                for (Funcion f : funcs) {
                    System.out.println("  -> Funcion " + f.getIdFuncion() + " - " + f.getFecha()
                            + " " + f.getHora() + " - Sala " + f.getIdSala());
                }
            }
        }
    }

    static void verMapaAsientos() throws CineException {
        System.out.print("ID de la funcion: ");
        int id = leerEntero();
        String mapa = ventaService.mapaAsientos(id);
        System.out.println(mapa);
    }

    // venta desde consola: muestro el mapa para que el cajero vea que asientos
    // hay libres y le pido cual escoge
    static void venderBoleto() throws CineException {
        System.out.print("ID de la funcion: ");
        int idFuncion = leerEntero();

        System.out.println(ventaService.mapaAsientos(idFuncion));

        System.out.print("Codigo del asiento (ej: A1): ");
        String asiento = sc.nextLine();

        System.out.println("Categorias: Nino / Adulto / Mayor");
        System.out.print("Categoria: ");
        String categoria = sc.nextLine();

        System.out.print("Nombre del cliente: ");
        String nombre = sc.nextLine();

        Boleto b = ventaService.venderBoleto(idFuncion, asiento, categoria, nombre);
        System.out.println("\nBoleto vendido exitosamente!");
        System.out.println(ventaService.generarTicket(b));
    }

    static void menuReportes() {
        boolean salir = false;
        while (!salir) {
            limpiarPantalla();
            System.out.println("==== REPORTES ====");
            System.out.println("1- Reporte general");
            System.out.println("2- Estadisticas por pelicula");
            System.out.println("0- Volver");
            System.out.print("Opcion: ");

            int op = leerEntero();

            switch (op) {
                case 1:
                    System.out.println(reporteService.reporteGeneral());
                    pausar();
                    break;
                case 2:
                    System.out.println(reporteService.estadisticasPorPelicula());
                    pausar();
                    break;
                case 0: salir = true; break;
                default: opcionInvalida();
            }
        }
    }

    static void menuClientes() {
        boolean salir = false;
        while (!salir) {
            limpiarPantalla();
            System.out.println("==== CLIENTES ====");
            System.out.println("1- Listar clientes");
            System.out.println("2- Buscar cliente por ID");
            System.out.println("3- Buscar cliente por nombre");
            System.out.println("4- Agregar cliente");
            System.out.println("5- Eliminar cliente");
            System.out.println("0- Volver");
            System.out.print("Opcion: ");

            int op = leerEntero();

            try {
                switch (op) {
                    case 1: listarClientes(); pausar(); break;
                    case 2: buscarClientePorId(); pausar(); break;
                    case 3: buscarClientePorNombre(); pausar(); break;
                    case 4: agregarCliente(); pausar(); break;
                    case 5: eliminarCliente(); pausar(); break;
                    case 0: salir = true; break;
                    default: opcionInvalida();
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                pausar();
            }
        }
    }

    static void listarClientes() {
        ArrayList<Cliente> lista = clienteService.listarTodos();
        System.out.println("\n== Clientes registrados ==");
        if (lista.isEmpty()) {
            System.out.println("No hay clientes.");
            return;
        }
        for (Cliente c : lista) {
            System.out.println(c);
        }
    }

    static void buscarClientePorId() throws CineException {
        System.out.print("Ingrese el ID: ");
        int id = leerEntero();
        Cliente c = clienteService.buscarPorId(id);
        System.out.println("\n" + c);
    }

    static void buscarClientePorNombre() {
        System.out.print("Parte del nombre: ");
        String nombre = sc.nextLine();
        ArrayList<Cliente> resultados = clienteService.buscarPorNombre(nombre);
        if (resultados.isEmpty()) {
            System.out.println("No se encontraron clientes.");
            return;
        }
        for (Cliente c : resultados) {
            System.out.println(c);
        }
    }

    static void agregarCliente() throws CineException {
        System.out.print("Nombre: ");
        String nombre = sc.nextLine();
        System.out.print("Telefono: ");
        String telefono = sc.nextLine();
        System.out.print("Email: ");
        String email = sc.nextLine();
        System.out.print("Edad: ");
        int edad = leerEntero();

        if (!Validador.textoValido(nombre)) throw new CineException("El nombre no puede estar vacio.");
        if (edad < 0 || edad > 120) throw new CineException("Edad invalida.");

        // ID automatico
        int nuevoId = clienteService.siguienteId();
        Cliente nuevo = new Cliente(nuevoId, nombre, telefono, email, edad);
        clienteService.agregarCliente(nuevo);
        System.out.println("Cliente agregado con ID " + nuevoId);
    }

    static void eliminarCliente() throws CineException {
        System.out.print("ID a eliminar: ");
        int id = leerEntero();
        clienteService.eliminarCliente(id);
        System.out.println("Cliente eliminado.");
    }

    // abre la GUI. A partir de aqui se maneja todo desde Swing.
    // El menu de consola queda esperando por si el usuario cierra la GUI.
    static void abrirInterfazGrafica() {
        try {
            gui.VentanaLogin v = new gui.VentanaLogin(loginService, carteleraService,
                    salaService, funcionService, ventaService, reporteService, clienteService);
            v.setVisible(true);
        } catch (Exception e) {
            System.out.println("Error abriendo la interfaz: " + e.getMessage());
            pausar();
        }
    }

    // lee un entero del teclado de forma segura
    // si el usuario escribe algo que no es numero, devuelve -1 (opcion invalida)
    static int leerEntero() {
        try {
            int n = sc.nextInt();
            sc.nextLine(); // limpio el salto de linea que queda en el buffer
            return n;
        } catch (InputMismatchException e) {
            sc.nextLine();
            return -1;
        }
    }

    static void pausar() {
        System.out.println("\nPresiona ENTER para continuar...");
        sc.nextLine();
    }

    // codigos ANSI para limpiar la pantalla
    static void limpiarPantalla() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    static void opcionInvalida() {
        System.out.println("Opcion invalida.");
        pausar();
    }
}
