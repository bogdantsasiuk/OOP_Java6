public final class ConcatBenchmark {

    public static final int ITERATIONS = 100_000;
    private static final String TOKEN = "x";

    private ConcatBenchmark() {
    }

    public static void run() {
        System.out.println("=== Бенчмарк конкатенації, ітерацій: " + ITERATIONS + " ===");
        concatWithPlus(2_000);
        concatWithBuilder(2_000);

        long t0 = System.nanoTime();
        String viaPlus = concatWithPlus(ITERATIONS);
        long plusNs = System.nanoTime() - t0;

        long t1 = System.nanoTime();
        String viaBuilder = concatWithBuilder(ITERATIONS);
        long builderNs = System.nanoTime() - t1;

        System.out.printf("%-16s | %12s | %10s%n", "Спосіб", "Час, мс", "Довжина");
        System.out.printf("%-16s | %12.2f | %10d%n", "оператор +", plusNs / 1e6, viaPlus.length());
        System.out.printf("%-16s | %12.2f | %10d%n", "StringBuilder", builderNs / 1e6, viaBuilder.length());
        System.out.printf("Результати однакові: %b%n", viaPlus.equals(viaBuilder));
        System.out.printf("StringBuilder швидший приблизно у %.1f разів%n", (double) plusNs / builderNs);
    }

    static String concatWithPlus(int n) {
        String s = "";
        for (int i = 0; i < n; i++) {
            s += TOKEN;
        }
        return s;
    }

    static String concatWithBuilder(int n) {
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            sb.append(TOKEN);
        }
        return sb.toString();
    }
}
