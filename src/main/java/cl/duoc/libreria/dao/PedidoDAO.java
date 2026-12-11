package cl.duoc.libreria.dao;

import cl.duoc.libreria.model.PedidoLibro;
import java.util.List;

public interface PedidoDAO {

    List<PedidoLibro> obtenerTodos() throws PersistenciaException;

    void insertar(PedidoLibro pedido) throws PersistenciaException;

    void actualizar(PedidoLibro pedido) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;
}