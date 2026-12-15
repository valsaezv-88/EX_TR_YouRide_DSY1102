package cl.duoc.youride.model;

public class Scooter extends MedioTransporte {
    private boolean kitSeguridad;
    private boolean botellaAgua;

    public Scooter(String codigo, String condicion, double precioBase, int garantiaMeses,
                   EstadoEntrega estado, Cliente cliente, boolean kitSeguridad, boolean botellaAgua) throws ValidacionException {
        super(codigo, condicion, precioBase, garantiaMeses, estado, cliente);
        this.kitSeguridad = kitSeguridad;
        this.botellaAgua = botellaAgua;
    }

    public boolean isKitSeguridad() {
        return kitSeguridad;
    }

    public void setKitSeguridad(boolean kitSeguridad) {
        this.kitSeguridad = kitSeguridad;
    }

    public boolean isBotellaAgua() {
        return botellaAgua;
    }

    public void setBotellaAgua(boolean botellaAgua) {
        this.botellaAgua = botellaAgua;
    }

    @Override
    public String getTipo() {
        return "Scooter";
    }

    @Override
    public double calcularPrecioFinal() {
        double total = calcularBaseConCondicion();
        if (kitSeguridad) {
            total += 40000;
        }
        if (botellaAgua) {
            total += 10000;
        }
        return total;
    }

    @Override
    public String generarDetalleGarantia() {
        String accesorios;
        if (kitSeguridad && botellaAgua) {
            accesorios = "Kit de seguridad + Botella para agua";
        } else if (kitSeguridad) {
            accesorios = "Kit de seguridad";
        } else if (botellaAgua) {
            accesorios = "Botella para agua";
        } else {
            accesorios = "Sin accesorios adicionales";
        }
        return "Garantia Scooter [" + getCodigo() + "] (" + getCondicion() + "): "
                + getGarantiaMeses() + " meses de cobertura. Accesorios: " + accesorios + ".";
    }
}
