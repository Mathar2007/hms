public abstract class Patient implements HasId {
    private int id;
    private String name;
    private int age;
    private String illness;

    public Patient(int id, String name, int age, String illness) {
        if (id <= 0) {
            throw new IllegalArgumentException("Patient ID must be a positive number.");
        }
        this.id = id;
        updateDetails(name, age, illness);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getIllness() { return illness; }

    public final void updateDetails(String name, int age, String illness) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Patient name cannot be empty.");
        if (age < 0 || age > 150)
            throw new IllegalArgumentException("Patient age must be between 0 and 150.");
        if (illness == null || illness.trim().isEmpty())
            throw new IllegalArgumentException("Illness description cannot be empty.");
        this.name = name.trim();
        this.age = age;
        this.illness = illness.trim();
    }

    // Each patient type overrides these methods.
    public void displayPatientDetails() {
        System.out.println("ID: " + id + " | Name: " + name + " | Age: " + age + " | Illness: " + illness);
    }

    public abstract int calculateTreatmentPriority();

    public abstract String getCategory();

    public abstract String toFileString();

    public boolean isEmergency() {
        return false;
    }

    protected String baseFileString() {
        return id + "|" + name + "|" + age + "|" + illness;
    }

    @Override
    public String toString() {
        return "[" + getCategory() + "] ID " + id + " - " + name + " (" + illness + ")";
    }
}

class RegularPatient extends Patient {

    public RegularPatient(int id, String name, int age, String illness) {
        super(id, name, age, illness);
    }

    @Override
    public void displayPatientDetails() {
        System.out.print("[Regular]   ");
        super.displayPatientDetails();
    }

    @Override
    public int calculateTreatmentPriority() {
        if (getAge() <= 5 || getAge() >= 60) {
            return 2;
        }
        return 1;
    }

    @Override
    public String getCategory() {
        return "Regular";
    }

    @Override
    public String toFileString() {
        return "R|" + baseFileString();
    }
}

class EmergencyPatient extends Patient {

    private int emergencyLevel;

    public EmergencyPatient(int id, String name, int age, String illness, int emergencyLevel) {
        super(id, name, age, illness);
        setEmergencyLevel(emergencyLevel);
    }

    public int getEmergencyLevel() {
        return emergencyLevel;
    }

    public void setEmergencyLevel(int level) {
        if (level < 1 || level > 5)
            throw new IllegalArgumentException("Emergency level must be between 1 and 5.");
        this.emergencyLevel = level;
    }

    @Override
    public void displayPatientDetails() {
        System.out.print("[EMERGENCY] ");
        super.displayPatientDetails();
        System.out.println("            Emergency level: " + emergencyLevel);
    }

    @Override
    public int calculateTreatmentPriority() {
        return emergencyLevel * 10;
    }

    @Override
    public boolean isEmergency() {
        return true;
    }

    @Override
    public String getCategory() {
        return "Emergency";
    }

    @Override
    public String toFileString() {
        return "E|" + baseFileString() + "|" + emergencyLevel;
    }
}
