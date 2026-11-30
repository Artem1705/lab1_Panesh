package titov;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.Year;
import java.util.Map;
import java.util.Objects;

/**
 * Полная модель пациента платной поликлиники.
 * Наследуется от {@link PatientShort}, расширяя краткую запись полным именем, отчеством и годом рождения.
 */
public class Patient extends PatientShort {

    private static final int MIN_BIRTH_YEAR = 1900;
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private String firstName;
    private String middleName;
    private int birthYear;

    private record ParsedFields(
        Long id,
        String lastName,
        String firstName,
        String middleName,
        int birthYear
    ) {}

    public static int validateBirthYear(int birthYear) {
        int currentYear = Year.now().getValue();
        if (birthYear < MIN_BIRTH_YEAR || birthYear > currentYear) {
            throw new IllegalArgumentException(
                "Год рождения должен быть в диапазоне от " + MIN_BIRTH_YEAR + " до " + currentYear
            );
        }
        return birthYear;
    }

    public Patient(
        Long id,
        String lastName,
        String firstName,
        String middleName,
        int birthYear
    ) {
        super(id, lastName, buildInitials(firstName, middleName));
        this.firstName = validateName(firstName, "Имя", true);
        this.middleName = validateName(middleName, "Отчество", false);
        this.birthYear = validateBirthYear(birthYear);
    }

    public Patient(Long id, String lastName, String firstName, int birthYear) {
        this(id, lastName, firstName, null, birthYear);
    }

    public Patient(String data) {
        this(parseAuto(data));
    }

    public Patient(String data, InputFormat format) {
        this(parseByFormat(data, format));
    }

    public Patient(JsonNode jsonNode) {
        this(parseJsonNode(jsonNode));
    }

    public Patient(Map<String, ?> fields) {
        this(parseMap(fields));
    }

    private Patient(ParsedFields fields) {
        this(
            fields.id(),
            fields.lastName(),
            fields.firstName(),
            fields.middleName(),
            fields.birthYear()
        );
    }

    private static ParsedFields parseAuto(String data) {
        if (data == null || data.isBlank()) {
            throw new IllegalArgumentException("Строка с данными пациента не может быть пустой");
        }
        InputFormat format = data.trim().startsWith("{") ? InputFormat.JSON : InputFormat.DELIMITED;
        return parseByFormat(data, format);
    }

    private static ParsedFields parseByFormat(String data, InputFormat format) {
        if (data == null || data.isBlank()) {
            throw new IllegalArgumentException("Строка с данными пациента не может быть пустой");
        }
        if (format == null) {
            throw new IllegalArgumentException("Формат входных данных не может быть null");
        }
        return switch (format) {
            case DELIMITED -> parseDelimited(data);
            case JSON -> parseJsonString(data);
        };
    }

    private static ParsedFields parseDelimited(String data) {
        String[] parts = data.split(";", -1);
        if (parts.length != 5) {
            throw new IllegalArgumentException(
                "Ожидалось 5 полей, разделённых ';': id;фамилия;имя;отчество;годРождения"
            );
        }
        Long id = parseLong(parts[0].trim(), "Идентификатор пациента");
        int birthYear = parseInt(parts[4].trim(), "Год рождения");
        return new ParsedFields(id, parts[1], parts[2], parts[3], birthYear);
    }

    private static ParsedFields parseJsonString(String json) {
        try {
            JsonNode node = OBJECT_MAPPER.readTree(json);
            return parseJsonNode(node);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Некорректный формат JSON для пациента", e);
        }
    }

    private static ParsedFields parseJsonNode(JsonNode node) {
        if (node == null || !node.isObject()) {
            throw new IllegalArgumentException("JSON пациента должен быть объектом");
        }
        JsonNode idNode = findNode(node, "id");
        if (idNode == null || !idNode.isIntegralNumber()) {
            throw new IllegalArgumentException("Поле id в JSON должно быть целым числом");
        }

        JsonNode birthYearNode = findNode(node, "birthYear", "birth_year");
        if (birthYearNode == null || !birthYearNode.isIntegralNumber() || !birthYearNode.canConvertToInt()) {
            throw new IllegalArgumentException("Поле birthYear в JSON должно быть целым числом");
        }

        String lastName = extractJsonText(node, "lastName", "last_name");
        String firstName = extractJsonText(node, "firstName", "first_name");
        String middleName = extractJsonText(node, "middleName", "middle_name");

        return new ParsedFields(
            idNode.asLong(),
            lastName,
            firstName,
            middleName,
            birthYearNode.asInt()
        );
    }

    private static ParsedFields parseMap(Map<String, ?> fields) {
        if (fields == null) {
            throw new IllegalArgumentException("Словарь полей пациента не может быть null");
        }
        Long id = parseLongObject(findMapValue(fields, "id"), "Идентификатор пациента");
        int birthYear = parseIntObject(findMapValue(fields, "birthYear", "birth_year"), "Год рождения");
        String lastName = extractMapText(fields, "lastName", "last_name");
        String firstName = extractMapText(fields, "firstName", "first_name");
        String middleName = extractMapText(fields, "middleName", "middle_name");
        return new ParsedFields(id, lastName, firstName, middleName, birthYear);
    }

    private static JsonNode findNode(JsonNode node, String... keys) {
        for (String key : keys) {
            if (node.has(key)) {
                return node.get(key);
            }
        }
        return null;
    }

    private static String extractJsonText(JsonNode node, String... keys) {
        JsonNode value = findNode(node, keys);
        if (value == null || value.isNull()) {
            return null;
        }
        if (!value.isTextual()) {
            throw new IllegalArgumentException("Текстовое поле " + keys[0] + " должно быть строкой");
        }
        return value.asText();
    }

    private static Object findMapValue(Map<String, ?> map, String... keys) {
        for (String key : keys) {
            if (map.containsKey(key)) {
                return map.get(key);
            }
        }
        return null;
    }

    private static String extractMapText(Map<String, ?> map, String... keys) {
        Object value = findMapValue(map, keys);
        if (value == null) {
            return null;
        }
        if (!(value instanceof String text)) {
            throw new IllegalArgumentException("Поле " + keys[0] + " должно быть строкой");
        }
        return text;
    }

    private static Long parseLong(String value, String fieldName) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " должен быть целым числом", e);
        }
    }

    private static int parseInt(String value, String fieldName) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " должен быть целым числом", e);
        }
    }

    private static Long parseLongObject(Object value, String fieldName) {
        if (value instanceof Byte || value instanceof Short || value instanceof Integer || value instanceof Long) {
            return ((Number) value).longValue();
        }
        if (value instanceof String text) {
            return parseLong(text.trim(), fieldName);
        }
        throw new IllegalArgumentException(fieldName + " должен быть целым числом");
    }

    private static int parseIntObject(Object value, String fieldName) {
        long parsed = parseLongObject(value, fieldName);
        if (parsed < Integer.MIN_VALUE || parsed > Integer.MAX_VALUE) {
            throw new IllegalArgumentException(fieldName + " выходит за пределы допустимого диапазона int");
        }
        return (int) parsed;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = validateName(firstName, "Имя", true);
        setInitials(buildInitials(this.firstName, this.middleName));
    }

    public String getMiddleName() {
        return middleName;
    }

    public void setMiddleName(String middleName) {
        this.middleName = validateName(middleName, "Отчество", false);
        setInitials(buildInitials(this.firstName, this.middleName));
    }

    public int getBirthYear() {
        return birthYear;
    }

    public void setBirthYear(int birthYear) {
        this.birthYear = validateBirthYear(birthYear);
    }

    public void printFull() {
        System.out.println(this);
    }

    @Override
    public String toString() {
        return "Patient{" +
            "id=" + getId() +
            ", lastName='" + getLastName() + '\'' +
            ", firstName='" + firstName + '\'' +
            ", middleName='" + middleName + '\'' +
            ", birthYear=" + birthYear +
            '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) {
            return false;
        }
        Patient other = (Patient) obj;
        return birthYear == other.birthYear
            && Objects.equals(firstName, other.firstName)
            && Objects.equals(middleName, other.middleName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), firstName, middleName, birthYear);
    }
}
