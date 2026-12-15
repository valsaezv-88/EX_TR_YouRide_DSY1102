package cl.duoc.youride.repository;

import cl.duoc.youride.dao.ClienteDAO;
import cl.duoc.youride.dao.MedioTransporteDAO;
import cl.duoc.youride.dao.PersistenciaException;
import cl.duoc.youride.model.Cliente;
import cl.duoc.youride.model.EstadoEntrega;
import cl.duoc.youride.model.MedioTransporte;
import cl.duoc.youride.model.ValidacionException;
import java.util.List;

public class YouRideRepository {
    private final MedioTransporteDAO transporteDAO;
    private final ClienteDAO clienteDAO;

    public YouRideRepository(MedioTransporteDAO transporteDAO, ClienteDAO clienteDAO) {
        this.transporteDAO = transporteDAO;
        this.clienteDAO = clienteDAO;
    }

    public List<MedioTransporte> listarTransportes() throws PersistenciaException {
        return transporteDAO.obtenerTodos();
    }

    public List<Cliente> listarClientes() throws PersistenciaException {
        return clienteDAO.obtenerTodos();
    }

    public void registrarTransporte(MedioTransporte nuevo) throws PersistenciaException, ValidacionException {
        // Verificar que el codigo no este repetido en la base de datos
        if (transporteDAO.buscarPorCodigo(nuevo.getCodigo()) != null) {
            throw new ValidacionException("Ya existe un medio de transporte registrado con el codigo " + nuevo.getCodigo() + ".");
        }

        List<MedioTransporte> actuales = transporteDAO.obtenerTodos();

        // Validar limite de 5 transportes por cliente
        int cantidadCliente = 0;
        for (MedioTransporte t : actuales) {
            if (t.getCliente().getRut().equalsIgnoreCase(nuevo.getCliente().getRut())) {
                cantidadCliente++;
            }
        }
        if (cantidadCliente >= 5) {
            throw new ValidacionException("El cliente " + nuevo.getCliente().getNombre() + " ya alcanzo el maximo de 5 transportes asociados.");
        }

        // Validar capacidad maxima de 10 unidades no entregadas por tipo
        if (nuevo.getEstado() != EstadoEntrega.ENTREGADA) {
            int activosPorTipo = 0;
            for (MedioTransporte t : actuales) {
                if (t.getTipo().equalsIgnoreCase(nuevo.getTipo()) && t.getEstado() != EstadoEntrega.ENTREGADA) {
                    activosPorTipo++;
                }
            }
            if (activosPorTipo >= 10) {
                throw new ValidacionException("Capacidad maxima alcanzada: ya existen 10 " + nuevo.getTipo() + "s pendientes de entrega.");
            }
        }

        clienteDAO.guardarOActualizar(nuevo.getCliente());
        transporteDAO.insertar(nuevo);
    }

    public void actualizarTransporte(MedioTransporte editado) throws PersistenciaException, ValidacionException {
        MedioTransporte anterior = transporteDAO.buscarPorCodigo(editado.getCodigo());
        if (anterior == null) {
            throw new ValidacionException("No existe el registro con codigo " + editado.getCodigo() + ".");
        }

        List<MedioTransporte> actuales = transporteDAO.obtenerTodos();

        // Si se cambia el cliente asociado, validar que no supere el limite de 5
        if (!anterior.getCliente().getRut().equalsIgnoreCase(editado.getCliente().getRut())) {
            int cantidadCliente = 0;
            for (MedioTransporte t : actuales) {
                if (t.getCliente().getRut().equalsIgnoreCase(editado.getCliente().getRut())) {
                    cantidadCliente++;
                }
            }
            if (cantidadCliente >= 5) {
                throw new ValidacionException("El cliente seleccionado ya alcanzo el maximo de 5 transportes.");
            }
        }

        // Validar capacidad maxima de 10 unidades no entregadas por tipo
        if (editado.getEstado() != EstadoEntrega.ENTREGADA) {
            int activosPorTipo = 0;
            for (MedioTransporte t : actuales) {
                if (!t.getCodigo().equalsIgnoreCase(editado.getCodigo())
                        && t.getTipo().equalsIgnoreCase(editado.getTipo())
                        && t.getEstado() != EstadoEntrega.ENTREGADA) {
                    activosPorTipo++;
                }
            }
            if (activosPorTipo >= 10) {
                throw new ValidacionException("Capacidad maxima alcanzada: ya existen 10 " + editado.getTipo() + "s pendientes de entrega.");
            }
        }

        clienteDAO.guardarOActualizar(editado.getCliente());
        transporteDAO.actualizar(editado);
    }

    public void eliminarTransporte(String codigo) throws PersistenciaException {
        transporteDAO.eliminar(codigo);
    }
}
