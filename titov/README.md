# Лабораторная работа №1 — «Платная поликлиника» (Тема №23)

## 1. ER-модель предметной области (3НФ)

ER-модель находится в файле [`ER-модель_платная_поликлиника.drawio`](ER-%D0%BC%D0%BE%D0%B4%D0%B5%D0%BB%D1%8C_%D0%BF%D0%BB%D0%B0%D1%82%D0%BD%D0%B0%D1%8F_%D0%BF%D0%BE%D0%BB%D0%B8%D0%BA%D0%BB%D0%B8%D0%BD%D0%B8%D0%BA%D0%B0.drawio) и включает 4 таблицы в третьей нормальной форме (3НФ):

1. `PATIENT` — пациенты (`id`, `last_name`, `first_name`, `middle_name`, `birth_year`)
2. `SPECIALTY` — врачебные специальности (`id`, `name`)
3. `DOCTOR` — врачи (`id`, `last_name`, `first_name`, `middle_name`, `qualification`, `specialty_id` -> `SPECIALTY.id`)
4. `VISIT` — обращения пациентов (`id`, `patient_id` -> `PATIENT.id`, `doctor_id` -> `DOCTOR.id`, `diagnosis`, `treatment_cost`, `visit_date`)

Все неключевые атрибуты таблиц атомарны (1НФ), зависят от полного первичного ключа (2НФ) и не имеют транзитивных зависимостей (3НФ: специальность врача вынесена в отдельную таблицу `SPECIALTY`).

## 2. Выбор основной независимой сущности

Независимыми сущностями (не имеющими внешних ключей) в предметной области являются `PATIENT` (5 полей) и `SPECIALTY` (2 поля).  
Сущность **`Patient` (`PATIENT`)** выбрана для дальнейшей работы (ЛР1–ЛР4) как независимая сущность с наибольшим числом полей.

## 3. Архитектура классов и диаграмма классов

Полная диаграмма классов находится в файле [`Диаграмма_классов_платная_поликлиника.drawio`](%D0%94%D0%B8%D0%B0%D0%B3%D1%80%D0%B0%D0%BC%D0%BC%D0%B0_%D0%BA%D0%BB%D0%B0%D1%81%D1%81%D0%BE%D0%B2_%D0%BF%D0%BB%D0%B0%D1%82%D0%BD%D0%B0%D1%8F_%D0%BF%D0%BE%D0%BB%D0%B8%D0%BA%D0%BB%D0%B8%D0%BD%D0%B8%D0%BA%D0%B0.drawio).

```mermaid
classDiagram
    class PatientShort {
        -String NAME_REGEX$
        -String INITIALS_REGEX$
        -Long id
        -String lastName
        -String initials
        +validateId(Long id)$ Long
        +validateName(String value, String fieldName, boolean required)$ String
        +validateInitials(String initials)$ String
        +buildInitials(String firstName, String middleName)$ String
        +PatientShort(Long id, String lastName, String initials)
        +PatientShort(PatientShort other)
        +getId() Long
        +setId(Long id) void
        +getLastName() String
        +setLastName(String lastName) void
        +getInitials() String
        #setInitials(String initials) void
        +getShortName() String
        +toShortString() String
        +printShort() void
        +toString() String
        +equals(Object obj) boolean
        +hashCode() int
    }

    class Patient {
        -int MIN_BIRTH_YEAR$
        -ObjectMapper OBJECT_MAPPER$
        -String firstName
        -String middleName
        -int birthYear
        +validateBirthYear(int birthYear)$ int
        +Patient(Long id, String lastName, String firstName, String middleName, int birthYear)
        +Patient(Long id, String lastName, String firstName, int birthYear)
        +Patient(String data)
        +Patient(String data, InputFormat format)
        +Patient(JsonNode jsonNode)
        +Patient(Map~String, ?~ fields)
        +getFirstName() String
        +setFirstName(String firstName) void
        +getMiddleName() String
        +setMiddleName(String middleName) void
        +getBirthYear() int
        +setBirthYear(int birthYear) void
        +printFull() void
        +toString() String
        +equals(Object obj) boolean
        +hashCode() int
    }

    class InputFormat {
        <<enumeration>>
        DELIMITED
        JSON
    }

    class Main {
        +main(String[] args)$ void
    }

    PatientShort <|-- Patient
    Patient ..> InputFormat
    Main ..> Patient
    Main ..> PatientShort
```

## 4. Сборка и запуск тестов

```bash
mvn -f poleclinic_panesh/pom.xml test
```
