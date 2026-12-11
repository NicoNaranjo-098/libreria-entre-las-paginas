package cl.duoc.libreria.dao;

import cl.duoc.libreria.model.Cliente;
import java.util.List;

public interface ClienteDAO {

    List<Cliente> obtenerTodos() throws PersistenciaException;

    void insertar(Cliente cliente) throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;
}