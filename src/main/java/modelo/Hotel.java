package modelo;

import java.util.ArrayList;

/**
 * Clase contenedora del sistema: implemente aqui la logica.
 * Use ArrayList para guardar los objetos. Cree en el paquete modelo las demas clases que necesite.
 * NO cambie el nombre ni los parametros de estos metodos: el controlador los usa tal cual.
 */
public class Hotel {

    private ArrayList<Habitacion> habitaciones;
    private ArrayList<Reserva> reservas;
    private int consecutivo;

    public Hotel() {
        this.habitaciones = new ArrayList<>();
        this.reservas = new ArrayList<>();
        this.consecutivo = 1;
    }

    // --- METODOS AYUDANTES PRIVADOS ---

    private Habitacion buscarHabitacion(String numero) {
        for (Habitacion h : habitaciones) {
            if (h.getNumero().equalsIgnoreCase(numero)) {
                return h;
            }
        }
        return null;
    }

    private boolean esVigente(Reserva r) {
        return r.getEstado().equalsIgnoreCase("ACTIVA")
                || r.getEstado().equalsIgnoreCase("REASIGNADA");
    }

    private Reserva buscarReservaVigentePorDoc(String documento) {
        for (Reserva r : reservas) {
            if (r.getDocumento().equalsIgnoreCase(documento) && esVigente(r)) {
                return r;
            }
        }
        return null;
    }

    private Reserva buscarReservaVigentePorHabitacion(Habitacion hab) {
        for (Reserva r : reservas) {
            if (r.getHabitacion() == hab && esVigente(r)) {
                return r;
            }
        }
        return null;
    }

    private Habitacion buscarMejorDisponible(String tipo, int personas) {
        Habitacion mejor = null;
        for (Habitacion h : habitaciones) {
            if (h.getEstado().equalsIgnoreCase("DISPONIBLE")
                    && h.getTipo().equalsIgnoreCase(tipo)
                    && h.getCapacidad() >= personas) {
                // Menor estricto (<) garantiza que en empate gana la registrada primero
                if (mejor == null || h.getPrecioNoche() < mejor.getPrecioNoche()) {
                    mejor = h;
                }
            }
        }
        return mejor;
    }

    private Habitacion buscarReemplazo(String tipoOriginal, int personas) {
        // 1. Primero intenta en el mismo tipo
        Habitacion candidata = buscarMejorDisponible(tipoOriginal, personas);
        if (candidata != null) {
            return candidata;
        }

        // 2. Si no hay, sube de categoria en orden: SENCILLA -> DOBLE -> SUITE
        if (tipoOriginal.equalsIgnoreCase("SENCILLA")) {
            candidata = buscarMejorDisponible("DOBLE", personas);
            if (candidata != null) {
                return candidata;
            }
            return buscarMejorDisponible("SUITE", personas);
        } else if (tipoOriginal.equalsIgnoreCase("DOBLE")) {
            return buscarMejorDisponible("SUITE", personas);
        }

        return null;
    }

    // --- RF1. Habitaciones - boton "Registrar habitacion" ---
    public String registrarHabitacion(String numero, String tipo, int capacidad, double precioNoche) {
        if (numero == null || numero.trim().isEmpty()) {
            return "ERROR: el numero de habitacion es obligatorio.";
        }
        if (buscarHabitacion(numero) != null) {
            return "ERROR: la habitacion " + numero + " ya existe.";
        }
        if (capacidad < 1 || capacidad > 6) {
            return "ERROR: la capacidad debe estar entre 1 y 6 personas.";
        }
        if (precioNoche <= 0) {
            return "ERROR: el precio por noche debe ser mayor que cero.";
        }

        Habitacion nueva = new Habitacion(numero, tipo, capacidad, precioNoche);
        habitaciones.add(nueva);
        return "Habitacion " + nueva.getNumero() + " (" + nueva.getTipo()
             + ", cap. " + nueva.getCapacidad() + ", $" + nueva.getPrecioNoche()
             + "/noche) registrada.";
    }

    // --- RF1. Habitaciones - boton "Ver estado" ---
    public String verEstado() {
        if (habitaciones.isEmpty()) {
            return "No hay habitaciones registradas.";
        }

        String reporte = "=== HABITACIONES ===\n";
        for (Habitacion h : habitaciones) {
            reporte += h.getNumero() + " | " + h.getTipo()
                     + " | Cap: " + h.getCapacidad()
                     + " | $" + h.getPrecioNoche() + "/noche"
                     + " | [" + h.getEstado() + "]\n";
        }

        reporte += "\n=== RESERVAS ===\n";
        if (reservas.isEmpty()) {
            reporte += "No hay reservas registradas.\n";
        } else {
            for (Reserva r : reservas) {
                reporte += "Reserva #" + r.getNumero()
                         + " | " + r.getNombre() + " (Doc: " + r.getDocumento() + ")"
                         + " | Hab: " + r.getHabitacion().getNumero()
                         + " | " + r.getPersonas() + " pers., " + r.getNoches() + " noches"
                         + " | Total: $" + r.getTotal()
                         + " | [" + r.getEstado() + "]\n";
            }
        }

        return reporte;
    }

    // --- RF2. Reservar - boton "Reservar" ---
    public String reservar(String documento, String nombre, int personas, int noches, String tipo) {
        if (documento == null || documento.trim().isEmpty()
                || nombre == null || nombre.trim().isEmpty()) {
            return "ERROR: el documento y el nombre son obligatorios.";
        }
        if (personas < 1) {
            return "ERROR: la cantidad de personas debe ser mayor que cero.";
        }
        if (noches < 1 || noches > 30) {
            return "ERROR: las noches deben estar entre 1 y 30.";
        }

        Reserva vigente = buscarReservaVigentePorDoc(documento);
        if (vigente != null) {
            return "ERROR: " + vigente.getNombre() + " ya tiene la reserva "
                 + vigente.getNumero() + " vigente.";
        }

        Habitacion elegida = buscarMejorDisponible(tipo, personas);
        if (elegida == null) {
            return "ERROR: no hay habitacion " + tipo + " disponible para "
                 + personas + " persona(s).";
        }

        double total = elegida.getPrecioNoche() * noches;
        Reserva nueva = new Reserva(consecutivo, documento, nombre, personas, noches, elegida, total);
        consecutivo++;

        elegida.setEstado("OCUPADA");
        reservas.add(nueva);

        return "Reserva " + nueva.getNumero() + " creada para " + nueva.getNombre()
             + " en la habitacion " + elegida.getNumero() + " (" + elegida.getTipo() + ")."
             + " Total: $" + nueva.getTotal();
    }
    // --- RF3. Reportar dano - boton "Reportar dano" ---
    public String reportarDano(String numero) {
        if (numero == null || numero.trim().isEmpty()) {
            return "ERROR: el numero de habitacion es obligatorio.";
        }

        Habitacion hab = buscarHabitacion(numero);
        if (hab == null) {
            return "ERROR: la habitacion " + numero + " no existe.";
        }
        if (hab.getEstado().equalsIgnoreCase("MANTENIMIENTO")) {
            return "ERROR: la habitacion " + hab.getNumero() + " ya esta en mantenimiento.";
        }

        boolean estabaOcupada = hab.getEstado().equalsIgnoreCase("OCUPADA");
        hab.setEstado("MANTENIMIENTO");

        if (!estabaOcupada) {
            return "Habitacion " + hab.getNumero() + " paso a MANTENIMIENTO (estaba libre).";
        }

        Reserva r = buscarReservaVigentePorHabitacion(hab);
        if (r == null) {
            return "Habitacion " + hab.getNumero() + " paso a MANTENIMIENTO.";
        }

        Habitacion nuevaHab = buscarReemplazo(hab.getTipo(), r.getPersonas());

        if (nuevaHab != null) {
            r.setHabitacion(nuevaHab);
            r.setEstado("REASIGNADA");
            nuevaHab.setEstado("OCUPADA");
            return "Habitacion " + hab.getNumero() + " paso a MANTENIMIENTO. "
                 + r.getNombre() + " (Reserva " + r.getNumero() + ") fue REASIGNADA a la habitacion "
                 + nuevaHab.getNumero() + " (" + nuevaHab.getTipo() + "). "
                 + "El total sigue en $" + r.getTotal() + ".";
        } else {
            r.setEstado("CANCELADA");
            return "Habitacion " + hab.getNumero() + " paso a MANTENIMIENTO. "
                 + "No hay habitacion disponible para " + r.getNombre()
                 + ": Reserva " + r.getNumero() + " CANCELADA. Devolver $" + r.getTotal() + ".";
        }
    }
}
