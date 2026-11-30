package titov;

import java.util.Objects;

/**
 * Базовый класс с краткой информацией о пациенте (идентификатор, фамилия и инициалы).
 */
public class PatientShort {

    private static final String NAME_REGEX = "[\\p{L}]+(?:-[\\p{L}]+)*";
    private static final String INITIALS_REGEX = "[\\p{L}]\\.(?:[\\p{L}]\\.)?";

    private Long id;
    private String lastName;
    private String initials;

    public static Long validateId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Идентификатор пациента должен быть положительным числом");
        }
        return id;
    }

    public static String validateName(String value, String fieldName, boolean required) {
        if (value == null || value.isBlank()) {
            if (required) {
                throw new IllegalArgumentException(fieldName + " не может быть пустым");
            }
            return null;
        }
        String normalized = value.trim();
        if (!normalized.matches(NAME_REGEX)) {
            throw new IllegalArgumentException(fieldName + " содержит недопустимые символы");
        }
        return normalized;
    }

    public static String validateInitials(String initials) {
        if (initials == null || initials.isBlank()) {
            throw new IllegalArgumentException("Инициалы не могут быть пустыми");
        }
        String normalized = initials.trim();
        if (!normalized.matches(INITIALS_REGEX)) {
            throw new IllegalArgumentException("Инициалы должны иметь формат 'И.' или 'И.О.'");
        }
        return normalized;
    }

    public static String buildInitials(String firstName, String middleName) {
        String validFirstName = validateName(firstName, "Имя", true);
        String validMiddleName = validateName(middleName, "Отчество", false);
        StringBuilder result = new StringBuilder();
        result.append(validFirstName.charAt(0)).append('.');
        if (validMiddleName != null) {
            result.append(validMiddleName.charAt(0)).append('.');
        }
        return result.toString();
    }

    public PatientShort(Long id, String lastName, String initials) {
        this.id = validateId(id);
        this.lastName = validateName(lastName, "Фамилия", true);
        this.initials = validateInitials(initials);
    }

    public PatientShort(PatientShort other) {
        this(
            requireNonNullSource(other).getId(),
            other.getLastName(),
            other.getInitials()
        );
    }

    private static PatientShort requireNonNullSource(PatientShort other) {
        if (other == null) {
            throw new IllegalArgumentException("Объект пациента не может быть null");
        }
        return other;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = validateId(id);
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = validateName(lastName, "Фамилия", true);
    }

    public String getInitials() {
        return initials;
    }

    protected void setInitials(String initials) {
        this.initials = validateInitials(initials);
    }

    public String getShortName() {
        return lastName + " " + initials;
    }

    public String toShortString() {
        return getClass().getSimpleName() + "{id=" + id + ", fullName='" + getShortName() + "'}";
    }

    public void printShort() {
        System.out.println(toShortString());
    }

    @Override
    public String toString() {
        return toShortString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        PatientShort other = (PatientShort) obj;
        return Objects.equals(id, other.id)
            && Objects.equals(lastName, other.lastName)
            && Objects.equals(initials, other.initials);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, lastName, initials);
    }
}
