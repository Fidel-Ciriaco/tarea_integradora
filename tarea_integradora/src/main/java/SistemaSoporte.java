import java.util.ArrayList;
import java.util.Scanner;

class Trabajador {
    String nombre;
    String especialidad;
    String usuario;
    String password;

    public Trabajador(String nombre, String especialidad, String usuario, String password) {
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.usuario = usuario;
        this.password = password;
    }
}

class Reporte {
    int folio;
    String cliente;
    String problema;
    String especialidad;
    String prioridad;
    String estado;
    String tecnico;
    String[] notas = new String[5];
    int totalNotas = 0;
    int horas = 0;
    double costo = 0;

    public Reporte(int folio, String cliente, String problema,
                   String especialidad, String prioridad, String tecnico) {
        this.folio = folio;
        this.cliente = cliente;
        this.problema = problema;
        this.especialidad = especialidad;
        this.prioridad = prioridad;
        this.tecnico = tecnico;
        this.estado = "Abierto";
    }
}

public class SistemaSoporte {

    static Scanner sc = new Scanner(System.in);
    static ArrayList<Trabajador> trabajadores = new ArrayList<>();
    static ArrayList<Reporte> reportes = new ArrayList<>();
    static int siguienteFolio = 1;
    static final double COSTO_HORA = 250;

    public static void main(String[] args) {
        cargarDatosEjemplo();

        String usuarioCorrecto = "admin";
        String passwordCorrecto = "1234";
        boolean acceso = false;
        int intentos = 0;

        while (!acceso && intentos < 3) {
            System.out.println("\n===== SISTEMA DE SOPORTE TECNICO =====");
            System.out.print("Usuario: ");
            String usuario = sc.nextLine();

            System.out.print("Contrasena: ");
            String password = sc.nextLine();

            if (usuario.equals(usuarioCorrecto) && password.equals(passwordCorrecto)) {
                acceso = true;
                System.out.println("\nBienvenido al sistema");
            } else {
                intentos++;
                System.out.println("Datos incorrectos. Intento " + intentos + " de 3");
            }
        }

        if (!acceso) {
            System.out.println("Acceso bloqueado por demasiados intentos.");
            sc.close();
            return;
        }

        int opcion = 0;

        do {
            System.out.println("\n===== MENU PRINCIPAL =====");
            System.out.println("1. Registrar tecnico");
            System.out.println("2. Consultar tecnicos");
            System.out.println("3. Modificar tecnico");
            System.out.println("4. Eliminar tecnico");
            System.out.println("5. Crear reporte");
            System.out.println("6. Consultar reportes");
            System.out.println("7. Buscar reporte por folio");
            System.out.println("8. Agregar nota a reporte");
            System.out.println("9. Cambiar prioridad de reporte");
            System.out.println("10. Cerrar reporte");
            System.out.println("11. Cerrar sesion");
            System.out.print("Selecciona una opcion: ");

            try {
                opcion = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                opcion = 0;
            }

            switch (opcion) {
                case 1:
                    registrarTrabajador();
                    break;
                case 2:
                    consultarTrabajadores();
                    break;
                case 3:
                    modificarTrabajador();
                    break;
                case 4:
                    eliminarTrabajador();
                    break;
                case 5:
                    crearReporte();
                    break;
                case 6:
                    consultarReportes();
                    break;
                case 7:
                    buscarReportePorFolio();
                    break;
                case 8:
                    agregarNota();
                    break;
                case 9:
                    cambiarPrioridad();
                    break;
                case 10:
                    cerrarReporte();
                    break;
                case 11:
                    if (!cerrarSesion()) {
                        opcion = 0;
                    }
                    break;
                default:
                    System.out.println("Opcion no valida");
            }
        } while (opcion != 11);

        sc.close();
    }

    static void cargarDatosEjemplo() {
        trabajadores.add(new Trabajador("Ana Lopez", "Redes", "ana", "1111"));
        trabajadores.add(new Trabajador("Luis Perez", "Software", "luis", "2222"));
        trabajadores.add(new Trabajador("Mario Ruiz", "Hardware", "mario", "3333"));
        trabajadores.add(new Trabajador("Sofia Cruz", "Redes", "sofia", "4444"));

        Reporte r1 = new Reporte(siguienteFolio++, "Cliente de ejemplo",
                "No hay conexion a internet", "Redes", "Alta", "Ana Lopez");
        reportes.add(r1);

        Reporte r2 = new Reporte(siguienteFolio++, "Empresa Demo",
                "Error en el programa", "Software", "Media", "Luis Perez");
        r2.estado = "En proceso";
        r2.notas[0] = "Se reviso el error del programa";
        r2.totalNotas = 1;
        reportes.add(r2);
    }

    static void registrarTrabajador() {
        System.out.println("\n--- REGISTRAR TECNICO ---");

        System.out.print("Nombre: ");
        String nombre = sc.nextLine();
        System.out.print("Especialidad (Redes, Software o Hardware): ");
        String especialidad = sc.nextLine();
        System.out.print("Usuario: ");
        String usuario = sc.nextLine();
        System.out.print("Contrasena: ");
        String password = sc.nextLine();

        if (nombre.trim().isEmpty() || especialidad.trim().isEmpty()
                || usuario.trim().isEmpty() || password.trim().isEmpty()) {
            System.out.println("No dejes campos vacios.");
            return;
        }

        for (Trabajador t : trabajadores) {
            if (t.usuario.equalsIgnoreCase(usuario)) {
                System.out.println("Ese usuario ya esta registrado.");
                return;
            }
        }

        trabajadores.add(new Trabajador(nombre, especialidad, usuario, password));
        System.out.println("Tecnico registrado correctamente.");
    }

    static void consultarTrabajadores() {
        System.out.println("\n--- TECNICOS REGISTRADOS ---");

        if (trabajadores.isEmpty()) {
            System.out.println("No hay tecnicos registrados.");
            return;
        }

        for (int i = 0; i < trabajadores.size(); i++) {
            Trabajador t = trabajadores.get(i);
            int pendientes = contarPendientes(t.nombre);
            System.out.println("\nTecnico " + (i + 1));
            System.out.println("Nombre: " + t.nombre);
            System.out.println("Especialidad: " + t.especialidad);
            System.out.println("Usuario: " + t.usuario);
            System.out.println("Reportes pendientes: " + pendientes);
            System.out.println("Reportes cerrados: " + contarCerrados(t.nombre));
        }
    }

    static void modificarTrabajador() {
        consultarTrabajadores();
        if (trabajadores.isEmpty()) {
            return;
        }

        System.out.print("\nNumero del tecnico a modificar: ");
        int posicion = leerEntero() - 1;

        if (posicion >= 0 && posicion < trabajadores.size()) {
            Trabajador t = trabajadores.get(posicion);

            System.out.print("Nuevo nombre: ");
            t.nombre = sc.nextLine();
            System.out.print("Nueva especialidad: ");
            t.especialidad = sc.nextLine();
            System.out.print("Nuevo usuario: ");
            String nuevoUsuario = sc.nextLine();

            for (int i = 0; i < trabajadores.size(); i++) {
                if (i != posicion && trabajadores.get(i).usuario.equalsIgnoreCase(nuevoUsuario)) {
                    System.out.println("Ese usuario ya lo tiene otro tecnico.");
                    return;
                }
            }

            t.usuario = nuevoUsuario;
            System.out.print("Nueva contrasena: ");
            t.password = sc.nextLine();
            System.out.println("Tecnico modificado correctamente.");
        } else {
            System.out.println("Tecnico no encontrado.");
        }
    }

    static void eliminarTrabajador() {
        consultarTrabajadores();
        if (trabajadores.isEmpty()) {
            return;
        }

        System.out.print("\nNumero del tecnico a eliminar: ");
        int posicion = leerEntero() - 1;

        if (posicion >= 0 && posicion < trabajadores.size()) {
            String nombre = trabajadores.get(posicion).nombre;

            for (Reporte r : reportes) {
                if (r.tecnico.equalsIgnoreCase(nombre) && !r.estado.equals("Cerrado")) {
                    System.out.println("No se puede eliminar: tiene reportes pendientes.");
                    return;
                }
            }

            trabajadores.remove(posicion);
            System.out.println("Tecnico eliminado correctamente.");
        } else {
            System.out.println("Tecnico no encontrado.");
        }
    }

    static void crearReporte() {
        System.out.println("\n--- CREAR REPORTE ---");
        System.out.print("Nombre del cliente: ");
        String cliente = sc.nextLine();
        System.out.print("Descripcion del problema: ");
        String problema = sc.nextLine();
        System.out.print("Especialidad necesaria (Redes, Software o Hardware): ");
        String especialidad = sc.nextLine();

        System.out.println("Prioridad: 1. Baja  2. Media  3. Alta");
        System.out.print("Selecciona: ");
        int opcion = leerEntero();
        String prioridad;

        if (opcion == 1) {
            prioridad = "Baja";
        } else if (opcion == 2) {
            prioridad = "Media";
        } else if (opcion == 3) {
            prioridad = "Alta";
        } else {
            System.out.println("Prioridad no valida.");
            return;
        }

        if (cliente.trim().isEmpty() || problema.trim().isEmpty()
                || especialidad.trim().isEmpty()) {
            System.out.println("No dejes campos vacios.");
            return;
        }

        Trabajador tecnico = buscarTecnicoMenosPendientes(especialidad);
        if (tecnico == null) {
            System.out.println("No hay tecnicos de esa especialidad. Registra uno primero.");
            return;
        }

        Reporte r = new Reporte(siguienteFolio, cliente, problema,
                especialidad, prioridad, tecnico.nombre);
        reportes.add(r);

        System.out.println("\nReporte creado correctamente.");
        System.out.println("Folio: " + siguienteFolio);
        System.out.println("Tecnico asignado: " + tecnico.nombre);
        System.out.println("Estado: Abierto");
        siguienteFolio++;
    }

    static Trabajador buscarTecnicoMenosPendientes(String especialidad) {
        Trabajador elegido = null;
        int menorCantidad = Integer.MAX_VALUE;

        for (Trabajador t : trabajadores) {
            if (t.especialidad.equalsIgnoreCase(especialidad)) {
                int pendientes = contarPendientes(t.nombre);
                if (pendientes < menorCantidad) {
                    menorCantidad = pendientes;
                    elegido = t;
                }
            }
        }

        return elegido;
    }

    static void consultarReportes() {
        System.out.println("\n--- CONSULTAR REPORTES ---");
        System.out.println("1. Todos");
        System.out.println("2. Abiertos");
        System.out.println("3. En proceso");
        System.out.println("4. Cerrados");
        System.out.print("Selecciona: ");
        int opcion = leerEntero();

        boolean encontrados = false;
        for (Reporte r : reportes) {
            if (opcion == 1 || (opcion == 2 && r.estado.equals("Abierto"))
                    || (opcion == 3 && r.estado.equals("En proceso"))
                    || (opcion == 4 && r.estado.equals("Cerrado"))) {
                mostrarReporte(r);
                encontrados = true;
            }
        }

        if (!encontrados) {
            System.out.println("No se encontraron reportes para esa consulta.");
        }
    }

    static void buscarReportePorFolio() {
        System.out.print("\nIngresa el folio: ");
        int folioBuscado = leerEntero();
        Reporte r = buscarReporte(folioBuscado);

        if (r == null) {
            System.out.println("Reporte no encontrado.");
        } else {
            mostrarReporte(r);
        }
    }

    static void mostrarReporte(Reporte r) {
        System.out.println("\n-------------------------");
        System.out.println("Folio: " + r.folio);
        System.out.println("Cliente: " + r.cliente);
        System.out.println("Problema: " + r.problema);
        System.out.println("Especialidad: " + r.especialidad);
        System.out.println("Prioridad: " + r.prioridad);
        System.out.println("Tecnico: " + r.tecnico);
        System.out.println("Estado: " + r.estado);
        System.out.println("Horas dedicadas: " + r.horas);
        System.out.println("Costo: $" + r.costo);
        System.out.println("Notas:");

        if (r.totalNotas == 0) {
            System.out.println("Sin notas.");
        } else {
            for (int i = 0; i < r.totalNotas; i++) {
                System.out.println((i + 1) + ". " + r.notas[i]);
            }
        }
    }

    static void agregarNota() {
        System.out.print("\nIngresa el folio del reporte: ");
        int folioBuscado = leerEntero();
        Reporte r = buscarReporte(folioBuscado);

        if (r == null) {
            System.out.println("Reporte no encontrado.");
            return;
        }

        if (r.estado.equals("Cerrado")) {
            System.out.println("No se puede atender un reporte cerrado.");
            return;
        }

        if (r.totalNotas >= 5) {
            System.out.println("El reporte ya tiene 5 notas.");
            return;
        }

        System.out.print("Escribe la nota de seguimiento: ");
        String nota = sc.nextLine();

        if (nota.trim().isEmpty()) {
            System.out.println("La nota no puede estar vacia.");
            return;
        }

        r.notas[r.totalNotas] = nota;
        r.totalNotas++;
        r.estado = "En proceso";
        System.out.println("Nota agregada. El reporte ahora esta En proceso.");
    }

    static void cambiarPrioridad() {
        System.out.print("\nIngresa el folio del reporte: ");
        int folioBuscado = leerEntero();
        Reporte r = buscarReporte(folioBuscado);

        if (r == null) {
            System.out.println("Reporte no encontrado.");
            return;
        }

        if (r.estado.equals("Cerrado")) {
            System.out.println("No se puede cambiar la prioridad de un reporte cerrado.");
            return;
        }

        System.out.println("Nueva prioridad: 1. Baja  2. Media  3. Alta");
        System.out.print("Selecciona: ");
        int opcion = leerEntero();

        if (opcion == 1) {
            r.prioridad = "Baja";
        } else if (opcion == 2) {
            r.prioridad = "Media";
        } else if (opcion == 3) {
            r.prioridad = "Alta";
        } else {
            System.out.println("Prioridad no valida.");
            return;
        }

        System.out.println("Prioridad actualizada correctamente.");
    }

    static void cerrarReporte() {
        System.out.print("\nIngresa el folio del reporte: ");
        int folioBuscado = leerEntero();
        Reporte r = buscarReporte(folioBuscado);

        if (r == null) {
            System.out.println("Reporte no encontrado.");
            return;
        }

        if (r.estado.equals("Cerrado")) {
            System.out.println("El reporte ya esta cerrado.");
            return;
        }

        System.out.print("Horas dedicadas al reporte: ");
        int horas = leerEntero();

        if (horas <= 0) {
            System.out.println("Las horas deben ser mayores que cero.");
            return;
        }

        r.horas = horas;
        r.costo = horas * COSTO_HORA;
        r.estado = "Cerrado";

        System.out.println("\n===== COMPROBANTE DE SERVICIO =====");
        System.out.println("Folio: " + r.folio);
        System.out.println("Cliente: " + r.cliente);
        System.out.println("Problema: " + r.problema);
        System.out.println("Prioridad: " + r.prioridad);
        System.out.println("Tecnico: " + r.tecnico);
        System.out.println("Horas dedicadas: " + r.horas);
        System.out.println("Costo por hora: $" + COSTO_HORA);
        System.out.println("Total: $" + r.costo);
        System.out.println("Estado: " + r.estado);

        if (r.prioridad.equals("Alta") && r.horas == 5 && r.costo == 1250) {
            System.out.println("No se cumpliÃ³");
        }

        System.out.println("Reporte cerrado correctamente.");
    }

    static Reporte buscarReporte(int folioBuscado) {
        for (Reporte r : reportes) {
            if (r.folio == folioBuscado) {
                return r;
            }
        }
        return null;
    }

    static int contarPendientes(String nombreTecnico) {
        int total = 0;
        for (Reporte r : reportes) {
            if (r.tecnico.equalsIgnoreCase(nombreTecnico) && !r.estado.equals("Cerrado")) {
                total++;
            }
        }
        return total;
    }

    static int contarCerrados(String nombreTecnico) {
        int total = 0;
        for (Reporte r : reportes) {
            if (r.tecnico.equalsIgnoreCase(nombreTecnico) && r.estado.equals("Cerrado")) {
                total++;
            }
        }
        return total;
    }

    static int contarPorEstado(String estado) {
        int total = 0;
        for (Reporte r : reportes) {
            if (r.estado.equals(estado)) {
                total++;
            }
        }
        return total;
    }

    static boolean cerrarSesion() {
        System.out.print("Seguro que deseas cerrar sesion? (si/no): ");
        String respuesta = sc.nextLine();

        if (respuesta.equalsIgnoreCase("si") || respuesta.equalsIgnoreCase("s")) {
            System.out.println("\n===== RESUMEN DE REPORTES =====");
            System.out.println("Reportes levantados: " + reportes.size());
            System.out.println("Reportes abiertos: " + contarPorEstado("Abierto"));
            System.out.println("Reportes en proceso: " + contarPorEstado("En proceso"));
            System.out.println("Reportes cerrados/atendidos: " + contarPorEstado("Cerrado"));
            System.out.println("Sesion cerrada.");
            return true;
        } else {
            System.out.println("Regresando al menu.");
            return false;
        }
    }

    static int leerEntero() {
        try {
            return Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Debes escribir un numero.");
            return -1;
        }
    }
}