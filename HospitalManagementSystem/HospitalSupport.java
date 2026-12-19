// Classes with IDs can be stored in HospitalRepository.
interface HasId {
    int getId();
}

// Hospital and Ward both let us search for a patient.
interface Searchable {
    Patient searchById(int id);
}

// FileManager uses this interface to save and load data.
interface Recordable {
    void save();
    void load();
}

class HospitalException extends Exception {
    public HospitalException(String message) {
        super(message);
    }
}

class DuplicateIdException extends HospitalException {
    public DuplicateIdException(String message) {
        super(message);
    }
}

class WardFullException extends HospitalException {
    public WardFullException(String message) {
        super(message);
    }
}

class NotFoundException extends HospitalException {
    public NotFoundException(String message) {
        super(message);
    }
}
