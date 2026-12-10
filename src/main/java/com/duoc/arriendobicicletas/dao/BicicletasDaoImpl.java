package com.duoc.arriendobicicletas.dao;

import com.duoc.arriendobicicletas.database.ConexionDB;
import com.duoc.arriendobicicletas.model.Bicicleta;
import com.duoc.arriendobicicletas.model.BicicletaElectrica;
import com.duoc.arriendobicicletas.model.BicicletaMontana;
import com.duoc.arriendobicicletas.model.BicicletaRuta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BicicletasDaoImpl implements BicicletasDao {

    private static final String LISTAR = "SELECT "
            + "id, usada, descripcion, anioFabricacion, precioDia, "
            + "tieneSuspension, tipoMontana, esElectrica, tipoRuta, "
            + "tipoMotor, incluyeCargador, autonomiaKm, capacidadBateriaWh, tipoBicicleta "
            + "FROM bicicletas ORDER BY id ASC";

    private static final String CREAR = "INSERT INTO bicicletas "
            + "(usada, descripcion, anioFabricacion, precioDia, tieneSuspension, tipoMontana, "
            + "esElectrica, tipoRuta, tipoMotor, incluyeCargador, autonomiaKm, capacidadBateriaWh, tipoBicicleta) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String ACTUALIZAR = "UPDATE bicicletas SET "
            + "usada = ?, descripcion = ?, anioFabricacion = ?, precioDia = ?, "
            + "tieneSuspension = ?, tipoMontana = ?, esElectrica = ?, tipoRuta = ?, "
            + "tipoMotor = ?, incluyeCargador = ?, autonomiaKm = ?, capacidadBateriaWh = ?, tipoBicicleta = ? "
            + "WHERE id = ?";

    private static final String ELIMINAR = "DELETE FROM bicicletas WHERE id = ?";

    private static final String BUSCAR_POR_ID = "SELECT "
            + "id, usada, descripcion, anioFabricacion, precioDia, "
            + "tieneSuspension, tipoMontana, esElectrica, tipoRuta, "
            + "tipoMotor, incluyeCargador, autonomiaKm, capacidadBateriaWh, tipoBicicleta "
            + "FROM bicicletas WHERE id = ?";

    @Override
    public List<Bicicleta> obtenerBicicletas() throws BicicletasDaoException {
        List<Bicicleta> listado = new ArrayList<>();
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Bicicleta b = mapearBicicleta(rs);
                if (b != null) {
                    listado.add(b);
                }
            }
        } catch (SQLException ex) {
            throw new BicicletasDaoException("Error SQL al listar: " + ex.getMessage());
        }
        return listado;
    }

    @Override
    public Bicicleta obtenerBicicletaPorId(Long id) throws BicicletasDaoException {
        Bicicleta b = null;
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(BUSCAR_POR_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    b = mapearBicicleta(rs);
                }
            }
        } catch (SQLException ex) {
            throw new BicicletasDaoException("Error SQL al buscar por ID: " + ex.getMessage());
        }
        return b;
    }

    private Bicicleta mapearBicicleta(ResultSet rs) throws SQLException {
        String tipoBicicleta = rs.getString("tipoBicicleta");
        long id = rs.getLong("id");
        boolean usada = rs.getBoolean("usada");
        String descripcion = rs.getString("descripcion");
        int anioFabricacion = rs.getInt("anioFabricacion");
        double precioDia = rs.getDouble("precioDia");

        if ("montana".equals(tipoBicicleta)) {
            boolean tieneSuspension = rs.getBoolean("tieneSuspension");
            String tipoMontana = rs.getString("tipoMontana");
            return new BicicletaMontana(id, usada, descripcion, anioFabricacion, precioDia, tieneSuspension, tipoMontana);
        } else if ("ruta".equals(tipoBicicleta)) {
            boolean esElectrica = rs.getBoolean("esElectrica");
            String tipoRuta = rs.getString("tipoRuta");
            return new BicicletaRuta(id, usada, descripcion, anioFabricacion, precioDia, esElectrica, tipoRuta);
        } else if ("electrica".equals(tipoBicicleta)) {
            String tipoMotor = rs.getString("tipoMotor");
            boolean incluyeCargador = rs.getBoolean("incluyeCargador");
            int autonomiaKm = rs.getInt("autonomiaKm");
            double capacidadBateriaWh = rs.getDouble("capacidadBateriaWh");
            return new BicicletaElectrica(id, usada, descripcion, anioFabricacion, precioDia,
                    tipoMotor, incluyeCargador, autonomiaKm, capacidadBateriaWh);
        }
        return null;
    }

    @Override
    public void crearBicicleta(Bicicleta bicicleta) throws BicicletasDaoException {
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(CREAR)) {
            configurarParametros(ps, bicicleta);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new BicicletasDaoException("Error SQL al crear: " + ex.getMessage());
        }
    }

    @Override
    public void actualizarBicicleta(Long id, Bicicleta bicicleta) throws BicicletasDaoException {
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(ACTUALIZAR)) {
            configurarParametros(ps, bicicleta);
            ps.setLong(14, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new BicicletasDaoException("Error SQL al actualizar: " + ex.getMessage());
        }
    }

    private void configurarParametros(PreparedStatement ps, Bicicleta bicicleta) throws SQLException {
        ps.setBoolean(1, bicicleta.isUsada());
        ps.setString(2, bicicleta.getDescripcion());
        ps.setInt(3, bicicleta.getAnioFabricacion());
        ps.setDouble(4, bicicleta.getPrecioDia());

        if (bicicleta instanceof BicicletaMontana bm) {
            ps.setBoolean(5, bm.isTieneSuspension());
            ps.setString(6, bm.getTipoMontana());
            ps.setBoolean(7, false);
            ps.setString(8, null);
            ps.setString(9, null);
            ps.setBoolean(10, false);
            ps.setObject(11, null);
            ps.setObject(12, null);
            ps.setString(13, "montana");
        } else if (bicicleta instanceof BicicletaRuta br) {
            ps.setBoolean(5, false);
            ps.setString(6, null);
            ps.setBoolean(7, br.isEsElectrica());
            ps.setString(8, br.getTipoRuta());
            ps.setString(9, null);
            ps.setBoolean(10, false);
            ps.setObject(11, null);
            ps.setObject(12, null);
            ps.setString(13, "ruta");
        } else if (bicicleta instanceof BicicletaElectrica be) {
            ps.setBoolean(5, false);
            ps.setString(6, null);
            ps.setBoolean(7, true);
            ps.setString(8, null);
            ps.setString(9, be.getTipoMotor());
            ps.setBoolean(10, be.isIncluyeCargador());
            ps.setInt(11, be.getAutonomiaKm());
            ps.setDouble(12, be.getCapacidadBateriaWh());
            ps.setString(13, "electrica");
        }
    }

    @Override
    public void eliminarBicicletaPorId(Long id) throws BicicletasDaoException {
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(ELIMINAR)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new BicicletasDaoException("Error SQL al eliminar: " + ex.getMessage());
        }
    }
}