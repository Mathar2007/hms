package hospital;

public final class DoctorDemo {
    private DoctorDemo() {
    }

    public static void main(String[] args) throws InvalidDataException {
        Doctor doctor = new Doctor("D-101", "Dr. Anaya Sharma", "Cardiology");
        if (!doctor.toRecord().equals("DOC|D-101|Dr. Anaya Sharma|Cardiology")) {
            throw new AssertionError("Unexpected doctor record.");
        }

        try {
            doctor.setName(" ");
            throw new AssertionError("Blank doctor name was accepted.");
        } catch (InvalidDataException expected) {
            if (!doctor.getName().equals("Dr. Anaya Sharma")) {
                throw new AssertionError("Invalid name changed the doctor.");
            }
        }

        try {
            doctor.setSpecialisation("Cardiology|Neurology");
            throw new AssertionError("Invalid specialisation was accepted.");
        } catch (InvalidDataException expected) {
            if (!doctor.getSpecialisation().equals("Cardiology")) {
                throw new AssertionError("Invalid specialisation changed the doctor.");
            }
        }

        try {
            new Doctor("bad id", "Dr. Example", "General");
            throw new AssertionError("Invalid doctor ID was accepted.");
        } catch (InvalidDataException expected) {
            System.out.println("Doctor smoke test passed.");
        }
    }
}
