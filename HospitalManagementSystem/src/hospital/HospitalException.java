package hospital;

public class HospitalException extends Exception {
    public HospitalException(String message) {
        super(message);
    }
}

class InvalidDataException extends HospitalException {
    public InvalidDataException(String message) {
        super(message);
    }
}
