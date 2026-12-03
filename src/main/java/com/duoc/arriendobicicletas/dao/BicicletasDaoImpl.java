package com.duoc.arriendobicicletas.dao;

import com.duoc.arriendobicicletas.database.ConexionDB;
import com.duoc.arriendobicicletas.model.Bicicleta;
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
            + "tieneSuspension, tipoMontana, esElectrica, tipoRuta, tipoBicicleta "
            + "FROM bicicletas";

    private static final String CREAR = "INSERT INTO bicicletas "
            + "(usada, descripcion, anioFabricacion, precioDia, tieneSuspension, tipoMontana, esElectrica, tipoRuta, tipoBicicleta) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String ACTUALIZAR = "UPDATE bicicletas SET "
            + "usada = ?, descripcion = ?, anioFabricacion = ?, precioDia = ?, "
            + "tieneSuspension = ?, tipoMontana = ?, esElectrica = ?, tipoRuta = ?, tipoBicicleta = ? "
            + "WHERE id = ?";

    private static final String ELIMINAR = "DELETE FROM bicicletas WHERE id = ?";

    private static final String BUSCAR_POR_ID = "SELECT "
            + "id, usada, descripcion, anioFabricacion, precioDia, "
            + "tieneSuspension, tipoMontana, esElectrica, tipoRuta, tipoBicicleta "
            + "FROM bicicletas WHERE id = ?";

    @Override
    public List<Bicicleta> obtenerBicicletas() throws BicicletasDaoException {
        List<Bicicleta> listado = new ArrayList<>();
        try {
            Connection con = ConexionDB.obtenerConexion();
            PreparedStatement ps = con.prepareStatement(LISTAR);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String tipoBicicleta = rs.getString("tipoBicicleta");
                long id = rs.getLong("id");
                boolean usada = rs.getBoolean("usada");
                String descripcion = rs.getString("descripcion");
                int anioFabricacion = rs.getInt("anioFabricacion");
                double precioDia = rs.getDouble("precioDia");

                if ("montana".equals(tipoBicicleta)) {
                    boolean tieneSuspension = rs.getBoolean("tieneSuspension");
                    String tipoMontana = rs.getString("tipoMontana");
                    listado.add(new BicicletaMontana(id, usada, descripcion, anioFabricacion, precioDia, tieneSuspension, tipoMontana));
                } else if ("ruta".equals(tipoBicicleta)) {
                    boolean esElectrica = rs.getBoolean("esElectrica");
                    String tipoRuta = rs.getString("tipoRuta");
                    listado.add(new BicicletaRuta(id, usada, descripcion, anioFabricacion, precioDia, esElectrica, tipoRuta));
                }
            }
        } catch (SQLException ex) {
            System.out.println("Error SQL: " + ex.getMessage());
            throw new BicicletasDaoException("Error SQL: " + ex.getMessage());
        }
        return listado;
    }

    @Override
    public Bicicleta obtenerBicicletaPorId(Long id) throws BicicletasDaoException {
        Bicicleta b = null;
        try {
            Connection con = ConexionDB.obtenerConexion();
            PreparedStatement ps = con.prepareStatement(BUSCAR_POR_ID);
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String tipoBicicleta = rs.getString("tipoBicicleta");
                long idBici = rs.getLong("id");
                boolean usada = rs.getBoolean("usada");
                String descripcion = rs.getString("descripcion");
                int anioFabricacion = rs.getInt("anioFabricacion");
                double precioDia = rs.getDouble("precioDia");

                if ("montana".equals(tipoBicicleta)) {
                    boolean tieneSuspension = rs.getBoolean("tieneSuspension");
                    String tipoMontana = rs.getString("tipoMontana");
                    b = new BicicletaMontana(idBici, usada, descripcion, anioFabricacion, precioDia, tieneSuspension, tipoMontana);
                } else if ("ruta".equals(tipoBicicleta)) {
                    boolean esElectrica = rs.getBoolean("esElectrica");
                    String tipoRuta = rs.getString("tipoRuta");
                    b = new BicicletaRuta(idBici, usada, descripcion, anioFabricacion, precioDia, esElectrica, tipoRuta);
                }
            }
        } catch (SQLException ex) {
            System.out.println("Error SQL: " + ex.getMessage());
            throw new BicicletasDaoException("Error SQL: " + ex.getMessage());
        }
        return b;
    }

    @Override
    public void crearBicicleta(Bicicleta bicicleta) throws BicicletasDaoException {
        try {
            Connection con = ConexionDB.obtenerConexion();
            PreparedStatement ps = con.prepareStatement(CREAR);

            if (bicicleta instanceof BicicletaMontana) {
                BicicletaMontana bm = (BicicletaMontana) bicicleta;
                ps.setBoolean(1, bm.isUsada());
                ps.setString(2, bm.getDescripcion());
                ps.setInt(3, bm.getAnioFabricacion());
                ps.setDouble(4, bm.getPrecioDia());
                ps.setBoolean(5, bm.isTieneSuspension());
                ps.setString(6, bm.getTipoMontana());
                ps.setBoolean(7, false);
                ps.setString(8, null);
                ps.setString(9, "montana");
                ps.executeUpdate();
            } else if (bicicleta instanceof BicicletaRuta) {
                BicicletaRuta br = (BicicletaRuta) bicicleta;
                ps.setBoolean(1, br.isUsada());
                ps.setString(2, br.getDescripcion());
                ps.setInt(3, br.getAnioFabricacion());
                ps.setDouble(4, br.getPrecioDia());
                ps.setBoolean(5, false);
                ps.setString(6, null);
                ps.setBoolean(7, br.isEsElectrica());
                ps.setString(8, br.getTipoRuta());
                ps.setString(9, "ruta");
                ps.executeUpdate();
            }
        } catch (SQLException ex) {
            System.out.println("Error SQL: " + ex.getMessage());
            throw new BicicletasDaoException("Error SQL: " + ex.getMessage());
        }
    }

    @Override
    public void actualizarBicicleta(Long id, Bicicleta bicicleta) throws BicicletasDaoException {
        try {
            Connection con = ConexionDB.obtenerConexion();
            PreparedStatement ps = con.prepareStatement(ACTUALIZAR);

            if (bicicleta instanceof BicicletaMontana) {
                BicicletaMontana bm = (BicicletaMontana) bicicleta;
                ps.setBoolean(1, bm.isUsada());
                ps.setString(2, bm.getDescripcion());
                ps.setInt(3, bm.getAnioFabricacion());
                ps.setDouble(4, bm.getPrecioDia());
                ps.setBoolean(5, bm.isTieneSuspension());
                ps.setString(6, bm.getTipoMontana());
                ps.setBoolean(7, false);
                ps.setString(8, null);
                ps.setString(9, "montana");
                ps.setLong(10, id);
                ps.executeUpdate();
            } else if (bicicleta instanceof BicicletaRuta) {
                BicicletaRuta br = (BicicletaRuta) bicicleta;
                ps.setBoolean(1, br.isUsada());
                ps.setString(2, br.getDescripcion());
                ps.setInt(3, br.getAnioFabricacion());
                ps.setDouble(4, br.getPrecioDia());
                ps.setBoolean(5, false);
                ps.setString(6, null);
                ps.setBoolean(7, br.isEsElectrica());
                ps.setString(8, br.getTipoRuta());
                ps.setString(9, "ruta");
                ps.setLong(10, id);
                ps.executeUpdate();
            }
        } catch (SQLException ex) {
            System.out.println("Error SQL: " + ex.getMessage());
            throw new BicicletasDaoException("Error SQL: " + ex.getMessage());
        }
    }

    @Override
    public void eliminarBicicletaPorId(Long id) throws BicicletasDaoException {
        try {
            Connection con = ConexionDB.obtenerConexion();
            PreparedStatement ps = con.prepareStatement(ELIMINAR);
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Error SQL: " + ex.getMessage());
            throw new BicicletasDaoException("Error SQL: " + ex.getMessage());
        }
    }
}