import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        try {
            runMenu(scanner);
        } finally {
            scanner.close();
        }
    }

    private static void runMenu(Scanner scanner) {
        NotificationCenter notifCenter = new NotificationCenter("Система сповіщень Університету");

        UniversityService uniService = new UniversityService(notifCenter);
        ReportService reportService = new ReportService();

        while (true) {
            System.out.println("\n=== СИСТЕМА УПРАВЛІННЯ НАВЧАЛЬНИМ ПРОЦЕСОМ ===");
            System.out.println("1. Додати студента");
            System.out.println("2. Додати викладача та курс");
            System.out.println("3. Записати студента на курс");
            System.out.println("4. Виставити оцінку студенту");
            System.out.println("5. Показати всі курси (з пагінацією)");
            System.out.println("6. Показати всіх студентів (Залікові книжки)");
            System.out.println("7. Обробити чергу сповіщень");
            System.out.println("8. [ЛР4] Пошук студентів (record SearchCriteria)");
            System.out.println("9. [ЛР4] Звіт по людях і курсах (switch по типу)");
            System.out.println("10. [ЛР4] Статистика сповіщень (enum + pattern matching)");
            System.out.println("11. [ЛР4] Копіювання курсу: shallow vs deep");
            System.out.println("12. [ЛР4] Повна демонстрація всіх завдань ЛР4");
            System.out.println("13. [ЛР5] Демонстрація винятків, Optional, generics");
            System.out.println("14. [ЛР6] Імпорт студентів з CSV-файлу");
            System.out.println("15. [ЛР6] Квитанції студентів (консоль + файл lab6_report.txt)");
            System.out.println("16. [ЛР6] Перевірка введення регулярними виразами");
            System.out.println("17. [ЛР6] Бенчмарк конкатенації: + vs StringBuilder");
            System.out.println("18. [ЛР6] Повна демонстрація всіх завдань ЛР6");
            System.out.println("0. Вихід (дані зберігаються автоматично)");

            int choice = readInt(scanner, "Оберіть дію: ");

            switch (choice) {
                case 1:
                    System.out.print("Ім'я студента: ");
                    String sName = scanner.nextLine();
                    System.out.print("Номер телефону: ");
                    String sPhone = scanner.nextLine();
                    System.out.print("Факультет (напр. ФІТ, ФЕУ, ФПН): ");
                    String sFac = scanner.nextLine();
                    uniService.addStudent(new Student(String.valueOf(System.currentTimeMillis()), sName, sPhone, sFac));
                    System.out.println("Студента додано!");
                    break;
                case 2:
                    System.out.print("Ім'я викладача: ");
                    String tName = scanner.nextLine();
                    System.out.print("Кафедра: ");
                    String tDep = scanner.nextLine();
                    Teacher teacher = new Teacher(String.valueOf(System.currentTimeMillis()), tName, "000", tDep);
                    uniService.addTeacher(teacher);

                    System.out.print("Назва курсу, який він читає: ");
                    String cTitle = scanner.nextLine();
                    uniService.addCourse(new Course(cTitle, teacher));
                    System.out.println("Викладача та курс створено!");
                    break;
                case 3:
                    System.out.print("Ім'я студента: ");
                    String enrollStudentName = scanner.nextLine();
                    System.out.print("Назва курсу: ");
                    String enrollCourseTitle = scanner.nextLine();
                    try {
                        Student enrolling = uniService.studentRepository()
                                .findFirst(s -> s.getName().equalsIgnoreCase(enrollStudentName.trim()))
                                .orElseThrow(() -> new EntityNotFoundException("Студент", enrollStudentName.trim()));
                        Course enrollCourse = uniService.courseRepository().requireById(enrollCourseTitle.trim());
                        uniService.enrollStudentInCourse(enrolling, enrollCourse);
                        System.out.println("Студента " + enrolling.getName() + " записано на курс " + enrollCourse.getTitle());
                    } catch (EntityNotFoundException | CourseFullException e) {
                        System.out.println("Помилка: " + e.getMessage());
                    }
                    break;
                case 4:
                    System.out.print("Ім'я студента: ");
                    String gradeStudentName = scanner.nextLine();
                    System.out.print("Назва курсу для оцінки: ");
                    String gradeCourseTitle = scanner.nextLine();
                    int gradeValue = readInt(scanner, "Оцінка: ");
                    try {
                        Student graded = uniService.studentRepository()
                                .findFirst(s -> s.getName().equalsIgnoreCase(gradeStudentName.trim()))
                                .orElseThrow(() -> new EntityNotFoundException("Студент", gradeStudentName.trim()));
                        uniService.gradeStudent(graded, gradeCourseTitle.trim(), gradeValue);
                        System.out.println("Оцінку виставлено!");
                    } catch (EntityNotFoundException | InvalidInputException e) {
                        System.out.println("Помилка: " + e.getMessage());
                    }
                    break;
                case 5:
                    int page = readInt(scanner, "Введіть номер сторінки: ");
                    try {
                        uniService.displayCoursesWithPagination(page, 2);
                    } catch (InvalidInputException e) {
                        System.out.println("Помилка: " + e.getMessage());
                    }
                    break;
                case 6:
                    System.out.println("--- Список студентів ---");
                    for (Student s : uniService.getStudents()) {
                        System.out.println(s);
                    }
                    break;
                case 7:
                    notifCenter.processAllNotifications();
                    break;
                case 8:
                    System.out.print("Частина імені (Enter - пропустити): ");
                    String qName = scanner.nextLine();
                    System.out.print("Факультет (Enter - пропустити): ");
                    String qFac = scanner.nextLine();
                    System.out.print("Мінімальний середній бал (Enter - пропустити): ");
                    String qAvg = scanner.nextLine().trim();
                    try {
                        SearchCriteria criteria = new SearchCriteria(qName, qFac,
                                qAvg.isEmpty() ? null : Double.valueOf(qAvg));
                        System.out.println("Критерії: " + criteria);
                        var found = reportService.search(uniService.getStudents(), criteria);
                        if (found.isEmpty()) System.out.println("Нікого не знайдено.");
                        found.forEach(f -> System.out.println(StudentReportRow.from(f)));
                    } catch (IllegalArgumentException e) {
                        System.out.println("Помилка: " + e.getMessage());
                    }
                    break;
                case 9:
                    reportService.printPeopleReport(uniService.getAllPeople());
                    reportService.printCourseStats(uniService.getCourses());
                    break;
                case 10:
                    notifCenter.printStatistics();
                    break;
                case 11:
                    if (uniService.getCourses().isEmpty()) {
                        System.out.println("Спочатку додайте курс!");
                        break;
                    }
                    Course orig = uniService.getCourses().get(0);
                    Course shallow = orig.shallowCopy();
                    Course deep = new Course(orig);
                    System.out.println("Оригінал: " + orig);
                    System.out.println("Спільний список студентів: shallow=" + shallow.sharesStudentListWith(orig)
                            + ", deep=" + deep.sharesStudentListWith(orig));
                    Student extra = new Student("COPY-" + System.currentTimeMillis(), "Тимчасовий", "000", "ФІТ");
                    orig.enrollStudent(extra);
                    System.out.println("Після додавання студента в оригінал -> оригінал: "
                            + orig.getEnrolledStudents().size() + ", shallow: " + shallow.getEnrolledStudents().size()
                            + ", deep: " + deep.getEnrolledStudents().size());
                    System.out.println("(тимчасового студента буде збережено тільки якщо далі щось змінити; "
                            + "для чистоти даних перезапустіть програму)");
                    break;
                case 12:
                    Lab4Demo.run();
                    break;
                case 13:
                    Lab5Demo.run();
                    break;
                case 14: {
                    System.out.print("Шлях до CSV-файлу (Enter - students_import.csv): ");
                    String csvPath = scanner.nextLine().trim();
                    if (csvPath.isEmpty()) {
                        csvPath = "students_import.csv";
                    }
                    try {
                        List<String> lines = Files.readAllLines(Path.of(csvPath), StandardCharsets.UTF_8);
                        CsvStudentParser.ImportResult result = CsvStudentParser.parseAll(lines);
                        int added = 0;
                        for (Student s : result.students()) {
                            boolean exists = uniService.getStudents().stream()
                                    .anyMatch(x -> x.getName().equals(s.getName()) && x.getPhone().equals(s.getPhone()));
                            if (!exists) {
                                uniService.addStudent(s);
                                added++;
                            }
                        }
                        System.out.println("Імпортовано студентів: " + added
                                + " (пропущено дублікатів: " + (result.students().size() - added) + ")");
                        result.errors().forEach(err -> System.out.println("Помилка " + err));
                    } catch (IOException e) {
                        System.out.println("Не вдалося прочитати файл: " + e.getMessage());
                    }
                    break;
                }
                case 15: {
                    if (uniService.getStudents().isEmpty()) {
                        System.out.println("Немає студентів для квитанцій.");
                        break;
                    }
                    String receipts = ReceiptBuilder.buildUniversityReceipts(uniService.getStudents(), LocalDate.now());
                    try {
                        ReportWriter.writeToConsoleAndFile(receipts, Path.of("lab6_report.txt"));
                    } catch (IOException e) {
                        System.out.println("Помилка запису файлу: " + e.getMessage());
                    }
                    break;
                }
                case 16: {
                    System.out.println("Тип даних: 1 - email, 2 - телефон, 3 - аудиторія, 4 - факультет, 5 - ПІБ");
                    int kind = readInt(scanner, "Оберіть тип: ");
                    System.out.print("Введіть значення: ");
                    String value = scanner.nextLine();
                    Boolean ok = switch (kind) {
                        case 1 -> RegexValidator.isEmail(value);
                        case 2 -> RegexValidator.isPhoneUa(value);
                        case 3 -> RegexValidator.isRoom(value);
                        case 4 -> RegexValidator.isFaculty(value);
                        case 5 -> RegexValidator.isPersonName(value);
                        default -> null;
                    };
                    if (ok == null) {
                        System.out.println("Невідомий тип.");
                    } else if (!ok) {
                        System.out.println("НЕКОРЕКТНО: \"" + value + "\"");
                    } else if (kind == 3) {
                        System.out.println("КОРЕКТНО: \"" + value + "\" -> "
                                + RegexValidator.describeRoom(value).orElse(""));
                    } else {
                        System.out.println("КОРЕКТНО: \"" + value + "\"");
                    }
                    break;
                }
                case 17:
                    ConcatBenchmark.run();
                    break;
                case 18:
                    Lab6Demo.run();
                    break;
                case 0:
                    System.out.println("Вихід із програми. Всі дані збережено у university_data.ser");
                    return;
                default:
                    System.out.println("Невідома команда.");
            }
        }
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = scanner.nextInt();
                scanner.nextLine();
                return value;
            } catch (InputMismatchException e) {
                System.out.println("Помилка введення: потрібно ввести ціле число.");
                scanner.nextLine();
            }
        }
    }
}
