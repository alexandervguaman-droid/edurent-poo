package ec.edu.unl.edurent.vista;

import ec.edu.unl.edurent.dominio.*;
import ec.edu.unl.edurent.excepciones.OperacionInvalidaException;
import ec.edu.unl.edurent.excepciones.ValidacionDominioException;
import ec.edu.unl.edurent.negocio.GestorEduRent;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final GestorEduRent gestor = new GestorEduRent();
    private static Estudiante usuarioActivo = null;

    public static void main(String[] args) {
        cargarDatosIniciales();
        int opcion = -1;

        while (opcion != 0) {
            try {
                if (usuarioActivo == null) {
                    mostrarMenuAcceso();
                    opcion = Integer.parseInt(scanner.nextLine().trim());
                    switch (opcion) {
                        case 1 -> iniciarSesionCliente();
                        case 2 -> registrarNuevoCliente();
                        case 3 -> listarComunidadEstudiantil();
                        case 0 -> System.out.println("Saliendo del sistema EduRent...");
                        default -> System.out.println("[AVISO] Opción inválida. Seleccione entre 0 y 3.");
                    }
                } else {
                    mostrarMenuPrincipal();
                    opcion = Integer.parseInt(scanner.nextLine().trim());
                    switch (opcion) {
                        case 1 -> publicarArticuloComoCliente();
                        case 2 -> listarCatalogoPolimorfico();
                        case 3 -> solicitarAlquilerComoCliente();
                        case 4 -> devolverYCalificarMutuamente();
                        case 5 -> listarMisTransaccionesYPerfil();
                        case 6 -> {
                            System.out.println("[SESIÓN] Cerrando sesión de " + usuarioActivo.getNombres() + "...");
                            usuarioActivo = null;
                        }
                        case 0 -> System.out.println("Saliendo del sistema EduRent...");
                        default -> System.out.println("[AVISO] Opción inválida. Seleccione entre 0 y 6.");
                    }
                }
            } catch (ValidacionDominioException e) {
                System.out.println("[EXCEPCIÓN VALIDACIÓN] " + e.getMessage());
            } catch (OperacionInvalidaException e) {
                System.out.println("[EXCEPCIÓN OPERACIÓN] " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("[EXCEPCIÓN ENTRADA] Debe ingresar un número válido.");
            } catch (DateTimeParseException e) {
                System.out.println("[EXCEPCIÓN FECHA] Formato de fecha inválido. Use AAAA-MM-DD (ej. 2026-12-05).");
            }
        }
    }

    private static void mostrarMenuAcceso() {
        System.out.println("\n=======================================================");
        System.out.println("     EDURENT - PLATAFORMA DE ALQUILER UNIVERSITARIO    ");
        System.out.println("=======================================================");
        System.out.println("1. Iniciar sesión (Seleccionar cuenta registrada)");
        System.out.println("2. Registrar nueva cuenta de estudiante");
        System.out.println("3. Ver estudiantes registrados");
        System.out.println("0. Salir");
        System.out.print("Seleccione una opción: ");
    }

    private static void mostrarMenuPrincipal() {
        System.out.println("\n=======================================================");
        System.out.printf(" SESIÓN ACTIVA: %s %s (%s) | Reputación: %.2f/5.00%n",
                usuarioActivo.getNombres(), usuarioActivo.getApellidos(),
                usuarioActivo.getIdEstudiante(), usuarioActivo.obtenerPromedio());
        System.out.println("=======================================================");
        System.out.println("1. Publicar un artículo en el catálogo (Rol Arrendador)");
        System.out.println("2. Explorar catálogo general (Polimorfismo)");
        System.out.println("3. Solicitar alquiler de un artículo (Rol Arrendatario)");
        System.out.println("4. Confirmar entrega, devolver y calificar mutuamente");
        System.out.println("5. Mi perfil, mis artículos y mis transacciones");
        System.out.println("6. Cambiar de usuario (Cerrar sesión)");
        System.out.println("0. Salir");
        System.out.print("Seleccione una opción: ");
    }

    private static void iniciarSesionCliente() {
        List<Estudiante> lista = gestor.getEstudiantes();
        if (lista.isEmpty()) {
            System.out.println("No hay estudiantes registrados. Cree una cuenta primero.");
            return;
        }
        System.out.println("\n--- INICIO DE SESIÓN ---");
        for (int i = 0; i < lista.size(); i++) {
            Estudiante e = lista.get(i);
            System.out.printf("  %d. %s %s (%s)%n", (i + 1), e.getNombres(), e.getApellidos(), e.getCorreoInstitucional());
        }
        System.out.print("Seleccione el número de su cuenta (1-" + lista.size() + "): ");
        int numCuenta = Integer.parseInt(scanner.nextLine().trim());

        if (numCuenta < 1 || numCuenta > lista.size()) {
            throw new ValidacionDominioException("Número de cuenta fuera de rango (elija entre 1 y " + lista.size() + ").");
        }
        Estudiante seleccionado = lista.get(numCuenta - 1);
        usuarioActivo = gestor.iniciarSesionPorCorreo(seleccionado.getCorreoInstitucional());
        System.out.println("[OK] Bienvenido/a de nuevo, " + usuarioActivo.getNombres() + " " + usuarioActivo.getApellidos() + ".");
    }

    private static void registrarNuevoCliente() {
        System.out.println("\n--- REGISTRO DE NUEVO ESTUDIANTE ---");
        System.out.print("Nombres: ");
        String nombres = scanner.nextLine();
        System.out.print("Apellidos: ");
        String apellidos = scanner.nextLine();
        System.out.print("Correo institucional (@unl.edu.ec o @utpl.edu.ec): ");
        String correo = scanner.nextLine();
        System.out.print("Universidad: ");
        String universidad = scanner.nextLine();

        usuarioActivo = gestor.registrarEstudiante(nombres, apellidos, correo, universidad);
        System.out.println("[OK] Cuenta creada e iniciada automáticamente: " + usuarioActivo);
    }

    private static void listarComunidadEstudiantil() {
        System.out.println("\n--- ESTUDIANTES REGISTRADOS ---");
        List<Estudiante> lista = gestor.getEstudiantes();
        for (int i = 0; i < lista.size(); i++) {
            Estudiante e = lista.get(i);
            System.out.printf("  %d. %s | Correo: %s | Reputación: %.2f (%d calif.)%n",
                    (i + 1), e, e.getCorreoInstitucional(), e.obtenerPromedio(), e.getTotalCalificaciones());
        }
    }

    private static void publicarArticuloComoCliente() {
        System.out.println("\n--- PUBLICAR ARTÍCULO COMO: " + usuarioActivo.getNombres() + " ---");
        System.out.println("Categorías disponibles:");
        System.out.println("  1. Libro");
        System.out.println("  2. Equipo Electrónico");
        System.out.println("  3. Kit de Laboratorio");
        System.out.print("Seleccione categoría (1-3): ");
        int tipo = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Título: ");
        String titulo = scanner.nextLine();
        System.out.print("Descripción: ");
        String descripcion = scanner.nextLine();
        System.out.print("Precio estimado ($): ");
        double precio = Double.parseDouble(scanner.nextLine().trim());

        Articulo nuevoArticulo;
        switch (tipo) {
            case 1 -> {
                System.out.print("Autor: ");
                String autor = scanner.nextLine();
                System.out.print("Edición: ");
                String edicion = scanner.nextLine();
                System.out.print("ISBN (10 o 13 dígitos): ");
                String isbn = scanner.nextLine();
                nuevoArticulo = new Libro(titulo, descripcion, precio, autor, edicion, isbn);
            }
            case 2 -> {
                System.out.print("Marca: ");
                String marca = scanner.nextLine();
                System.out.print("Modelo: ");
                String modelo = scanner.nextLine();
                System.out.print("Tiempo de uso (meses): ");
                int meses = Integer.parseInt(scanner.nextLine().trim());
                nuevoArticulo = new EquipoElectronico(titulo, descripcion, precio, marca, modelo, meses);
            }
            case 3 -> {
                System.out.print("Cantidad de componentes esperados: ");
                int esperados = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Nivel de desgaste (BAJO/MEDIO/ALTO): ");
                String desgaste = scanner.nextLine();
                KitLaboratorio kit = new KitLaboratorio(titulo, descripcion, precio, esperados, desgaste);
                for (int i = 1; i <= esperados; i++) {
                    System.out.print("Nombre del componente " + i + ": ");
                    kit.agregarComponente(scanner.nextLine());
                }
                nuevoArticulo = kit;
            }
            default -> throw new ValidacionDominioException("Categoría no válida (elija entre 1 y 3).");
        }

        gestor.publicarArticulo(usuarioActivo, nuevoArticulo);
        System.out.println("[OK] Artículo publicado a nombre de " + usuarioActivo.getNombres() + ":");
        System.out.println("     " + nuevoArticulo.mostrarDetalles());
    }

    private static void listarCatalogoPolimorfico() {
        System.out.println("\n--- CATÁLOGO GENERAL (RECORRIDO POLIMÓRFICO) ---");
        List<Articulo> catalogo = gestor.getCatalogoArticulos();
        if (catalogo.isEmpty()) {
            System.out.println("No hay artículos registrados.");
            return;
        }
        for (int i = 0; i < catalogo.size(); i++) {
            Articulo art = catalogo.get(i);
            Estudiante duenio = gestor.obtenerPropietarioDeArticulo(art);
            String nombreDuenio = (duenio != null)
                    ? duenio.getNombres() + " " + duenio.getApellidos()
                    : "Desconocido";
            System.out.printf("  %d. %s | Dueño: %s%n", (i + 1), art.mostrarDetalles(), nombreDuenio);
        }
    }

    private static void solicitarAlquilerComoCliente() {
        List<Articulo> catalogo = gestor.getCatalogoArticulos();
        if (catalogo.isEmpty()) {
            System.out.println("No hay artículos disponibles para alquilar.");
            return;
        }

        System.out.println("\n--- SOLICITAR ALQUILER COMO: " + usuarioActivo.getNombres() + " ---");
        listarCatalogoPolimorfico();
        System.out.print("Seleccione el número del artículo (1-" + catalogo.size() + "): ");
        int numArticulo = Integer.parseInt(scanner.nextLine().trim());

        if (numArticulo < 1 || numArticulo > catalogo.size()) {
            throw new ValidacionDominioException("Número de artículo fuera de rango (elija entre 1 y " + catalogo.size() + ").");
        }
        Articulo articuloSeleccionado = catalogo.get(numArticulo - 1);

        List<PuntoEntrega> puntos = gestor.getPuntosEntrega();
        System.out.println("Puntos de entrega universitarios disponibles:");
        for (int i = 0; i < puntos.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + puntos.get(i));
        }
        System.out.print("Seleccione el número del punto de entrega (1-" + puntos.size() + "): ");
        int numPunto = Integer.parseInt(scanner.nextLine().trim());

        if (numPunto < 1 || numPunto > puntos.size()) {
            throw new ValidacionDominioException("Número de punto de entrega fuera de rango (elija entre 1 y " + puntos.size() + ").");
        }

        System.out.print("Fecha de inicio (AAAA-MM-DD, ej. 2026-12-01): ");
        LocalDate inicio = LocalDate.parse(scanner.nextLine().trim());
        System.out.print("Fecha de fin (AAAA-MM-DD, ej. 2026-12-05): ");
        LocalDate fin = LocalDate.parse(scanner.nextLine().trim());

        Transaccion trx = gestor.crearAlquiler(
                usuarioActivo.getIdEstudiante(),
                articuloSeleccionado.getIdArticulo(),
                numPunto - 1,
                inicio,
                fin
        );
        System.out.println("[OK] Alquiler iniciado y garantía retenida:");
        System.out.println("     " + trx);
    }

    private static void devolverYCalificarMutuamente() {
        List<Transaccion> transacciones = gestor.getTransacciones();
        System.out.println("\n--- ENTREGA, DEVOLUCIÓN Y CALIFICACIÓN MUTUA ---");
        if (transacciones.isEmpty()) {
            System.out.println("No existen transacciones registradas.");
            return;
        }
        for (int i = 0; i < transacciones.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + transacciones.get(i));
        }

        System.out.print("Seleccione el número de la transacción a finalizar (1-" + transacciones.size() + "): ");
        int numTrx = Integer.parseInt(scanner.nextLine().trim());

        if (numTrx < 1 || numTrx > transacciones.size()) {
            throw new ValidacionDominioException("Número de transacción fuera de rango (elija entre 1 y " + transacciones.size() + ").");
        }

        Transaccion trx = transacciones.get(numTrx - 1);
        Estudiante arrendatario = trx.getArrendatario();
        Estudiante propietario = gestor.obtenerPropietarioDeArticulo(trx.getArticulo());

        boolean esArrendatario = usuarioActivo.getIdEstudiante().equals(arrendatario.getIdEstudiante());
        boolean esPropietario = propietario != null && usuarioActivo.getIdEstudiante().equals(propietario.getIdEstudiante());
        if (!esArrendatario && !esPropietario) {
            throw new OperacionInvalidaException("Solo el arrendatario o el propietario de esta transacción pueden cerrarla.");
        }

        if (Transaccion.EN_CURSO.equals(trx.getEstadoActual())) {
            trx.confirmarEntrega();
            System.out.println("[OK] Encuentro confirmado en " + trx.getPuntoEntrega().getCampusUniversitario());
        }

        trx.finalizarTransaccion();
        System.out.println("[OK] Artículo devuelto y depósito de garantía liberado:");
        System.out.println("     " + trx);

        if (propietario != null) {
            System.out.println("\n--- CALIFICACIÓN MUTUA DE REPUTACIÓN (1 a 5 estrellas) ---");
            Calificable califPropietario = propietario;
            Calificable califArrendatario = arrendatario;

            System.out.print("Calificación de " + arrendatario.getNombres() + " hacia el propietario " + propietario.getNombres() + " (1-5): ");
            int notaParaPropietario = Integer.parseInt(scanner.nextLine().trim());
            califPropietario.registrarCalificacion(notaParaPropietario);

            System.out.print("Calificación de " + propietario.getNombres() + " hacia el arrendatario " + arrendatario.getNombres() + " (1-5): ");
            int notaParaArrendatario = Integer.parseInt(scanner.nextLine().trim());
            califArrendatario.registrarCalificacion(notaParaArrendatario);

            System.out.printf("[OK] Reputaciones actualizadas -> %s: %.2f/5.00 | %s: %.2f/5.00%n",
                    propietario.getNombres(), califPropietario.obtenerPromedio(),
                    arrendatario.getNombres(), califArrendatario.obtenerPromedio());
        }
    }

    private static void listarMisTransaccionesYPerfil() {
        System.out.println("\n--- MI PERFIL Y ACTIVIDAD ---");
        System.out.printf("Estudiante: %s | Correo: %s | Reputación: %.2f/5.00 (%d calificaciones)%n",
                usuarioActivo, usuarioActivo.getCorreoInstitucional(),
                usuarioActivo.obtenerPromedio(), usuarioActivo.getTotalCalificaciones());

        System.out.println("\nMis artículos publicados:");
        if (usuarioActivo.getArticulosPublicados().isEmpty()) {
            System.out.println("  (Aún no has publicado artículos)");
        } else {
            int i = 1;
            for (Articulo art : usuarioActivo.getArticulosPublicados()) {
                System.out.println("  " + (i++) + ". " + art.mostrarDetalles());
            }
        }

        System.out.println("\nTransacciones donde participo:");
        int idx = 1;
        for (Transaccion trx : gestor.getTransacciones()) {
            Estudiante duenio = gestor.obtenerPropietarioDeArticulo(trx.getArticulo());
            boolean participa = trx.getArrendatario().getIdEstudiante().equals(usuarioActivo.getIdEstudiante())
                    || (duenio != null && duenio.getIdEstudiante().equals(usuarioActivo.getIdEstudiante()));
            if (participa) {
                System.out.println("  " + (idx++) + ". " + trx);
            }
        }
        if (idx == 1) {
            System.out.println("  (No tienes transacciones registradas)");
        }
    }

    private static void cargarDatosIniciales() {
        Estudiante est1 = gestor.registrarEstudiante("Ana", "Lopez", "ana.lopez@unl.edu.ec", "Universidad Nacional de Loja");
        gestor.registrarEstudiante("Luis", "Mora", "luis.mora@utpl.edu.ec", "UTPL");

        gestor.publicarArticulo(est1, new Libro("Java 17: Fundamentos", "Libro de POO", 40.0, "J. M. Vegas", "1ra", "978-84-9964-001-2"));
        gestor.publicarArticulo(est1, new EquipoElectronico("Calculadora científica", "Casio fx-991", 25.0, "Casio", "fx-991LA", 18));

        KitLaboratorio kit = new KitLaboratorio("Kit de electrónica", "Protoboard y sensores", 60.0, 3, "BAJO");
        kit.agregarComponente("Protoboard");
        kit.agregarComponente("Arduino Uno");
        kit.agregarComponente("Juego de jumpers");
        gestor.publicarArticulo(est1, kit);
    }
}