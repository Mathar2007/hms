import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// FileManager keeps text-file code separate from hospital rules.
public class FileManager implements Recordable {

    private static final String DOCTOR_FILE = "doctors.txt";
    private static final String PATIENT_FILE = "patients.txt";
    private static final String WARD_FILE = "wards.txt";

    private final Hospital hospital;

    public FileManager(Hospital hospital) {
        this.hospital = hospital;
    }

    @Override
    public void save() {
        List<String> doctorLines = new ArrayList<>();
        for (Doctor doctor : hospital.getDoctors().getAll()) {
            doctorLines.add(doctor.toFileString());
        }

        List<String> patientLines = new ArrayList<>();
        for (Patient patient : hospital.getPatients().getAll()) {
            patientLines.add(patient.toFileString());
        }

        List<String> wardLines = new ArrayList<>();
        for (Ward ward : hospital.getWards().getAll()) {
            StringBuilder patientIds = new StringBuilder();
            for (Patient patient : ward.getPatients()) {
                if (patientIds.length() > 0) {
                    patientIds.append(",");
                }
                patientIds.append(patient.getId());
            }
            wardLines.add(ward.getWardNumber() + "|" + ward.getSupervisingDoctor().getId()
                    + "|" + patientIds);
        }

        writeLines(DOCTOR_FILE, doctorLines, false);
        writeLines(PATIENT_FILE, patientLines, false);
        writeLines(WARD_FILE, wardLines, false);
    }

    public void appendDoctor(Doctor doctor) {
        List<String> one = new ArrayList<>();
        one.add(doctor.toFileString());
        writeLines(DOCTOR_FILE, one, true);
    }

    public void appendPatient(Patient patient) {
        List<String> one = new ArrayList<>();
        one.add(patient.toFileString());
        writeLines(PATIENT_FILE, one, true);
    }

    private void writeLines(String fileName, List<String> lines, boolean append) {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(fileName, append))) {
            for (String line : lines) {
                out.write(line);
                out.newLine();
            }
        } catch (IOException e) {
            System.out.println("ERROR: Could not write to " + fileName + " (" + e.getMessage() + ").");
        }
    }

    @Override
    public void load() {
        loadDoctors();
        loadPatients();
        loadWards();
    }

    private void loadDoctors() {
        for (String line : readLines(DOCTOR_FILE)) {
            try {
                String[] fields = line.split("\\|", -1);
                if (fields.length != 3) {
                    throw new IllegalArgumentException("expected 3 fields");
                }
                int id = Integer.parseInt(fields[0].trim());
                hospital.registerDoctor(new Doctor(id, fields[1], fields[2]));
            } catch (IllegalArgumentException | HospitalException e) {
                skip(DOCTOR_FILE, line, e);
            }
        }
    }

    private void loadPatients() {
        for (String line : readLines(PATIENT_FILE)) {
            try {
                String[] fields = line.split("\\|", -1);
                hospital.registerPatient(parsePatient(fields));
            } catch (IllegalArgumentException | HospitalException e) {
                skip(PATIENT_FILE, line, e);
            }
        }
    }

    private Patient parsePatient(String[] fields) {
        if (fields[0].equals("R") && fields.length == 5) {
            return new RegularPatient(Integer.parseInt(fields[1].trim()), fields[2],
                    Integer.parseInt(fields[3].trim()), fields[4]);
        }
        if (fields[0].equals("E") && fields.length == 6) {
            return new EmergencyPatient(Integer.parseInt(fields[1].trim()), fields[2],
                    Integer.parseInt(fields[3].trim()), fields[4], Integer.parseInt(fields[5].trim()));
        }
        throw new IllegalArgumentException("unknown patient type or wrong number of fields");
    }

    private void loadWards() {
        for (String line : readLines(WARD_FILE)) {
            try {
                String[] fields = line.split("\\|", -1);
                if (fields.length != 3) {
                    throw new IllegalArgumentException("expected 3 fields");
                }
                int wardNumber = Integer.parseInt(fields[0].trim());
                int doctorId = Integer.parseInt(fields[1].trim());
                hospital.createWard(wardNumber, doctorId);
                if (!fields[2].trim().isEmpty()) {
                    for (String idText : fields[2].split(",")) {
                        try {
                            hospital.admitPatient(Integer.parseInt(idText.trim()), wardNumber);
                        } catch (IllegalArgumentException | HospitalException e) {
                            skip(WARD_FILE, line + " (patient " + idText + ")", e);
                        }
                    }
                }
            } catch (IllegalArgumentException | HospitalException e) {
                skip(WARD_FILE, line, e);
            }
        }
    }

    private List<String> readLines(String fileName) {
        List<String> lines = new ArrayList<>();
        File file = new File(fileName);
        if (!file.exists()) {
            System.out.println("Info: " + fileName + " not found - starting with no saved data.");
            return lines;
        }
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (!line.trim().isEmpty()) lines.add(line);
            }
        } catch (IOException e) {
            System.out.println("ERROR: Could not read " + fileName + " (" + e.getMessage() + ").");
        }
        return lines;
    }

    private void skip(String fileName, String line, Exception e) {
        System.out.println("WARNING: Skipped invalid record in " + fileName + ": \"" + line + "\" -> " + e.getMessage());
    }
}
