package nonprofit.model.repository;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import nonprofit.core.NotFoundException;
import nonprofit.model.Entity;

/**
 * In-memory table of one entity type (MVC: Model). Every change is saved to disk by the
 * DataStore. Reads return copies, like rows read from a database, so a half-edited form can
 * never change the stored record before it is validated and saved.
 */
public class Repository<T extends Entity> implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String name;
    private final Map<Long, T> rows = new LinkedHashMap<>();
    private long nextId = 1;
    private transient Runnable onChange = () -> { };

    public Repository(String name) {
        this.name = name;
    }

    void onChange(Runnable listener) {
        this.onChange = listener;
    }

    public synchronized T add(T entity) {
        entity.setId(nextId++);
        rows.put(entity.getId(), copy(entity));
        onChange.run();
        return entity;
    }

    public synchronized void update(T entity) {
        if (!rows.containsKey(entity.getId())) {
            throw new NotFoundException(name + " #" + entity.getId() + " does not exist");
        }
        rows.put(entity.getId(), copy(entity));
        onChange.run();
    }

    public synchronized void delete(long id) {
        if (rows.remove(id) == null) {
            throw new NotFoundException(name + " #" + id + " does not exist");
        }
        onChange.run();
    }

    /** Put a deleted row back with its old id (used to undo a delete). */
    public synchronized void restore(T entity) {
        if (entity.getId() <= 0 || rows.containsKey(entity.getId())) {
            throw new IllegalStateException(name + " #" + entity.getId() + " cannot be restored");
        }
        rows.put(entity.getId(), copy(entity));
        nextId = Math.max(nextId, entity.getId() + 1);
        onChange.run();
    }

    public synchronized void deleteWhere(Predicate<T> condition) {
        if (rows.values().removeIf(condition)) {
            onChange.run();
        }
    }

    public synchronized T get(long id) {
        T entity = rows.get(id);
        if (entity == null) {
            throw new NotFoundException(name + " #" + id + " does not exist");
        }
        return copy(entity);
    }

    public synchronized List<T> all() {
        List<T> result = new ArrayList<>();
        rows.values().forEach(row -> result.add(copy(row)));
        return result;
    }

    public List<T> all(Comparator<T> order) {
        List<T> result = all();
        result.sort(order);
        return result;
    }

    public List<T> where(Predicate<T> condition) {
        return all().stream().filter(condition).toList();
    }

    public synchronized boolean any(Predicate<T> condition) {
        return rows.values().stream().anyMatch(condition);
    }

    public synchronized int count() {
        return rows.size();
    }

    @SuppressWarnings("unchecked")
    private static <E extends Serializable> E copy(E original) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
                out.writeObject(original);
            }
            try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
                return (E) in.readObject();
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Cannot copy " + original, e);
        }
    }
}
