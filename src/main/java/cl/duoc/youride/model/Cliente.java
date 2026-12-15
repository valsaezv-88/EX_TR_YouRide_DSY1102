package cl.duoc.youride.model;

public class Cliente {
    private String rut;
    private String nombre;

    public Cliente(String rut, String nombre) throws ValidacionException {
        setRut(rut);
        setNombre(nombre);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) throws ValidacionException {
        if (rut == null || !rut.trim().matches("^\\d{7,8}-[\\dkK]$")) {
            throw new ValidacionException("El RUT debe tener formato 12345678-9 (sin puntos y con guion).");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidacionException {
        if (nombre == null || nombre.trim().length() < 3 || nombre.trim().length() > 50) {
            throw new ValidacionException("El nombre del cliente debe tener entre 3 y 50 caracteres.");
        }
        this.nombre = nombre.trim();
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
