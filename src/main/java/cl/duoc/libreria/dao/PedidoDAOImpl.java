package cl.duoc.libreria.dao;

import cl.duoc.libreria.conexion.ConexionBD;
import cl.duoc.libreria.model.Cliente;
import cl.duoc.libreria.model.EdicionEspecial;
import cl.duoc.libreria.model.LibroImpreso;
import cl.duoc.libreria.model.PedidoLibro;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAOImpl implements PedidoDAO {

    private static final int TIPO_LIBRO_IMPRESO = 1;
    private static final int TIPO_EDICION_ESPECIAL = 2;

    @Override
    public List<PedidoLibro> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT p.id, p.codigo, p.id_tipo, p.titulo, p.autor,
                       p.cantidad_paginas, p.estado,
                       p.tipo_tapa, p.formato, p.numero_edicion, p.incluye_ilustraciones,
                       c.id_cliente, c.codigo AS codigo_cliente, c.nombre AS nombre_cliente,
                       c.telefono AS telefono_cliente, c.correo AS correo_cliente
                FROM pedido_libro p
                INNER JOIN cliente c ON p.id_cliente = c.id_cliente
                ORDER BY p.id
                """;

        List<PedidoLibro> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("codigo_cliente"),
                        rs.getString("nombre_cliente"),
                        rs.getString("telefono_cliente"),
                        rs.getString("correo_cliente")
                );
                cliente.setId(rs.getInt("id_cliente"));

                int id = rs.getInt("id");
                int idTipo = rs.getInt("id_tipo");
                String codigo = rs.getString("codigo");
                String titulo = rs.getString("titulo");
                String autor = rs.getString("autor");
                int cantidadPaginas = rs.getInt("cantidad_paginas");
                String estado = rs.getString("estado");

                PedidoLibro pedido;
                if (idTipo == TIPO_LIBRO_IMPRESO) {
                    pedido = new LibroImpreso(
                            codigo,
                            titulo,
                            autor,
                            cantidadPaginas,
                            estado,
                            cliente,
                            rs.getString("tipo_tapa"),
                            rs.getString("formato")
                    );
                } else {
                    pedido = new EdicionEspecial(
                            codigo,
                            titulo,
                            autor,
                            cantidadPaginas,
                            estado,
                            cliente,
                            rs.getInt("numero_edicion"),
                            rs.getBoolean("incluye_ilustraciones")
                    );
                }

                pedido.setId(id);
                lista.add(pedido);
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de pedidos desde la base de datos.", e);
        }
    }

    @Override
    public void insertar(PedidoLibro pedido) throws PersistenciaException {
        String sql = """
                INSERT INTO pedido_libro (codigo, id_tipo, id_cliente, titulo, autor,
                                          cantidad_paginas, estado, tipo_tapa, formato,
                                          numero_edicion, incluye_ilustraciones)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (pedido instanceof LibroImpreso libroImpreso) {
                ps.setString(1, libroImpreso.getCodigo());
                ps.setInt(2, TIPO_LIBRO_IMPRESO);
                ps.setInt(3, libroImpreso.getCliente().getId());
                ps.setString(4, libroImpreso.getTitulo());
                ps.setString(5, libroImpreso.getAutor());
                ps.setInt(6, libroImpreso.getCantidadPaginas());
                ps.setString(7, libroImpreso.getEstado());
                ps.setString(8, libroImpreso.getTipoTapa());
                ps.setString(9, libroImpreso.getFormato());
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.BOOLEAN);
            } else if (pedido instanceof EdicionEspecial edicionEspecial) {
                ps.setString(1, edicionEspecial.getCodigo());
                ps.setInt(2, TIPO_EDICION_ESPECIAL);
                ps.setInt(3, edicionEspecial.getCliente().getId());
                ps.setString(4, edicionEspecial.getTitulo());
                ps.setString(5, edicionEspecial.getAutor());
                ps.setInt(6, edicionEspecial.getCantidadPaginas());
                ps.setString(7, edicionEspecial.getEstado());
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.VARCHAR);
                ps.setInt(10, edicionEspecial.getNumeroEdicion());
                ps.setBoolean(11, edicionEspecial.isIncluyeIlustraciones());
            }

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new PersistenciaException("No se insertó ningún pedido en la base de datos.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    pedido.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el identificador generado del pedido.");
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el pedido en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(PedidoLibro pedido) throws PersistenciaException {
        String sql = """
                UPDATE pedido_libro
                SET id_tipo = ?, id_cliente = ?, titulo = ?, autor = ?,
                    cantidad_paginas = ?, estado = ?, tipo_tapa = ?, formato = ?,
                    numero_edicion = ?, incluye_ilustraciones = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (pedido instanceof LibroImpreso libroImpreso) {
                ps.setInt(1, TIPO_LIBRO_IMPRESO);
                ps.setInt(2, libroImpreso.getCliente().getId());
                ps.setString(3, libroImpreso.getTitulo());
                ps.setString(4, libroImpreso.getAutor());
                ps.setInt(5, libroImpreso.getCantidadPaginas());
                ps.setString(6, libroImpreso.getEstado());
                ps.setString(7, libroImpreso.getTipoTapa());
                ps.setString(8, libroImpreso.getFormato());
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.BOOLEAN);
            } else if (pedido instanceof EdicionEspecial edicionEspecial) {
                ps.setInt(1, TIPO_EDICION_ESPECIAL);
                ps.setInt(2, edicionEspecial.getCliente().getId());
                ps.setString(3, edicionEspecial.getTitulo());
                ps.setString(4, edicionEspecial.getAutor());
                ps.setInt(5, edicionEspecial.getCantidadPaginas());
                ps.setString(6, edicionEspecial.getEstado());
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.VARCHAR);
                ps.setInt(9, edicionEspecial.getNumeroEdicion());
                ps.setBoolean(10, edicionEspecial.isIncluyeIlustraciones());
            }

            ps.setInt(11, pedido.getId());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new PersistenciaException("No se encontró el pedido a actualizar en la base de datos.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar los datos del pedido.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM pedido_libro WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new PersistenciaException("No se encontró el pedido a eliminar en la base de datos.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el pedido.", e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM pedido_libro WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo.trim().toUpperCase());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
                return false;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible verificar el código del pedido.", e);
        }
    }
}