package hospital;

import java.util.HashMap;
import java.util.Map;

public class Ward {
    private final String wardName;
    private final int capacity;
    private final Map<String, Doctor> doctors = new HashMap<>();
    private final Map<String, Patient> patients = new HashMap<>();
    private final Map<String, String> patientToDoctorId = new HashMap<>();

    public Ward(String wardName, int capacity) throws InvalidDataException {
        this.wardName = Validator.text(wardName, "Ward name");
        if (capacity <= 0) {
            throw new InvalidDataException("Ward capacity must be greater than 0.");
        }
        this.capacity = capacity;
    }
}

