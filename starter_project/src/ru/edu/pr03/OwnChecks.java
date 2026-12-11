package ru.edu.pr03;

public class OwnChecks {
    public static void main(String[] args) {
        // строки из data/sample.csv | ожидаемый маршрут
        String[][] sample = {
            {"120000;true;LOW;false", "FAST_TRACK"},
            {"500000;false;LOW;false", "STANDARD"},
            {"10000;true;HIGH;false", "DIRECTOR_REVIEW"},
            {"10000;true;LOW;true", "SECURITY_REVIEW"}
        };
        // таблица решений: сумма;срочная;риск;персональные данные | маршрут
        String[][] table = {
            {"120000;false;LOW;false", "STANDARD"},
            {"120000;true;LOW;false", "FAST_TRACK"},
            {"625000;false;LOW;false", "FINANCE_REVIEW"},
            {"624999;true;LOW;false", "FAST_TRACK"},
            {"625000;true;LOW;false", "FINANCE_REVIEW"},
            {"10000;false;HIGH;false", "DIRECTOR_REVIEW"},
            {"700000;true;HIGH;false", "DIRECTOR_REVIEW"},
            {"10000;true;LOW;true", "SECURITY_REVIEW"},
            {"700000;true;HIGH;true", "SECURITY_REVIEW"},
            {"700000;true;LOW;false", "FINANCE_REVIEW"},
            {"625001;false;LOW;false", "FINANCE_REVIEW"},
            {"0;false;LOW;false", "STANDARD"},
            {"624999;false;LOW;false", "STANDARD"},
            // границы из задания: по варианту 4 порог 625 000, поэтому все три ниже порога
            {"499999;false;LOW;false", "STANDARD"},
            {"500000;false;LOW;false", "STANDARD"},
            {"500001;false;LOW;false", "STANDARD"},
            {"120000;false;MEDIUM;false", "STANDARD"}
        };
        // ошибочные заявки | ожидаемое сообщение report
        String[][] errors = {
            {"", "Заявка некорректна: строка пустая, нужно 4 поля"},
            {"120000;;LOW;false", "Заявка некорректна: поле urgent пустое"},
            {"120000;true;LOW", "Заявка некорректна: нужно 4 поля, получено 3"},
            {"abc;true;LOW;false", "Заявка некорректна: поле amount: \"abc\" не целое число"},
            {"120000;yes;LOW;false", "Заявка некорректна: поле urgent: ожидается true или false, получено \"yes\""},
            {"120000;true;CRITICAL;false", "Заявка некорректна: поле risk: ожидается LOW, MEDIUM или HIGH, получено \"CRITICAL\""},
            {"120000;true;LOW;false;extra", "Заявка некорректна: нужно 4 поля, получено 5"},
            {"-1;false;LOW;false", "Заявка некорректна: поле amount: сумма не может быть отрицательной"}
        };
        ApprovalRouter router = new ApprovalRouter();
        int failed = 0;
        failed = failed + checkRoutes(router, "sample.csv", sample);
        failed = failed + checkRoutes(router, "таблица решений", table);
        failed = failed + checkErrors(router, "ошибочные заявки", errors);
        System.out.println(failed == 0 ? "OWN CHECKS: всё пройдено" : "OWN CHECKS: ошибок " + failed);
    }

    private static int checkRoutes(ApprovalRouter router, String name, String[][] checks) {
        System.out.println("--- " + name);
        int failed = 0;
        for (int i = 0; i < checks.length; i++) {
            String show = checks[i][0].isEmpty() ? "(пустая строка)" : checks[i][0];
            try {
                String actual = router.route(checks[i][0]).name();
                if (actual.equals(checks[i][1])) {
                    System.out.println("PASS " + (i + 1) + ": " + show + " -> " + actual);
                } else {
                    failed++;
                    System.out.println("FAIL " + (i + 1) + ": " + show + " ожидалось " + checks[i][1] + ", получено " + actual);
                }
            } catch (IllegalArgumentException e) {
                failed++;
                System.out.println("FAIL " + (i + 1) + ": " + show + " исключение: " + e.getMessage());
            }
        }
        return failed;
    }

    private static int checkErrors(ApprovalRouter router, String name, String[][] checks) {
        System.out.println("--- " + name);
        int failed = 0;
        for (int i = 0; i < checks.length; i++) {
            String actual = router.report(checks[i][0]);
            String show = checks[i][0].isEmpty() ? "(пустая строка)" : checks[i][0];
            if (actual.equals(checks[i][1])) {
                System.out.println("PASS " + (i + 1) + ": " + show);
                System.out.println("     " + actual);
            } else {
                failed++;
                System.out.println("FAIL " + (i + 1) + ": " + show);
                System.out.println("     ожидалось: " + checks[i][1]);
                System.out.println("     получено:  " + actual);
            }
        }
        return failed;
    }
}
