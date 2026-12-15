package cl.duoc.youride.dao;

import cl.duoc.youride.model.Cliente;
import java.util.List;

public interface ClienteDAO {
    List<Cliente> obtenerTodos() throws PersistenciaException;
    Cliente buscarPorRut(String rut) throws PersistenciaException;
    void guardarOActualizar(Cliente cliente) throws PersistenciaException;
}
