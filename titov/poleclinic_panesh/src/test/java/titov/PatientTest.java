package titov;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PatientTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void createsValidPatientAndNormalizesFields() {
        Patient patient = new Patient(1L, " Иванов ", " Иван-Пётр ", "   ", 1995);
        assertEquals(1L, patient.getId());
        assertEquals("Иванов", patient.getLastName());
        assertEquals("Иван-Пётр", patient.getFirstName());
        assertNull(patient.getMiddleName());
        assertEquals(1995, patient.getBirthYear());
        assertEquals("И.", patient.getInitials());
        assertEquals("Иванов И.", patient.getShortName());
    }

    @Test
    void rejectsInvalidValuesInConstructorAndSetters() {
        assertThrows(IllegalArgumentException.class, () -> new Patient(0L, "Иванов", "Иван", "Иванович", 1995));
        assertThrows(IllegalArgumentException.class, () -> new Patient(null, "Иванов", "Иван", "Иванович", 1995));
        assertThrows(IllegalArgumentException.class, () -> new Patient(1L, "   ", "Иван", "Иванович", 1995));
        assertThrows(IllegalArgumentException.class, () -> new Patient(1L, "Иванов1", "Иван", "Иванович", 1995));
        assertThrows(IllegalArgumentException.class, () -> new Patient(1L, "Иванов", "---", "Иванович", 1995));
        assertThrows(IllegalArgumentException.class, () -> new Patient(1L, "Иванов", "Иван", "Иванович!", 1995));
        assertThrows(IllegalArgumentException.class, () -> new Patient(1L, "Иванов", "Иван", "Иванович", 1899));
        assertThrows(IllegalArgumentException.class, () -> new Patient(1L, "Иванов", "Иван", "Иванович", Year.now().getValue() + 1));

        Patient patient = new Patient(1L, "Иванов", "Иван", "Иванович", 1995);
        assertThrows(IllegalArgumentException.class, () -> patient.setId(-5L));
        assertThrows(IllegalArgumentException.class, () -> patient.setLastName(""));
        assertThrows(IllegalArgumentException.class, () -> patient.setFirstName("123"));
        assertThrows(IllegalArgumentException.class, () -> patient.setMiddleName("Олег_1"));
        assertThrows(IllegalArgumentException.class, () -> patient.setBirthYear(1850));

        assertEquals(1L, patient.getId());
        assertEquals("Иванов", patient.getLastName());
        assertEquals("Иван", patient.getFirstName());
        assertEquals("Иванович", patient.getMiddleName());
        assertEquals(1995, patient.getBirthYear());
    }

    @Test
    void supportsOverloadedConstructors() throws Exception {
        Patient from4Args = new Patient(2L, "Петров", "Пётр", 1998);
        assertNull(from4Args.getMiddleName());
        assertEquals("П.", from4Args.getInitials());

        Patient fromDelimited = new Patient("3;Сидоров;Алексей;Олегович;1990");
        assertEquals(3L, fromDelimited.getId());
        assertEquals("А.О.", fromDelimited.getInitials());

        Patient fromJson = new Patient(
            "{\"id\":4,\"lastName\":\"Смирнова\",\"firstName\":\"Елена\",\"middleName\":\"Игоревна\",\"birthYear\":1987}",
            InputFormat.JSON
        );
        assertEquals("Е.И.", fromJson.getInitials());

        JsonNode node = MAPPER.readTree("{\"id\":5,\"last_name\":\"Волков\",\"first_name\":\"Дмитрий\",\"birth_year\":2000}");
        Patient fromNode = new Patient(node);
        assertEquals("Волков", fromNode.getLastName());
        assertNull(fromNode.getMiddleName());

        Map<String, Object> map = new HashMap<>();
        map.put("id", 6L);
        map.put("lastName", "Соколова");
        map.put("firstName", "Анна");
        map.put("middleName", null);
        map.put("birthYear", 1993);
        Patient fromMap = new Patient(map);
        assertEquals("Соколова А.", fromMap.getShortName());
    }

    @Test
    void rejectsMalformedStringAndJsonInputs() {
        assertThrows(IllegalArgumentException.class, () -> new Patient("1;Иванов;Иван"));
        assertThrows(IllegalArgumentException.class, () -> new Patient("abc;Иванов;Иван;Иванович;1995"));
        assertThrows(IllegalArgumentException.class, () -> new Patient("{\"id\":1,\"lastName\":\"Иванов\"}"));
        assertThrows(IllegalArgumentException.class, () -> new Patient("{broken json"));
        assertThrows(IllegalArgumentException.class, () -> new Patient("{\"id\":1,\"lastName\":\"Иванов\",\"firstName\":\"Иван\",\"birthYear\":\"1995\"}"));
    }

    @Test
    void supportsFullShortOutputEqualityAndInheritance() {
        Patient p1 = new Patient(1L, "Иванов", "Иван", "Иванович", 1995);
        Patient p2 = new Patient("1;Иванов;Иван;Иванович;1995");
        Patient p3 = new Patient(2L, "Иванов", "Иван", "Иванович", 1995);

        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
        assertNotEquals(p1, p3);

        assertTrue(p1.toString().contains("birthYear=1995"));
        assertEquals("Patient{id=1, fullName='Иванов И.И.'}", p1.toShortString());

        PatientShort shortCopy = new PatientShort(p1);
        assertEquals(1L, shortCopy.getId());
        assertEquals("Иванов И.И.", shortCopy.getShortName());
        assertEquals("PatientShort{id=1, fullName='Иванов И.И.'}", shortCopy.toShortString());
        assertNotEquals(p1, shortCopy);
        assertInstanceOf(PatientShort.class, p1);

        p1.setFirstName("Борис");
        p1.setMiddleName(null);
        assertEquals("Б.", p1.getInitials());
        assertEquals("Иванов Б.", p1.getShortName());
    }
}
