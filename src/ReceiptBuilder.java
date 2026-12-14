import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class ReceiptBuilder {

    public static final double BASE_SCHOLARSHIP_UAH = 1500.00;
    private static final int W_NO = 4;
    private static final int W_SUBJECT = 24;
    private static final int W_GRADE = 6;
    private static final int W_MARK = 16;
    private static final String SEP = " | ";
    private static final int WIDTH = W_NO + W_SUBJECT + W_GRADE + W_MARK + SEP.length() * 3;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private ReceiptBuilder() {
    }

    public static String buildStudentReceipt(Student student, LocalDate date) {
        StringBuilder sb = new StringBuilder();
        String heavy = "=".repeat(WIDTH);
        String light = "-".repeat(WIDTH);

        sb.append(heavy).append('\n');
        sb.append(center("КВИТАНЦІЯ-ВІДОМІСТЬ УСПІШНОСТІ")).append('\n');
        sb.append(heavy).append('\n');
        sb.append("Студент:   ").append(student.getName()).append('\n');
        sb.append("Факультет: ").append(student.getFaculty()).append('\n');
        sb.append("Телефон:   ").append(student.getPhone()).append('\n');
        sb.append("Дата:      ").append(date.format(DATE_FMT)).append('\n');
        sb.append(light).append('\n');
        sb.append(row("№", "Дисципліна", "Бал", "Оцінка")).append('\n');
        sb.append(light).append('\n');

        Map<String, Integer> sorted = new TreeMap<>(student.getGradebook());
        int index = 1;
        for (Map.Entry<String, Integer> entry : sorted.entrySet()) {
            sb.append(row(String.valueOf(index++), entry.getKey(),
                    String.valueOf(entry.getValue()), markFor(entry.getValue()))).append('\n');
        }
        if (sorted.isEmpty()) {
            sb.append(row("-", "Оцінок ще немає", "-", "-")).append('\n');
        }
        sb.append(light).append('\n');

        AcademicStatus status = student.getStatus();
        double scholarship = BASE_SCHOLARSHIP_UAH * status.getScholarshipPercent() / 100.0;
        sb.append(String.format("Середній бал:  %.2f%n", student.getAverage()));
        sb.append(String.format("Статус:        %s%n", status.getLabel()));
        sb.append(String.format("Стипендія:     %.2f грн (+%d%%)%n", scholarship, status.getScholarshipPercent()));
        sb.append(heavy).append('\n');
        sb.append(center("Дякуємо за навчання!")).append('\n');

        sb.insert(0, '\n');
        return sb.toString();
    }

    public static String buildUniversityReceipts(List<Student> students, LocalDate date) {
        StringBuilder all = new StringBuilder();
        for (Student student : students) {
            all.append(buildStudentReceipt(student, date)).append("\n\n");
        }
        all.insert(0, "Квитанцій сформовано: " + students.size() + "\n");
        return all.toString();
    }

    private static String row(String no, String subject, String grade, String mark) {
        StringBuilder sb = new StringBuilder();
        sb.append(pad(no, W_NO)).append(SEP)
          .append(pad(subject, W_SUBJECT)).append(SEP)
          .append(padLeft(grade, W_GRADE)).append(SEP)
          .append(pad(mark, W_MARK));
        return sb.toString();
    }

    private static String pad(String value, int width) {
        StringBuilder sb = new StringBuilder(truncate(value, width));
        while (sb.length() < width) {
            sb.append(' ');
        }
        return sb.toString();
    }

    private static String padLeft(String value, int width) {
        StringBuilder sb = new StringBuilder(truncate(value, width));
        sb.insert(0, " ".repeat(Math.max(0, width - sb.length())));
        return sb.toString();
    }

    private static String center(String text) {
        int offset = Math.max(0, (WIDTH - text.length()) / 2);
        return " ".repeat(offset) + text;
    }

    private static String truncate(String value, int width) {
        return value.length() <= width ? value : value.substring(0, width - 1) + "…";
    }

    private static String markFor(int grade) {
        if (grade >= 90) return "відмінно";
        if (grade >= 75) return "добре";
        if (grade >= 60) return "задовільно";
        return "незадовільно";
    }
}
