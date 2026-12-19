import java.util.ArrayList;
import java.util.List;

// One repository can store any type that has an ID.
public class HospitalRepository<T extends HasId> {

    private final List<T> items = new ArrayList<>();
    private final String label;

    public HospitalRepository(String label) {
        this.label = label;
    }

    public void add(T item) throws DuplicateIdException {
        if (item == null) {
            throw new IllegalArgumentException(label + " cannot be null.");
        }
        if (search(item.getId()) != null) {
            throw new DuplicateIdException(label + " with ID " + item.getId() + " already exists.");
        }
        items.add(item);
    }

    public boolean remove(int id) {
        T item = search(id);
        if (item == null) {
            return false;
        }
        items.remove(item);
        return true;
    }

    public T search(int id) {
        for (T item : items) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    public List<T> getAll() {
        return new ArrayList<>(items);
    }

    public int count() {
        return items.size();
    }

    public void displayAll() {
        if (items.isEmpty()) {
            System.out.println("  (no " + label.toLowerCase() + "s stored)");
            return;
        }
        for (T item : items) {
            System.out.println("  " + item);
        }
    }
}
