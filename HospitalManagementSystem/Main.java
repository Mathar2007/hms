import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final Hospital hospital = new Hospital("City General Hospital");
    private static final FileManager fileManager = new FileManager(hospital);

    public static void main(String[] args) {
        System.out.println("Loading saved data...");
        fileManager.load();

        try {
            boolean running = true;
            while (running) {
                printMenu();
                int choice = readInt("Choose an option: ");
                try {
                    switch (choice) {
                        case 1:  registerDoctor();       break;
                        case 2:  registerPatient();      break;
                        case 3:  createWard();           break;
                        case 4:  admitPatient();         break;
                        case 5:  dischargePatient();     break;
                        case 6:  showWard();             break;
                        case 7:  searchPatient();        break;
                        case 8:  searchDoctor();         break;
                        case 9:  patientsByIllness();    break;
                        case 10: showEmergencyPatients();break;
                        case 11: polymorphismDemo();     break;
                        case 12: updatePatient();        break;
                        case 13: deletePatient();        break;
                        case 14: deleteDoctor();         break;
                        case 15: repositoryDemo();       break;
                        case 16: interfaceDemo();        break;
                        case 17: updateDoctor();         break;
                        case 0:  running = false;        break;
                        default: System.out.println("Invalid option. Please choose from 0 to 17.");
                    }
                } catch (HospitalException | IllegalArgumentException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed.");
        }

        fileManager.save();
        System.out.println("Data saved. Goodbye!");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("========== HOSPITAL MANAGEMENT SYSTEM ==========");
        System.out.println(" 1. Register doctor");
        System.out.println(" 2. Register patient");
        System.out.println(" 3. Create ward (assign supervising doctor)");
        System.out.println(" 4. Admit patient to ward");
        System.out.println(" 5. Discharge patient from ward");
        System.out.println(" 6. Ward occupancy and its patients");
        System.out.println(" 7. Search patient by ID");
        System.out.println(" 8. Search doctor by ID");
        System.out.println(" 9. Patients by illness");
        System.out.println("10. Show all emergency patients");
        System.out.println("11. Show all patients (polymorphism demo)");
        System.out.println("12. Update patient");
        System.out.println("13. Delete patient");
        System.out.println("14. Delete doctor");
        System.out.println("15. Generic repository demo");
        System.out.println("16. Interface demo (Searchable)");
        System.out.println("17. Update doctor");
        System.out.println(" 0. Save and exit");
    }

    private static void registerDoctor() throws HospitalException {
        int id = readInt("Doctor ID: ");
        String name = readText("Name: ");
        String specialization = readText("Specialization: ");
        Doctor doctor = new Doctor(id, name, specialization);
        hospital.registerDoctor(doctor);
        fileManager.appendDoctor(doctor);
        System.out.println("Doctor registered: " + doctor);
    }

    private static void registerPatient() throws HospitalException {
        int category = readInt("Category (1 = Regular, 2 = Emergency): ");
        if (category != 1 && category != 2)
            throw new IllegalArgumentException("Category must be 1 (Regular) or 2 (Emergency).");
        int id = readInt("Patient ID: ");
        String name = readText("Name: ");
        int age = readInt("Age: ");
        String illness = readText("Illness: ");

        // A Patient reference can point to either patient type.
        Patient patient;
        if (category == 1) {
            patient = new RegularPatient(id, name, age, illness);
        } else {
            int emergencyLevel = readInt("Emergency level (1-5): ");
            patient = new EmergencyPatient(id, name, age, illness, emergencyLevel);
        }
        hospital.registerPatient(patient);
        fileManager.appendPatient(patient);
        System.out.println("Patient registered: " + patient);
    }

    private static void createWard() throws HospitalException {
        int wardNumber = readInt("Ward number: ");
        int doctorId = readInt("Supervising doctor ID: ");
        hospital.createWard(wardNumber, doctorId);
        fileManager.save();
        System.out.println("Ward " + wardNumber + " created.");
    }

    private static void admitPatient() throws HospitalException {
        int patientId = readInt("Patient ID: ");
        int wardNumber = readInt("Ward number: ");
        hospital.admitPatient(patientId, wardNumber);
        fileManager.save();
        Ward ward = hospital.getWard(wardNumber);
        System.out.println("Patient admitted. Ward " + wardNumber + " occupancy: "
                + ward.getOccupancy() + "/" + Ward.MAX_CAPACITY);
    }

    private static void dischargePatient() throws HospitalException {
        int wardNumber = readInt("Ward number: ");
        int patientId = readInt("Patient ID: ");
        hospital.dischargePatient(patientId, wardNumber);
        fileManager.save();
        System.out.println("Patient " + patientId + " discharged from ward " + wardNumber + ".");
    }

    private static void showWard() throws HospitalException {
        Ward ward = hospital.getWard(readInt("Ward number: "));
        System.out.println(ward);
        if (ward.getOccupancy() == 0) {
            System.out.println("No patients admitted in this ward.");
        }
        for (Patient patient : ward.getPatients()) {
            patient.displayPatientDetails();
        }
    }

    private static void searchPatient() throws HospitalException {
        Patient patient = hospital.getPatient(readInt("Patient ID: "));
        patient.displayPatientDetails();
    }

    private static void searchDoctor() throws HospitalException {
        System.out.println(hospital.getDoctor(readInt("Doctor ID: ")));
    }

    private static void patientsByIllness() {
        String illness = readText("Illness: ");
        List<Patient> patients = hospital.searchByIllness(illness);
        if (patients.isEmpty()) {
            System.out.println("No patients found with illness \"" + illness + "\".");
        }
        for (Patient patient : patients) {
            patient.displayPatientDetails();
        }
    }

    private static void showEmergencyPatients() {
        List<Patient> patients = hospital.getEmergencyPatients();
        if (patients.isEmpty()) {
            System.out.println("No emergency patients.");
        }
        for (Patient patient : patients) {
            patient.displayPatientDetails();
        }
    }

    private static void polymorphismDemo() {
        System.out.println("Patient details and priorities:");
        hospital.displayAllPatients();
    }

    private static void updatePatient() throws HospitalException {
        Patient patient = hospital.getPatient(readInt("Patient ID to update: "));
        System.out.println("Current: " + patient);
        String name = readText("New name: ");
        int age = readInt("New age: ");
        String illness = readText("New illness: ");
        patient.updateDetails(name, age, illness);
        fileManager.save();
        System.out.println("Patient updated.");
    }

    private static void deletePatient() throws HospitalException {
        int id = readInt("Patient ID to delete: ");
        hospital.deletePatient(id);
        fileManager.save();
        System.out.println("Patient " + id + " deleted.");
    }

    private static void deleteDoctor() throws HospitalException {
        int id = readInt("Doctor ID to delete: ");
        hospital.deleteDoctor(id);
        fileManager.save();
        System.out.println("Doctor " + id + " deleted.");
    }

    private static void updateDoctor() throws HospitalException {
        Doctor doctor = hospital.getDoctor(readInt("Doctor ID to update: "));
        System.out.println("Current: " + doctor);
        String name = readText("New name: ");
        String specialization = readText("New specialization: ");
        doctor.updateDetails(name, specialization);
        fileManager.save();
        System.out.println("Doctor updated.");
    }

    private static void repositoryDemo() {
        System.out.println("HospitalRepository<Doctor>  - count: " + hospital.getDoctors().count());
        hospital.getDoctors().displayAll();
        System.out.println("HospitalRepository<Patient> - count: " + hospital.getPatients().count());
        hospital.getPatients().displayAll();
        System.out.println("HospitalRepository<Ward>    - count: " + hospital.getWards().count());
        hospital.getWards().displayAll();
    }

    private static void interfaceDemo() {
        int id = readInt("Patient ID to look for: ");
        List<Searchable> searchPlaces = new ArrayList<>();
        searchPlaces.add(hospital);
        searchPlaces.addAll(hospital.getWards().getAll());
        for (Searchable place : searchPlaces) {
            Patient found = place.searchById(id);
            if (found == null) {
                System.out.println(place + " -> not found");
            } else {
                System.out.println(place + " -> " + found);
            }
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().replace('|', ' ').trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("This field cannot be empty. Try again.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }
}
