import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ReportWriter {

    private ReportWriter() {
    }

    public static void writeToConsoleAndFile(String report, Path file) throws IOException {
        PrintWriter console = new PrintWriter(System.out, true);
        try (PrintWriter fileOut = new PrintWriter(Files.newBufferedWriter(file, StandardCharsets.UTF_8))) {
            console.print(report);
            fileOut.print(report);
        }
        console.printf("%n[Звіт збережено у файл: %s | символів: %d]%n",
                file.toAbsolutePath(), report.length());
        console.flush();
    }
}
