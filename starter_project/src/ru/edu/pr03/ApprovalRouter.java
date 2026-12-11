package ru.edu.pr03;

import java.util.Scanner;

public class ApprovalRouter {
    // вариант 4: порог финансового согласования больше на 25% (500_000 * 1.25 = 625_000)
    public static final long FINANCE_LIMIT = 625_000L;

    public ApprovalRoute route(long amount, boolean urgent, RiskLevel risk, boolean containsPersonalData) {
        // порядок проверок: от самого строгого правила к общему
        if (risk == null) {
            throw new IllegalArgumentException("риск не указан");
        }
        if (needsSecurityReview(containsPersonalData)) {
            return ApprovalRoute.SECURITY_REVIEW;
        }
        if (needsDirectorReview(risk)) {
            return ApprovalRoute.DIRECTOR_REVIEW;
        }
        if (needsFinanceReview(amount)) {
            return ApprovalRoute.FINANCE_REVIEW;
        }
        if (isFastTrack(amount, urgent)) {
            return ApprovalRoute.FAST_TRACK;
        }
        return ApprovalRoute.STANDARD;
    }

    // правило 1: персональные данные — всегда проверка безопасности
    private boolean needsSecurityReview(boolean containsPersonalData) {
        return containsPersonalData;
    }

    // правило 2: высокий риск — согласование директора
    private boolean needsDirectorReview(RiskLevel risk) {
        return risk == RiskLevel.HIGH;
    }

    // правило 3: сумма от порога — финансовое согласование
    private boolean needsFinanceReview(long amount) {
        return amount >= FINANCE_LIMIT;
    }

    // правило 4: срочная заявка ниже порога — ускоренный маршрут
    private boolean isFastTrack(long amount, boolean urgent) {
        return urgent && amount < FINANCE_LIMIT;
    }

    // маршрут по строке заявки вида "120000;true;LOW;false"
    public ApprovalRoute route(String line) {
        String[] parts = splitLine(line);
        long amount = parseAmount(parts[0]);
        boolean urgent = parseFlag("urgent", parts[1]);
        RiskLevel risk = parseRisk(parts[2]);
        boolean personal = parseFlag("personal", parts[3]);
        return route(amount, urgent, risk, personal);
    }

    // маршрут по строке заявки или сообщение об ошибке
    public String report(String line) {
        try {
            return "Маршрут согласования: " + route(line);
        } catch (IllegalArgumentException e) {
            return "Заявка некорректна: " + e.getMessage();
        }
    }

    private String[] splitLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            throw new IllegalArgumentException("строка пустая, нужно 4 поля");
        }
        String[] parts = line.split(";", -1);
        if (parts.length != 4) {
            throw new IllegalArgumentException("нужно 4 поля, получено " + parts.length);
        }
        return parts;
    }

    private long parseAmount(String part) {
        String value = part.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("поле amount пустое");
        }
        long amount;
        try {
            amount = Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("поле amount: \"" + value + "\" не целое число");
        }
        if (amount < 0) {
            throw new IllegalArgumentException("поле amount: сумма не может быть отрицательной");
        }
        return amount;
    }

    private boolean parseFlag(String name, String part) {
        String value = part.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("поле " + name + " пустое");
        }
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        throw new IllegalArgumentException("поле " + name + ": ожидается true или false, получено \"" + value + "\"");
    }

    private RiskLevel parseRisk(String part) {
        String value = part.trim().toUpperCase();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("поле risk пустое");
        }
        switch (value) {
            case "LOW":
                return RiskLevel.LOW;
            case "MEDIUM":
                return RiskLevel.MEDIUM;
            case "HIGH":
                return RiskLevel.HIGH;
            default:
                throw new IllegalArgumentException("поле risk: ожидается LOW, MEDIUM или HIGH, получено \"" + part.trim() + "\"");
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Введите заявку в формате сумма;срочная;риск;персональные данные");
        System.out.println("например 120000;true;LOW;false");
        String line = scanner.nextLine();
        ApprovalRouter router = new ApprovalRouter();
        System.out.println(router.report(line));
    }
}
