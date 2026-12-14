import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class CsvStudentParser {

    public static final String SEPARATOR = ";";
    public static final char COMMENT_MARK = '#';
    private static final int FIELD_COUNT = 3;

    private CsvStudentParser() {
    }

    public record ImportResult(List<Student> students, List<String> errors) {
    }

    public static ImportResult parseAll(List<String> lines) {
        List<Student> students = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String raw = lines.get(i);
            if (stripComment(raw).isBlank()) {
                continue;
            }
            try {
                students.add(parseLine(raw));
            } catch (InvalidInputException e) {
                errors.add("рядок " + (i + 1) + ": " + e.getMessage());
            }
        }
        return new ImportResult(students, errors);
    }

    public static Student parseLine(String rawLine) {
        String line = stripComment(rawLine).trim();
        String[] fields = line.split(SEPARATOR, -1);
        if (fields.length != FIELD_COUNT) {
            throw new InvalidInputException("рядок", rawLine,
                    "очікується " + FIELD_COUNT + " поля через ';', знайдено " + fields.length);
        }

        String name = collapseSpaces(fields[0]);
        if (!RegexValidator.isPersonName(name)) {
            throw new InvalidInputException("ПІБ", name,
                    "великі й малі літери, апострофи і дефіси; слова розділяються одним пробілом");
        }

        String phone = normalizePhone(fields[1]);
        if (!RegexValidator.isPhoneUa(phone)) {
            throw new InvalidInputException("телефон", phone, "формат 0XXXXXXXXX або +380XXXXXXXXX");
        }

        String faculty = fields[2].strip().toUpperCase();
        if (!RegexValidator.isFaculty(faculty)) {
            throw new InvalidInputException("факультет", faculty, "від 2 до 4 літер, наприклад ФІТ");
        }

        return new Student("CSV-" + UUID.randomUUID(), name, phone, faculty);
    }

    private static String stripComment(String raw) {
        int hash = raw.indexOf(COMMENT_MARK);
        return hash >= 0 ? raw.substring(0, hash) : raw;
    }

    private static String collapseSpaces(String value) {
        String result = value.strip();
        while (result.contains("  ")) {
            result = result.replace("  ", " ");
        }
        return result;
    }

    private static String normalizePhone(String value) {
        String phone = value.strip().replace(" ", "").replace("-", "");
        if (phone.startsWith("+380")) {
            phone = "0" + phone.substring(4);
        }
        return phone;
    }
}
