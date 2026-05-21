# Sistema de Gestión de Cine (Cine Uniromana)

Este proyecto es una aplicación de escritorio desarrollada en **Java** utilizando **Swing** para la interfaz gráfica y persistencia local basada en archivos **JSON**. Permite administrar de manera completa la cartelera de películas, las salas de proyección, las funciones de cine, la venta de boletos con selección de asientos físicos en tiempo real, el registro de clientes y la obtención de reportes y estadísticas financieras.

La aplicación ofrece dos modalidades de ejecución: interactiva mediante **Consola de Comandos (CLI)** o mediante **Interfaz Gráfica de Usuario (GUI)**.

---

## 🚀 Características Principales

El sistema opera bajo un esquema de control de acceso basado en roles:

### 👤 Rol: Administrador
Tiene acceso sin restricciones a todos los módulos del sistema:
*   **Gestión de Cartelera:** Registrar, modificar, activar/desactivar y eliminar películas.
*   **Gestión de Salas:** Crear y configurar salas definiendo sus dimensiones (filas y columnas) y tipo (2D, 3D, Dolby).
*   **Gestión de Funciones:** Programar proyecciones asociando una película, una sala, fecha y hora. Incluye validación inteligente contra traslapes de horarios en la misma sala.
*   **Venta de Boletos:** Vender boletos y seleccionar asientos interactivos en un mapa de la sala.
*   **Reportes Financieros:** Ver el reporte general de ingresos y estadísticas detalladas de ventas por película.
*   **Gestión de Clientes:** Registrar, buscar y administrar clientes del cine.

### 👤 Rol: Cajero
Cuenta con acceso limitado enfocado en la atención al cliente y boletería:
*   **Consulta de Cartelera:** Listar y buscar películas en cartelera.
*   **Consulta de Funciones:** Ver las funciones programadas y sus detalles.
*   **Venta de Boletos:** Vender entradas seleccionando asientos del mapa virtual, asignando categorías de precio (Niño, Adulto, Mayor) e imprimiendo el ticket correspondiente.

---

## 🛠️ Stack Tecnológico

*   **Lenguaje:** Java (JDK 8 o superior).
*   **Interfaz Gráfica (GUI):** Java Swing & AWT.
*   **Persistencia de Datos:** Archivos JSON locales cargados dinámicamente.
*   **Librerías Externas:** Google Gson 2.10.1 (incluida en el directorio `libs/`).

---

## 📁 Estructura del Proyecto

El código fuente está estructurado de la siguiente forma:

```text
├── data/                    # Base de datos local en formato JSON
│   ├── usuarios.json
│   ├── peliculas.json
│   ├── salas.json
│   ├── funciones.json
│   ├── boletos.json
│   └── clientes.json
├── libs/                    # Librerías externas requeridas
│   └── gson-2.10.1.jar      # Parser JSON
├── src/                     # Código fuente Java
│   ├── gui/                 # Vistas y paneles en Swing (GUI)
│   ├── models/              # Modelos de datos (Pelicula, Sala, Funcion, Boleto, etc.)
│   ├── services/            # Servicios de lógica de negocio y persistencia
│   ├── utils/               # Validadores, helpers de JSON y excepciones
│   └── Main.java            # Punto de entrada de la aplicación
├── ejecutar.sh              # Script de ejecución para Linux/macOS
├── ejecutar.bat             # Script de compilación y ejecución para Windows
└── contexto.txt             # Información de contexto del proyecto (desarrolladores)
```

---

## ⚙️ Instrucciones de Ejecución

### Requisitos Previos
1. Tener instalado el **Java Development Kit (JDK 8 o posterior)**.
2. Comprobar que el comando `java` y `javac` estén configurados en la variable de entorno PATH de tu sistema.

---

### Opción A: Compilación y Ejecución Manual (Desde Terminal)

#### 🍏 En macOS y Linux:
1. Abre tu terminal en el directorio raíz del proyecto.
2. Otorga permisos de ejecución al script `ejecutar.sh`:
   ```bash
   chmod +x ejecutar.sh
   ```
3. Ejecuta el script:
   ```bash
   ./ejecutar.sh
   ```

#### 🪟 En Windows:
1. Abre la consola de comandos (cmd) en la raíz del proyecto.
2. Ejecuta el archivo batch `ejecutar.bat`:
   ```cmd
   ejecutar.bat
   ```

---

### Opción B: Ejecución Manual con Comandos Java

Si prefieres compilar y ejecutar manualmente sin usar los scripts:

**1. Compilar el código:**
```bash
mkdir -p out
find src -name "*.java" > sources.txt
javac -cp "libs/gson-2.10.1.jar" -d out @sources.txt
rm sources.txt
```

**2. Ejecutar la aplicación:**
*   En **macOS/Linux**:
    ```bash
    java -cp "out:libs/gson-2.10.1.jar" Main
    ```
*   En **Windows**:
    ```cmd
    java -cp "out;libs/gson-2.10.1.jar" Main
    ```

---

## 🔑 Credenciales para Pruebas

Al iniciar la aplicación (ya sea por consola o abriendo la Interfaz Gráfica), puedes utilizar las siguientes credenciales preconfiguradas:

| Rol | Usuario | Contraseña |
| :--- | :--- | :--- |
| **Administrador** | `admin` | `admin` |
| **Cajero** | `cajero1` | `1234` |

---

## 📝 Notas sobre la Base de Datos
*   El sistema carga y guarda la información automáticamente en la carpeta `data/`.
*   Si deseas restablecer los datos por defecto, puedes vaciar los archivos JSON correspondientes a un arreglo vacío `[]` (excepto `usuarios.json` que debe contener al menos un usuario administrador válido).
