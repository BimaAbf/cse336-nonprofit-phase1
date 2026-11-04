package nonprofit.model;

import java.io.Serializable;

/** Base class of every stored record (MVC: Model). The repository assigns the id. */
public abstract class Entity implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }
}
