package cl.duoc.libreria.dao;

import cl.duoc.libreria.conexion.ConexionBD;
import cl.duoc.libreria.model.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT id_cliente, codigo, nombre, telefono, correo
                FROM cliente
                ORDER BY nombre
                """;

        List<Cliente> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                );
                cliente.setId(rs.getInt("id_cliente"));
                lista.add(cliente);
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de clientes desde la base de datos.", e);
        }
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = """
                INSERT INTO cliente (codigo, nombre, telefono, correo)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getCodigo());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new PersistenciaException("No se insertó ningún registro de cliente en la base de datos.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    cliente.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el identificador generado del cliente.");
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el cliente en la base de datos.", e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM cliente WHERE codigo = ?";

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
            throw new PersistenciaException("No fue posible verificar el código del cliente.", e);
        }
    }
}