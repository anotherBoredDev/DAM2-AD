package es.iesluisbraille.accesodatos;

import es.iesluisbraille.accesodatos.almacenamiento.Almacenamiento;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class AlmacenamientoEnMemoria<T> implements Almacenamiento<T> {
    private final List<T> entidades;
    private List<T> ultimaColeccionGuardada = List.of();
    private int vecesGuardadaColeccion;

    public AlmacenamientoEnMemoria(Collection<T> entidadesIniciales) {
        this.entidades = new ArrayList<>(entidadesIniciales);
    }

    @Override
    public void guardar(T entidad) {
        entidades.add(entidad);
    }

    @Override
    public void guardarTodos(Collection<T> entidades) {
        ultimaColeccionGuardada = new ArrayList<>(entidades);
        this.entidades.clear();
        this.entidades.addAll(entidades);
        vecesGuardadaColeccion++;
    }

    @Override
    public Collection<T> obtenerTodos() {
        return new ArrayList<>(entidades);
    }

    public List<T> ultimaColeccionGuardada() {
        return ultimaColeccionGuardada;
    }

    public int vecesGuardadaColeccion() {
        return vecesGuardadaColeccion;
    }
}
