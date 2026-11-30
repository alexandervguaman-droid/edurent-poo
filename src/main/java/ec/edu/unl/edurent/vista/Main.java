package ec.edu.unl.edurent.vista;

import ec.edu.unl.edurent.dominio.*;
import ec.edu.unl.edurent.excepciones.OperacionInvalidaException;
import ec.edu.unl.edurent.excepciones.ValidacionDominioException;
import ec.edu.unl.edurent.negocio.GestorEduRent;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final GestorEduRent gestor = new GestorEduRent();

    public static void main(String[] args) {
        cargarDatosIniciales();
        int opcion = -1;

        while (opcion != 0) {
            mostrarMenu();
            try {
                opcion = Integer.parseInt(scanner.nextLine().trim());
                switch (opcion) {
                    case 1 -> ejecutarEscenario1RegistroYPublicacion();
                    case 2 -> listarCatalogoPolimorfico();
                    case 3 -> ejecutarEscenario2SolicitudAlquiler();
                    case 4 -> ejecutarEscenario2EntregaYDevolucion();
                    case 5 -> listarTransacciones();
                    case 0 -> System.out.println("Saliendo del sistema EduRent...");
                    default -> System.out.println("[AVISO] Opción inválida. Seleccione entre 0 y 5.");
                }
            } catch (ValidacionDominioException e) {
                System.out.println("[EXCEPCIÓN VALIDACIÓN] " + e.getMessage());
            } catch (OperacionInvalidaException e) {
                System.out.println("[EXCEPCIÓN OPERACIÓN] " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("[EXCEPCIÓN ENTRADA] Debe ingresar un valor numérico válido.");
            } catch (DateTimeParseException e) {
                System.out.println("[EXCEPCIÓN FECHA] Formato de fecha inválido. Use el formato AAAA-MM-DD.");
            }
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n=======================================================");
        System.out.println("     EDURENT - PLATAFORMA DE ALQUILER UNIVERSITARIO    ");
        System.out.println("=======================================================");
        System.out.println("1. [Escenario 1] Registrar estudiante y publicar artículo");
        System.out.println("2. Listar catálogo general (Demostración Polimórfica)");
        System.out.println("3. [Escenario 2] Solicitar alquiler de artículo");
        System.out.println("4. [Escenario 2] Confirmar entrega y finalizar devolución");
        System.out.println("5. Consultar historial de transacciones");
        System.out.println("0. Salir");
        System.out.print("Seleccione una opción: ");
    }

    private static void ejecutarEscenario1RegistroYPublicacion() {
        System.out.println("\n--- ESCENARIO 1: REGISTRO DE ESTUDIANTE Y PUBLICACIÓN ---");
        System.out.print("Nombres: ");
        String nombres = scanner.nextLine();
        System.out.print("Apellidos: ");
        String apellidos = scanner.nextLine();
        System.out.print("Correo institucional (@unl.edu.ec o @utpl.edu.ec): ");
        String correo = scanner.nextLine();
        System.out.print("Universidad: ");
        String universidad = scanner.nextLine();

        Estudiante est = gestor.registrarEstudiante(nombres, apellidos, correo, universidad);
        System.out.println("[OK] Estudiante registrado: " + est);

        System.out.println("\nSeleccione tipo de artículo: 1. Libro | 2. Equipo Electrónico | 3. Kit de Laboratorio");
        System.out.print("Tipo: ");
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
            default -> throw new ValidacionDominioException("Tipo de artículo no válido (elija 1, 2 o 3).");
        }

        gestor.publicarArticulo(est, nuevoArticulo);
        System.out.println("[OK] Artículo publicado en el catálogo general:");
        System.out.println("     " + nuevoArticulo.mostrarDetalles());
    }

    private static void listarCatalogoPolimorfico() {
        System.out.println("\n--- CATÁLOGO GENERAL (RECORRIDO POLIMÓRFICO List<Articulo>) ---");
        if (gestor.getCatalogoArticulos().isEmpty()) {
            System.out.println("No hay artículos registrados.");
            return;
        }
        for (Articulo art : gestor.getCatalogoArticulos()) {
            System.out.println(art.mostrarDetalles());
        }
    }

    private static void ejecutarEscenario2SolicitudAlquiler() {
        System.out.println("\n--- ESCENARIO 2: SOLICITUD DE ALQUILER ---");
        System.out.println("Estudiantes registrados:");
        for (Estudiante e : gestor.getEstudiantes()) {
            System.out.println("  " + e);
        }
        System.out.print("ID del estudiante arrendatario (ej. EST-002): ");
        String idEst = scanner.nextLine();

        listarCatalogoPolimorfico();
        System.out.print("ID del artículo a alquilar (ej. ART-001): ");
        String idArt = scanner.nextLine();

        System.out.println("Puntos de entrega disponibles:");
        for (int i = 0; i < gestor.getPuntosEntrega().size(); i++) {
            System.out.println("  " + i + ". " + gestor.getPuntosEntrega().get(i));
        }
        System.out.print("Seleccione índice del punto de entrega: ");
        int idxPunto = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Fecha de inicio (AAAA-MM-DD): ");
        LocalDate inicio = LocalDate.parse(scanner.nextLine().trim());
        System.out.print("Fecha de fin (AAAA-MM-DD): ");
        LocalDate fin = LocalDate.parse(scanner.nextLine().trim());

        Transaccion trx = gestor.crearAlquiler(idEst, idArt, idxPunto, inicio, fin);
        System.out.println("[OK] Alquiler iniciado correctamente:");
        System.out.println("     " + trx);
    }

    private static void ejecutarEscenario2EntregaYDevolucion() {
        System.out.println("\n--- ESCENARIO 2: ENTREGA Y DEVOLUCIÓN ---");
        listarTransacciones();
        System.out.print("Ingrese ID de la transacción a completar (ej. TRX-001): ");
        String idTrx = scanner.nextLine();

        Transaccion trx = gestor.buscarTransaccionPorId(idTrx);
        trx.confirmarEntrega();
        System.out.println("[OK] Entrega física registrada en " + trx.getPuntoEntrega().getCampusUniversitario());

        trx.finalizarTransaccion();
        System.out.println("[OK] Devolución completada y garantía liberada:");
        System.out.println("     " + trx);
    }

    private static void listarTransacciones() {
        System.out.println("\n--- HISTORIAL DE TRANSACCIONES ---");
        if (gestor.getTransacciones().isEmpty()) {
            System.out.println("No hay transacciones registradas.");
            return;
        }
        for (Transaccion trx : gestor.getTransacciones()) {
            System.out.println(trx);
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