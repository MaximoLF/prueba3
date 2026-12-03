package com.duoc.arriendobicicletas.repository;

import com.duoc.arriendobicicletas.dao.BicicletasDao;
import com.duoc.arriendobicicletas.dao.BicicletasDaoException;
import com.duoc.arriendobicicletas.dao.BicicletasDaoImpl;
import com.duoc.arriendobicicletas.model.Bicicleta;
import java.util.List;

public class BicicletasRepositoryImpl implements BicicletasRepository {
    BicicletasDao dao;

    public BicicletasRepositoryImpl() {
        this.dao = new BicicletasDaoImpl();
    }

    @Override
    public List<Bicicleta> obtenerBicicletas() throws BicicletasDaoException {
        return this.dao.obtenerBicicletas();
    }

    @Override
    public Bicicleta obtenerBicicletaPorId(Long id) throws BicicletasDaoException {
        return this.dao.obtenerBicicletaPorId(id);
    }

    @Override
    public void crearBicicleta(Bicicleta bicicleta) throws BicicletasDaoException {
        this.dao.crearBicicleta(bicicleta);
    }

    @Override
    public void actualizarBicicleta(Long id, Bicicleta bicicleta) throws BicicletasDaoException {
        this.dao.actualizarBicicleta(id, bicicleta);
    }

    @Override
    public void eliminarBicicletaPorId(Long id) throws BicicletasDaoException {
        this.dao.eliminarBicicletaPorId(id);
    }
}