package org.example.dao.memoria;

import org.example.dao.CrudDAO;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

/**
 * Base dei DAO della versione demo: gli oggetti restano solo in RAM
 * e spariscono alla chiusura dell'applicazione.
 */
public abstract class MemoriaDAO<T> implements CrudDAO<T> {
    private final Map<Integer, T> elementi = new LinkedHashMap<>();
    private final ToIntFunction<T> estraiId;
    private int ultimoId = 0;

    protected MemoriaDAO(ToIntFunction<T> estraiId) {
        this.estraiId = estraiId;
    }

    @Override
    public int nuovoId() {
        ultimoId++;
        return ultimoId;
    }

    @Override
    public void salva(T elemento) {
        int id = estraiId.applyAsInt(elemento);
        elementi.put(id, elemento);
        ultimoId = Math.max(ultimoId, id);
    }

    @Override
    public Optional<T> trova(int id) {
        return Optional.ofNullable(elementi.get(id));
    }

    @Override
    public void elimina(int id) {
        elementi.remove(id);
    }

    protected List<T> filtra(Predicate<T> condizione) {
        return elementi.values().stream().filter(condizione).toList();
    }
}
