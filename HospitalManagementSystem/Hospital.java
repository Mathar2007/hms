import java.util.ArrayList;
import java.util.List;

class Doctor implements HasId {
    private int id;
    private String name;
    private String specialization;

    public Doctor(int id, String name, String specialization) {
        if (id <= 0)
            throw new IllegalArgumentException("Doctor ID must be a positive number.");
        this.id = id;
        updateDetails(name, specialization);
    }

    public int getId()                { return id; }
    public String getName()           { return name; }
    public String getSpecialization() { return specialization; }

    public final void updateDetails(String name, String specialization) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Doctor name cannot be empty.");
        if (specialization == null || specialization.trim().isEmpty())
            throw new IllegalArgumentException("Doctor specialization cannot be empty.");
        this.name = name.trim();
        this.specialization = specialization.trim();
    }

    public String toFileString() {
        return id + "|" + name + "|" + specialization;
    }

    @Override
    public String toString() {
        return "Dr. " + name + " (ID " + id + ", " + specialization + ")";
    }
}

class Ward implements HasId, Searchable {

    public static final int MAX_CAPACITY = 10;

    private int wardNumber;
    private Doctor supervisingDoctor;
    private List<Patient> patients = new ArrayList<>();

    public Ward(int wardNumber, Doctor supervisingDoctor) {
        if (wardNumber <= 0)
            throw new IllegalArgumentException("Ward number must be a positive number.");
        if (supervisingDoctor == null)
            throw new IllegalArgumentException("A ward must have a supervising doctor.");
        this.wardNumber = wardNumber;
        this.supervisingDoctor = supervisingDoctor;
    }

    public int getId() {
        return wardNumber;
    }

    public int getWardNumber() {
        return wardNumber;
    }

    public Doctor getSupervisingDoctor() {
        return supervisingDoctor;
    }

    public int getOccupancy() {
        return patients.size();
    }

    public List<Patient> getPatients() {
        return new ArrayList<>(patients);
    }

    public void admit(Patient patient) throws HospitalException {
        if (patients.size() >= MAX_CAPACITY)
            throw new WardFullException("Ward " + wardNumber + " is full (maximum " + MAX_CAPACITY + " patients).");
        if (searchById(patient.getId()) != null)
            throw new DuplicateIdException("Patient " + patient.getId() + " is already in ward " + wardNumber + ".");
        patients.add(patient);
    }

    public void discharge(int patientId) throws NotFoundException {
        Patient p = searchById(patientId);
        if (p == null)
            throw new NotFoundException("Patient " + patientId + " is not admitted in ward " + wardNumber + ".");
        patients.remove(p);
    }

    @Override
    public Patient searchById(int id) {
        for (Patient patient : patients) {
            if (patient.getId() == id) return patient;
        }
        return null;
    }

    @Override
    public String toString() {
        return "Ward " + wardNumber + " | Supervisor: " + supervisingDoctor
                + " | Occupancy: " + patients.size() + "/" + MAX_CAPACITY;
    }
}

class Hospital implements Searchable {

    private String name;
    // Hospital creates its wards; doctors and patients can exist independently.
    private HospitalRepository<Doctor> doctors = new HospitalRepository<>("Doctor");
    private HospitalRepository<Patient> patients = new HospitalRepository<>("Patient");
    private HospitalRepository<Ward> wards = new HospitalRepository<>("Ward");

    public Hospital(String name) { this.name = name; }

    public HospitalRepository<Doctor> getDoctors() {
        return doctors;
    }

    public HospitalRepository<Patient> getPatients() {
        return patients;
    }

    public HospitalRepository<Ward> getWards() {
        return wards;
    }

    public void registerDoctor(Doctor doctor) throws DuplicateIdException {
        doctors.add(doctor);
    }

    public void registerPatient(Patient patient) throws DuplicateIdException {
        patients.add(patient);
    }

    public void createWard(int wardNumber, int doctorId) throws HospitalException {
        Doctor doctor = getDoctor(doctorId);
        wards.add(new Ward(wardNumber, doctor));
    }

    public Doctor getDoctor(int id) throws NotFoundException {
        Doctor doctor = doctors.search(id);
        if (doctor == null) {
            throw new NotFoundException("No doctor found with ID " + id + ".");
        }
        return doctor;
    }

    public Patient getPatient(int id) throws NotFoundException {
        Patient patient = patients.search(id);
        if (patient == null) {
            throw new NotFoundException("No patient found with ID " + id + ".");
        }
        return patient;
    }

    public Ward getWard(int number) throws NotFoundException {
        Ward ward = wards.search(number);
        if (ward == null) {
            throw new NotFoundException("No ward found with number " + number + ".");
        }
        return ward;
    }

    public void admitPatient(int patientId, int wardNumber) throws HospitalException {
        Patient patient = getPatient(patientId);
        Ward ward = getWard(wardNumber);
        Ward currentWard = findWardOf(patientId);
        if (currentWard != null) {
            throw new HospitalException("Patient " + patientId + " is already admitted in ward "
                    + currentWard.getWardNumber() + ". Discharge them first.");
        }
        ward.admit(patient);
    }

    public void dischargePatient(int patientId, int wardNumber) throws NotFoundException {
        getPatient(patientId);
        getWard(wardNumber).discharge(patientId);
    }

    private Ward findWardOf(int patientId) {
        for (Ward ward : wards.getAll()) {
            if (ward.searchById(patientId) != null) {
                return ward;
            }
        }
        return null;
    }

    public void deletePatient(int id) throws NotFoundException {
        getPatient(id);
        Ward ward = findWardOf(id);
        if (ward != null) {
            ward.discharge(id);
        }
        patients.remove(id);
    }

    public void deleteDoctor(int id) throws HospitalException {
        getDoctor(id);
        for (Ward ward : wards.getAll()) {
            if (ward.getSupervisingDoctor().getId() == id) {
                throw new HospitalException("Doctor " + id + " supervises ward " + ward.getWardNumber()
                        + " and cannot be deleted.");
            }
        }
        doctors.remove(id);
    }

    @Override
    public Patient searchById(int id) {
        return patients.search(id);
    }

    public List<Patient> searchByIllness(String illness) {
        List<Patient> result = new ArrayList<>();
        for (Patient patient : patients.getAll()) {
            if (patient.getIllness().equalsIgnoreCase(illness.trim())) {
                result.add(patient);
            }
        }
        return result;
    }

    public List<Patient> getEmergencyPatients() {
        List<Patient> result = new ArrayList<>();
        for (Patient patient : patients.getAll()) {
            if (patient.isEmergency()) {
                result.add(patient);
            }
        }
        return result;
    }

    public void displayAllPatients() {
        List<Patient> allPatients = patients.getAll();
        if (allPatients.isEmpty()) {
            System.out.println("No patients registered.");
            return;
        }
        // Patient references call the matching subclass methods at runtime.
        for (Patient patient : allPatients) {
            patient.displayPatientDetails();
            System.out.println("            Treatment priority: " + patient.calculateTreatmentPriority());
        }
    }

    @Override
    public String toString() {
        return "Hospital: " + name;
    }
}
