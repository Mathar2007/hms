package hospital;

public final class Validator {
    private Validator() {
    }

    public static String text(String value, String field) throws InvalidDataException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidDataException(field + " cannot be empty.");
        }
        if (value.indexOf('|') >= 0 || value.indexOf('\r') >= 0 || value.indexOf('\n') >= 0) {
            throw new InvalidDataException(field + " cannot contain |, carriage returns, or line feeds.");
        }
        return value.trim();
    }

    public static String id(String value, String field) throws InvalidDataException {
        String validated = text(value, field);
        if (validated.contains(" ") || validated.contains(",")) {
            throw new InvalidDataException(field + " cannot contain spaces or commas.");
        }
        return validated;
    }

    public static int age(int age) throws InvalidDataException {
        if (age < 0 || age > 120) {
            throw new InvalidDataException("Age must be between 0 and 120.");
        }
        return age;
    }

    public static int emergencyLevel(int emergencyLevel) throws InvalidDataException {
        if (emergencyLevel < 1 || emergencyLevel > 5) {
            throw new InvalidDataException("Emergency level must be between 1 and 5.");
        }
        return emergencyLevel;
    }
}
