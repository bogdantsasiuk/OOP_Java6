import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RegexValidator {

    public static final String EMAIL_REGEX = "[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}";
    public static final String PHONE_UA_REGEX = "(\\+380|0)\\d{9}";
    public static final String ROOM_REGEX = "(?<building>[A-Za-zА-ЯІЇЄҐа-яіїєґ]{1,3})-(?<number>\\d{3})";
    public static final String FACULTY_REGEX = "[A-Za-zА-ЯІЇЄҐа-яіїєґ]{2,4}";
    public static final String PERSON_NAME_REGEX =
            "[А-ЯІЇЄҐA-Z][а-яіїєґa-z'’\\-]+( [А-ЯІЇЄҐA-Z][а-яіїєґa-z'’\\-]+)*";

    private static final Pattern EMAIL = Pattern.compile(EMAIL_REGEX);
    private static final Pattern PHONE_UA = Pattern.compile(PHONE_UA_REGEX);
    private static final Pattern ROOM = Pattern.compile(ROOM_REGEX);
    private static final Pattern PERSON_NAME = Pattern.compile(PERSON_NAME_REGEX);

    private RegexValidator() {
    }

    public static boolean isEmail(String input) {
        return input != null && EMAIL.matcher(input.strip()).matches();
    }

    public static boolean isPhoneUa(String input) {
        return input != null && PHONE_UA.matcher(input).matches();
    }

    public static boolean isRoom(String input) {
        return input != null && input.strip().matches(ROOM_REGEX);
    }

    public static boolean isFaculty(String input) {
        return input != null && input.matches(FACULTY_REGEX);
    }

    public static boolean isPersonName(String input) {
        return input != null && PERSON_NAME.matcher(input).matches();
    }

    public static Optional<String> describeRoom(String input) {
        if (input == null) {
            return Optional.empty();
        }
        Matcher m = ROOM.matcher(input.strip());
        if (!m.matches()) {
            return Optional.empty();
        }
        return Optional.of("корпус " + m.group("building").toUpperCase()
                + ", аудиторія " + m.group("number"));
    }
}
