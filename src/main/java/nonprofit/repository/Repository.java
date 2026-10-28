package nonprofit.repository;

import java.util.ArrayList;
import java.util.List;
import nonprofit.core.DomainException;
import nonprofit.model.Entity;

/** In-memory store for one kind of record. */
public class Repository<T extends Entity> {
    private List<T> items = new ArrayList<T>();
    private long nextId = 1;

    public T add(T e) {
        e.id = nextId;
        nextId++;
        items.add(e);
        return e;
    }

    public void update(T e) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).id == e.id) {
                items.set(i, e);
                return;
            }
        }
        throw new DomainException("Record not found");
    }

    public void delete(long id) {
        items.remove(get(id));
    }

    public T get(long id) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).id == id) {
                return items.get(i);
            }
        }
        throw new DomainException("Record not found");
    }

    public List<T> all() {
        return new ArrayList<T>(items);
    }
}
