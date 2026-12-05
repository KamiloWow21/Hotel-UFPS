package modelo;

public class Reserva {

    private int numero;
    private String documento;
    private String nombre;
    private int personas;
    private int noches;
    private Habitacion habitacion;
    private double total;
    private String estado;

    public Reserva(int numero, String documento, String nombre, int personas,
                   int noches, Habitacion habitacion, double total) {
        this.numero = numero;
        this.documento = documento;
        this.nombre = nombre;
        this.personas = personas;
        this.noches = noches;
        this.habitacion = habitacion;
        this.total = total;
        this.estado = "ACTIVA";
    }

    public int getNumero() {
        return numero;
    }

    public String getDocumento() {
        return documento;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPersonas() {
        return personas;
    }

    public int getNoches() {
        return noches;
    }

    public Habitacion getHabitacion() {
        return habitacion;
    }

    public double getTotal() {
        return total;
    }

    public String getEstado() {
        return estado;
    }

    public void setHabitacion(Habitacion habitacion) {
        this.habitacion = habitacion;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}