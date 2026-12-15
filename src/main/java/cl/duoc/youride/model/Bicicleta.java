package cl.duoc.youride.model;

public class Bicicleta extends MedioTransporte {
    private String modelo;
    private boolean forroRecambio;

    public Bicicleta(String codigo, String condicion, double precioBase, int garantiaMeses,
                     EstadoEntrega estado, Cliente cliente, String modelo, boolean forroRecambio) throws ValidacionException {
        super(codigo, condicion, precioBase, garantiaMeses, estado, cliente);
        setModelo(modelo);
        this.forroRecambio = forroRecambio;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) throws ValidacionException {
        if (modelo == null || (!modelo.equalsIgnoreCase("Básico") && !modelo.equalsIgnoreCase("Pro"))) {
            throw new ValidacionException("El modelo de bicicleta debe ser 'Básico' o 'Pro'.");
        }
        if (modelo.equalsIgnoreCase("Pro")) {
            this.modelo = "Pro";
        } else {
            this.modelo = "Básico";
        }
    }

    public boolean isForroRecambio() {
        return forroRecambio;
    }

    public void setForroRecambio(boolean forroRecambio) {
        this.forroRecambio = forroRecambio;
    }

    @Override
    public String getTipo() {
        return "Bicicleta";
    }

    @Override
    public double calcularPrecioFinal() {
        double total = calcularBaseConCondicion();
        if ("Pro".equalsIgnoreCase(modelo)) {
            total += 100000;
        }
        if (forroRecambio) {
            total += 15000;
        }
        return total;
    }

    @Override
    public String generarDetalleGarantia() {
        String accesorios = forroRecambio ? "Forro de recambio para rueda" : "Sin accesorios adicionales";
        return "Garantia Bicicleta [" + getCodigo() + "] (" + getCondicion() + " - Modelo " + modelo + "): "
                + getGarantiaMeses() + " meses de cobertura. Accesorios: " + accesorios + ".";
    }
}
