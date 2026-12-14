import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Predicate;

public class Lab6Demo {

    private static final String SAMPLE_CSV = """
            Коваль Анна;0671234567;ФІТ
            # цей рядок має бути пропущений
            Бондаренко Петро;+380501112233;феу
            Мельник Іван;12345;ФІТ
            anna kravets;0661234567;ФІТ
            Сидоренко Марія;0631112299;ФІТ-2
            Лисенко Олег;0991234567
            Ткаченко Дмитро;0981112233;ФІТ # інлайн-коментар
            """;

    private record Probe(String input, boolean expected) {
    }

    public static void run() {
        demoCsvImport();
        demoRegex();
        demoReceiptAndReport();
        ConcatBenchmark.run();
    }

    private static void title(String text) {
        System.out.println("\n################ " + text + " ################");
    }

    private static void demoCsvImport() {
        title("П.1 Розбір CSV: String-методи + перевірка регулярними виразами");
        CsvStudentParser.ImportResult result = CsvStudentParser.parseAll(SAMPLE_CSV.lines().toList());
        System.out.println("Коректні рядки (" + result.students().size() + "):");
        for (Student s : result.students()) {
            System.out.printf("  + %-22s | %-12s | %s%n", s.getName(), s.getPhone(), s.getFaculty());
        }
        System.out.println("Некоректні рядки (" + result.errors().size() + "):");
        result.errors().forEach(err -> System.out.println("  - " + err));
    }

    private static void demoRegex() {
        title("П.3 Регулярні вирази: коректні та некоректні вхідні рядки");
        checkAll("Email (Pattern/Matcher)", RegexValidator::isEmail, List.of(
                new Probe("ivan.petrenko@uni.edu.ua", true),
                new Probe("anna+cs@mail.com", true),
                new Probe("anna@@mail.com", false),
                new Probe("anna@mail", false)));
        checkAll("Телефон UA (Pattern/Matcher)", RegexValidator::isPhoneUa, List.of(
                new Probe("0671234567", true),
                new Probe("+380671234567", true),
                new Probe("067-123-45-67", false),
                new Probe("12345", false)));
        checkAll("Аудиторія (String.matches)", RegexValidator::isRoom, List.of(
                new Probe("КІ-301", true),
                new Probe("A-101", true),
                new Probe("ФІТ-30", false),
                new Probe("ФІТ 301", false)));
        checkAll("Факультет (String.matches)", RegexValidator::isFaculty, List.of(
                new Probe("ФІТ", true),
                new Probe("fit", true),
                new Probe("ФІТ-2", false),
                new Probe("ФАКУЛЬТЕТ", false)));
        checkAll("ПІБ (Pattern/Matcher)", RegexValidator::isPersonName, List.of(
                new Probe("Коваль Анна", true),
                new Probe("Шевченко Оля Іванівна", true),
                new Probe("anna kravets", false),
                new Probe("Анна1", false)));
        System.out.println("Аудиторія КІ-301 -> " + RegexValidator.describeRoom("КІ-301").orElse("—"));
    }

    private static void checkAll(String title, Predicate<String> validator, List<Probe> probes) {
        System.out.println("-- " + title);
        for (Probe p : probes) {
            boolean actual = validator.test(p.input());
            String verdict = actual ? "КОРЕКТНО  " : "НЕКОРЕКТНО";
            String check = actual == p.expected() ? "очікувано ✓" : "ПОМИЛКА ✗";
            System.out.printf("  %-28s -> %s (%s)%n", "\"" + p.input() + "\"", verdict, check);
        }
    }

    private static void demoReceiptAndReport() {
        title("П.2 + П.4 StringBuilder-квитанція, String.format, PrintWriter (консоль + файл)");
        String report = ReceiptBuilder.buildUniversityReceipts(demoStudents(), LocalDate.now());
        try {
            ReportWriter.writeToConsoleAndFile(report, Path.of("lab6_demo_report.txt"));
        } catch (IOException e) {
            System.out.println("Помилка запису файлу: " + e.getMessage());
        }
    }

    private static List<Student> demoStudents() {
        Student anna = new Student("D1", "Коваль Анна", "0671234567", "ФІТ");
        anna.setGrade("ООП", 95);
        anna.setGrade("Бази даних", 91);
        anna.setGrade("Алгоритми", 72);
        Student petro = new Student("D2", "Бондаренко Петро", "0501112233", "ФЕУ");
        petro.setGrade("ООП", 78);
        petro.setGrade("Економіка", 66);
        return List.of(anna, petro);
    }
}
