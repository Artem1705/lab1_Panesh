package titov;

import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Patient p1 = new Patient(1L, "Иванов", "Иван", "Иванович", 1995);
        Patient p2 = new Patient("2;Петров;Пётр;Петрович;1998");
        Patient p3 = new Patient("{\"id\":3,\"lastName\":\"Сидоров\",\"firstName\":\"Алексей\",\"birthYear\":1990}");
        Patient p4 = new Patient(Map.of(
            "id", 1L,
            "lastName", "Иванов",
            "firstName", "Иван",
            "middleName", "Иванович",
            "birthYear", 1995
        ));

        PatientShort shortFromPatient = new PatientShort(p1);
        PatientShort polymorphicRef = p2;

        p1.printFull();
        p1.printShort();
        shortFromPatient.printShort();
        polymorphicRef.printShort();
        p3.printFull();

        System.out.println("p1 equals p4: " + p1.equals(p4));
        System.out.println("p1 equals p2: " + p1.equals(p2));
        System.out.println("p1 equals shortFromPatient: " + p1.equals(shortFromPatient));
    }
}
