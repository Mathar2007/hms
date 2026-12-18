package hospital;

public class Doctor {
    private final String doctorId;
    private String name;
    private String specialisation;

    public Doctor(String doctorId, String name, String specialisation) throws InvalidDataException {
        this.doctorId = Validator.id(doctorId, "Doctor ID");
        this.name = Validator.text(name, "Doctor name");
        this.specialisation = Validator.text(specialisation, "Doctor specialisation");
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getName() {
        return name;
    }

    public String getSpecialisation() {
        return specialisation;
    }

    public void setName(String name) throws InvalidDataException {
        this.name = Validator.text(name, "Doctor name");
    }

    public void setSpecialisation(String specialisation) throws InvalidDataException {
        this.specialisation = Validator.text(specialisation, "Doctor specialisation");
    }

    public String toRecord() {
        return "DOC|" + doctorId + "|" + name + "|" + specialisation;
    }
}
