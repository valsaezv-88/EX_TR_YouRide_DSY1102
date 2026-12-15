package cl.duoc.youride.model;

public abstract class MedioTransporte implements Garantizable {
    private String codigo;
    private String condicion;
    private double precioBase;
    private int garantiaMeses;
    private EstadoEntrega estado;
    private Cliente cliente;

    public MedioTransporte(String codigo, String condicion, double precioBase,
                           int garantiaMeses, EstadoEntrega estado, Cliente cliente) throws ValidacionException {
        setCodigo(codigo);
        setCondicion(condicion);
        setPrecioBase(precioBase);
        setGarantiaMeses(garantiaMeses);
        if (estado != null) {
            setEstado(estado);
        } else {
            setEstado(EstadoEntrega.RESERVADA);
        }
        setCliente(cliente);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) throws ValidacionException {
        if (codigo == null || !codigo.trim().toUpperCase().matches("^[A-Z]{2}\\d{4}$")) {
            throw new ValidacionException("El codigo debe tener 2 letras y 4 digitos (ejemplo: YR0013).");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getCondicion() {
        return condicion;
    }

    public void setCondicion(String condicion) throws ValidacionException {
        if (condicion == null || (!condicion.equalsIgnoreCase("Tradicional") && !condicion.equalsIgnoreCase("Eléctrico"))) {
            throw new ValidacionException("La condicion debe ser 'Tradicional' o 'Eléctrico'.");
        }
        if (condicion.equalsIgnoreCase("Eléctrico")) {
            this.condicion = "Eléctrico";
        } else {
            this.condicion = "Tradicional";
        }
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) throws ValidacionException {
        if (precioBase < 600000 || precioBase > 1500000) {
            throw new ValidacionException("El precio base debe estar entre $600.000 y $1.500.000.");
        }
        this.precioBase = precioBase;
    }

    public int getGarantiaMeses() {
        return garantiaMeses;
    }

    public void setGarantiaMeses(int garantiaMeses) throws ValidacionException {
        if (garantiaMeses != 3 && garantiaMeses != 6 && garantiaMeses != 9 && garantiaMeses != 12) {
            throw new ValidacionException("La garantia debe ser de 3, 6, 9 o 12 meses.");
        }
        this.garantiaMeses = garantiaMeses;
    }

    public EstadoEntrega getEstado() {
        return estado;
    }

    public void setEstado(EstadoEntrega estado) throws ValidacionException {
        if (estado == null) {
            throw new ValidacionException("Debe seleccionar un estado de entrega valido.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) throws ValidacionException {
        if (cliente == null) {
            throw new ValidacionException("Debe asociar un cliente al medio de transporte.");
        }
        this.cliente = cliente;
    }

    // Si es electrico se aplica un recargo del 50% sobre el precio base
    protected double calcularBaseConCondicion() {
        if ("Eléctrico".equalsIgnoreCase(condicion)) {
            return precioBase * 1.50;
        }
        return precioBase;
    }

    public abstract String getTipo();

    public abstract double calcularPrecioFinal();
}
