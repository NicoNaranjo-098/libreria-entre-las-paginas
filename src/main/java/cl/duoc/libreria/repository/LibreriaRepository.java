package cl.duoc.libreria.repository;

import cl.duoc.libreria.dao.ClienteDAO;
import cl.duoc.libreria.dao.PedidoDAO;
import cl.duoc.libreria.dao.PersistenciaException;
import cl.duoc.libreria.model.Avanzable;
import cl.duoc.libreria.model.Cliente;
import cl.duoc.libreria.model.PedidoLibro;
import java.util.ArrayList;
import java.util.List;

public class LibreriaRepository {

    private final PedidoDAO pedidoDAO;
    private final ClienteDAO clienteDAO;
    private final List<PedidoLibro> pedidos;
    private final List<Cliente> clientes;

    public LibreriaRepository(PedidoDAO pedidoDAO, ClienteDAO clienteDAO) {
        this.pedidoDAO = pedidoDAO;
        this.clienteDAO = clienteDAO;
        this.pedidos = new ArrayList<>();
        this.clientes = new ArrayList<>();
    }

    public List<PedidoLibro> obtenerPedidos() throws PersistenciaException {
        pedidos.clear();
        pedidos.addAll(pedidoDAO.obtenerTodos());
        return new ArrayList<>(pedidos);
    }

    public List<Cliente> obtenerClientes() throws PersistenciaException {
        clientes.clear();
        clientes.addAll(clienteDAO.obtenerTodos());
        return new ArrayList<>(clientes);
    }

    public void registrarCliente(Cliente cliente) throws PersistenciaException {
        if (clienteDAO.existeCodigo(cliente.getCodigo())) {
            throw new IllegalArgumentException("Ya existe un cliente registrado con el código " + cliente.getCodigo() + ".");
        }
        clienteDAO.insertar(cliente);
        clientes.add(cliente);
    }

    public void registrarPedido(PedidoLibro pedido) throws PersistenciaException {
        if (pedidoDAO.existeCodigo(pedido.getCodigo())) {
            throw new IllegalArgumentException("Ya existe un pedido registrado con el código " + pedido.getCodigo() + ".");
        }
        pedidoDAO.insertar(pedido);
        pedidos.add(pedido);
    }

    public void actualizarPedido(PedidoLibro pedido) throws PersistenciaException {
        pedidoDAO.actualizar(pedido);
        for (int i = 0; i < pedidos.size(); i++) {
            if (pedidos.get(i).getId() == pedido.getId()) {
                pedidos.set(i, pedido);
                break;
            }
        }
    }

    public void avanzarEstadoPedido(PedidoLibro pedido) throws PersistenciaException {
        if (pedido instanceof Avanzable avanzable) {
            avanzable.avanzarEstado();
            actualizarPedido(pedido);
        }
    }

    public void eliminarPedido(PedidoLibro pedido) throws PersistenciaException {
        pedidoDAO.eliminar(pedido.getId());
        for (int i = 0; i < pedidos.size(); i++) {
            if (pedidos.get(i).getId() == pedido.getId()) {
                pedidos.remove(i);
                break;
            }
        }
    }


    public List<PedidoLibro> buscarPedidos(String criterio) {
        if (criterio == null || criterio.trim().isEmpty()) {
            return new ArrayList<>(pedidos);
        }
        String filtro = criterio.trim().toLowerCase();
        List<PedidoLibro> resultado = new ArrayList<>();

        for (PedidoLibro pedido : pedidos) {
            boolean coincideCodigo = pedido.getCodigo().toLowerCase().contains(filtro);
            boolean coincideNombreCliente = pedido.getCliente().getNombre().toLowerCase().contains(filtro);
            boolean coincideCodigoCliente = pedido.getCliente().getCodigo().toLowerCase().contains(filtro);

            if (coincideCodigo || coincideNombreCliente || coincideCodigoCliente) {
                resultado.add(pedido);
            }
        }
        return resultado;
    }


    public List<PedidoLibro> buscarPedidos(String criterio, String tipo) {
        List<PedidoLibro> filtradosPorTexto = buscarPedidos(criterio);
        if (tipo == null || tipo.trim().isEmpty() || "Todos".equalsIgnoreCase(tipo)) {
            return filtradosPorTexto;
        }
        List<PedidoLibro> resultado = new ArrayList<>();
        for (PedidoLibro pedido : filtradosPorTexto) {
            if (pedido.getTipo().equalsIgnoreCase(tipo)) {
                resultado.add(pedido);
            }
        }
        return resultado;
    }
}