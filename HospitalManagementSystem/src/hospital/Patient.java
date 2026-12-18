package hospital;

public class Patient {
    private final String patientId;
    private String name;
    private int age;
    private int emergencyLevel;

    public Patient(String patientId, String name, int age, int emergencyLevel) throws InvalidDataException {
        this.patientId = Validator.id(patientId, "Patient ID");
        this.name = Validator.text(name, "Patient name");
        this.age = Validator.age(age);
        this.emergencyLevel = Validator.emergencyLevel(emergencyLevel);
    }

    public String getPatientId() {
        return patientId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public int getEmergencyLevel() {
        return emergencyLevel;
    }

    public void setName(String name) throws InvalidDataException {
        this.name = Validator.text(name, "Patient name");
    }

    public void setAge(int age) throws InvalidDataException {
        this.age = Validator.age(age);
    }

    public void setEmergencyLevel(int emergencyLevel) throws InvalidDataException {
        this.emergencyLevel = Validator.emergencyLevel(emergencyLevel);
    }

    public String toRecord() {
        return "PAT|" + patientId + "|" + name + "|" + age + "|" + emergencyLevel;
    }
}
