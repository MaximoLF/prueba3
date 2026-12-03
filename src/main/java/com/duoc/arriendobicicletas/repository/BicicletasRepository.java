package com.duoc.arriendobicicletas.repository;

import com.duoc.arriendobicicletas.dao.BicicletasDaoException;
import com.duoc.arriendobicicletas.model.Bicicleta;
import java.util.List;

public interface BicicletasRepository {
    List<Bicicleta> obtenerBicicletas() throws BicicletasDaoException;
    Bicicleta obtenerBicicletaPorId(Long id) throws BicicletasDaoException;
    void crearBicicleta(Bicicleta bicicleta) throws BicicletasDaoException;
    void actualizarBicicleta(Long id, Bicicleta bicicleta) throws BicicletasDaoException;
    void eliminarBicicletaPorId(Long id) throws BicicletasDaoException;
}