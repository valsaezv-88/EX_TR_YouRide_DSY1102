package cl.duoc.youride.dao;

import cl.duoc.youride.model.MedioTransporte;
import java.util.List;

public interface MedioTransporteDAO {
    List<MedioTransporte> obtenerTodos() throws PersistenciaException;
    MedioTransporte buscarPorCodigo(String codigo) throws PersistenciaException;
    void insertar(MedioTransporte transporte) throws PersistenciaException;
    void actualizar(MedioTransporte transporte) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
