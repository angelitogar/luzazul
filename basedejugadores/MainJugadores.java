import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class MainJugadores {

    private static final String ARCHIVO = "data.json";
    protected static List<Persona> jugadores = new ArrayList<>();
    private static int nextId = 1;

    public static void main(String[] args) {
        cargarJugadores();
        Scanner sc = new Scanner(System.in);
        int opcion = -1;

        do {
            try {
                System.out.println("\n--- Menú de Jugadores ---");
                System.out.println("1. Añadir jugador");
                System.out.println("2. Ver jugadores");
                System.out.println("3. Buscar jugador");
                System.out.println("4. Eliminar jugador");
                System.out.println("0. Salir y Guardar");
                System.out.print("Opción: ");

                opcion = Integer.parseInt(sc.nextLine());

                switch (opcion) {
                    case 1 -> añadirJugador(sc);
                    case 2 -> verJugadores();
                    case 3 -> buscarJugador(sc);
                    case 4 -> eliminarJugador(sc);
                    case 0 -> guardarJugadores();
                    default -> System.out.println("Opción inválida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Introduce un número válido.");
            }
        } while (opcion != 0);
    }

    // --- MÉTODOS DE LÓGICA ---

    private static void añadirJugador(Scanner sc) {
        System.out.print("Nombre: ");
        String nombre = sc.nextLine();

        List<List<Integer>> listas = new ArrayList<>();
        for (int i = 0; i < 5; i++) listas.add(new ArrayList<>());

        Persona p = new Persona(nextId++, nombre, listas);
        p.setElement(0, Collections.singletonList(pedirUno(sc, "Dorsal")));
        p.setElement(1, pedirVarios(sc, "Clubes (IDs)"));
        p.setElement(2, Collections.singletonList(pedirUno(sc, "País (ID)")));
        p.setElement(3, pedirVarios(sc, "Trofeos (IDs)"));
        p.setElement(4, pedirVarios(sc, "DT (IDs)"));

        jugadores.add(p);
        System.out.println("Jugador añadido.");
    }

    private static int pedirUno(Scanner sc, String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje + ": ");
                return Integer.parseInt(sc.nextLine());
            } catch (Exception e) { System.out.println("Número inválido."); }
        }
    }

    private static List<Integer> pedirVarios(Scanner sc, String mensaje) {
        List<Integer> numeros = new ArrayList<>();
        while (true) {
            System.out.print(mensaje + " (o 'fin'): ");
            String entrada = sc.nextLine();
            if (entrada.equalsIgnoreCase("fin")) break;
            try { numeros.add(Integer.parseInt(entrada)); } 
            catch (Exception e) { System.out.println("Número inválido."); }
        }
        return numeros;
    }

    private static void verJugadores() {
        if (jugadores.isEmpty()) System.out.println("Lista vacía.");
        else jugadores.forEach(p -> System.out.println(p.toJson()));
    }

    private static void buscarJugador(Scanner sc) {
        System.out.print("Nombre: ");
        String filtro = sc.nextLine().toLowerCase();
        jugadores.stream()
                .filter(p -> p.nombre.toLowerCase().contains(filtro))
                .forEach(p -> System.out.println(p.toJson()));
    }

    private static void eliminarJugador(Scanner sc) {
        System.out.print("Nombre exacto: ");
        String nombre = sc.nextLine();
        boolean ok = jugadores.removeIf(p -> p.nombre.equalsIgnoreCase(nombre));
        System.out.println(ok ? "Eliminado." : "No encontrado.");
    }

    // --- PERSISTENCIA (JSON) ---

    private static void guardarJugadores() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARCHIVO))) {
            String json = jugadores.stream()
                    .map(Persona::toJson)
                    .collect(Collectors.joining(",\n", "[\n", "\n]"));
            bw.write(json);
            System.out.println("Datos guardados.");
        } catch (IOException e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }

    private static void cargarJugadores() {
        File f = new File(ARCHIVO);
        if (!f.exists()) return;
        try {
            String contenido = java.nio.file.Files.readString(f.toPath()).trim();
            if (contenido.length() <= 2) return;
            String data = contenido.substring(1, contenido.length() - 1);
            String[] registros = data.split("(?<=\\}),");

            for (String registro : registros) {
                int id = Integer.parseInt(extraerValor(registro, "\"id\":"));
                String nom = extraerValor(registro, "\"nombre\":\"").replace("\"", "");
                List<List<Integer>> listas = extraerListas(registro);
                
                jugadores.add(new Persona(id, nom, listas));
                if (id >= nextId) nextId = id + 1;
            }
        } catch (Exception e) { System.out.println("Iniciando nueva base de datos..."); }
    }

    private static List<List<Integer>> extraerListas(String registro) {
        List<List<Integer>> granLista = new ArrayList<>();
        int inicio = registro.indexOf("\"datos\":[[") + 9;
        int fin = registro.lastIndexOf("]]");
        if (inicio < 9 || fin == -1) return granLista;

        String[] bloques = registro.substring(inicio, fin).split("\\], ?\\[");
        for (String bloque : bloques) {
            List<Integer> sub = new ArrayList<>();
            String limpio = bloque.replace("[", "").replace("]", "").trim();
            if (!limpio.isEmpty()) {
                for (String n : limpio.split(",")) sub.add(Integer.parseInt(n.trim()));
            }
            granLista.add(sub);
        }
        return granLista;
    }

    private static String extraerValor(String texto, String clave) {
        int inicio = texto.indexOf(clave) + clave.length();
        int fin = texto.indexOf(",", inicio);
        int finLlave = texto.indexOf("}", inicio);
        if (fin == -1 || (finLlave != -1 && finLlave < fin)) fin = finLlave;
        return texto.substring(inicio, fin).trim();
    }

    // --- LA CLASE AHORA ES INTERNA Y ESTÁTICA ---
    public static class Persona {
        int id;
        String nombre;
        List<List<Integer>> datos;

        public Persona(int id, String nombre, List<List<Integer>> datos) {
            this.id = id;
            this.nombre = nombre;
            this.datos = datos;
        }

        public void setElement(int i, List<Integer> v) { datos.set(i, v); }

        public String toJson() {
            return String.format("{\"id\":%d, \"nombre\":\"%s\", \"datos\":%s}", 
                                 id, nombre, datos.toString());
        }
    }
}
