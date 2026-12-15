import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.format.*;
import java.util.*;
import java.util.function.*;
import java.util.regex.*;
import java.util.stream.*;

public class Main {
    record User(int id, String name, int age, String country) {}
    @FunctionalInterface interface UserOperation { void apply(User[] users, int age, char initial); }
    @FunctionalInterface interface NumberSum { BigDecimal apply(Number... numbers); }
    @FunctionalInterface interface TimeConverter { String apply(String time); }

    static void printGroups(Map<String, List<User>> groups) {
        groups.forEach((country, list) -> {
            User min = Collections.min(list, Comparator.comparingInt(User::age));
            User max = Collections.max(list, Comparator.comparingInt(User::age));
            System.out.println(country + ": минимум " + min + "; максимум " + max);
        });
        if (groups.isEmpty()) System.out.println("Подходящих пользователей нет");
    }

    public static void main(String[] args) {
        User[] users = {new User(1, "Анна", 21, "Россия"), new User(2, "Алексей", 30, "Россия"),
                        new User(3, "Алина", 25, "Беларусь"), new User(4, "Борис", 40, "Россия")};
        int age = 20; char initial = 'А';

        UserOperation customUsers = (source, minimum, first) -> {
            User[] sorted = source.clone();
            for (int i = 0; i < sorted.length; i++) {
                for (int j = i + 1; j < sorted.length; j++) {
                    int countryOrder = sorted[i].country().compareTo(sorted[j].country());
                    if (countryOrder > 0 || (countryOrder == 0 && sorted[i].age() > sorted[j].age())) {
                        User temporary = sorted[i]; sorted[i] = sorted[j]; sorted[j] = temporary;
                    }
                }
            }
            System.out.println("Отсортированные: " + Arrays.toString(sorted));
            Map<String, List<User>> groups = new LinkedHashMap<>();
            for (User user : sorted) {
                if (user.age() > minimum && !user.name().isEmpty()
                        && Character.toLowerCase(user.name().charAt(0)) == Character.toLowerCase(first)) {
                    groups.computeIfAbsent(user.country(), key -> new ArrayList<>()).add(user);
                }
            }
            if (groups.isEmpty()) System.out.println("Подходящих пользователей нет");
            groups.forEach((country, list) -> {
                User min = list.get(0), max = list.get(0);
                for (User user : list) {
                    if (user.age() < min.age()) min = user;
                    if (user.age() > max.age()) max = user;
                }
                System.out.println(country + ": минимум " + min + "; максимум " + max);
            });
        };
        System.out.println("Задание 3, собственный интерфейс:");
        customUsers.apply(users, age, initial);

        Comparator<User> ordering = Comparator.comparing(User::country).thenComparingInt(User::age);
        Predicate<User> condition = u -> u.age() > age && u.name().regionMatches(true, 0, String.valueOf(initial), 0, 1);
        List<User> sorted = Arrays.stream(users).sorted(ordering).toList();
        System.out.println("Задание 3, интерфейсы Java:");
        System.out.println("Отсортированные: " + sorted);
        Map<String, List<User>> groups = sorted.stream().filter(condition)
            .collect(Collectors.groupingBy(User::country, LinkedHashMap::new, Collectors.toList()));
        printGroups(groups);

        Number[] numbers = {1, 2L, 3.5f, new BigDecimal("4.25")};
        NumberSum customSum = values -> {
            BigDecimal sum = BigDecimal.ZERO;
            for (Number value : values) {
                if (value == null) throw new IllegalArgumentException("Число не задано");
                try { sum = sum.add(new BigDecimal(value.toString())); }
                catch (NumberFormatException e) { throw new IllegalArgumentException("Некорректное число: " + value, e); }
            }
            return sum;
        };
        Function<Number[], BigDecimal> standardSum = values -> Arrays.stream(values)
            .map(value -> {
                if (value == null) throw new IllegalArgumentException("Число не задано");
                try { return new BigDecimal(value.toString()); }
                catch (NumberFormatException e) { throw new IllegalArgumentException("Некорректное число: " + value, e); }
            }).reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("Задание 16, собственный интерфейс: " + customSum.apply(numbers));
        System.out.println("Задание 16, интерфейс Java: " + standardSum.apply(numbers));

        TimeConverter customTime = value -> {
            Matcher matcher = Pattern.compile("(?i)^\\s*(\\d{1,2}):(\\d{2})(?::(\\d{2}))?\\s*([ap]m)\\s*$").matcher(value);
            if (!matcher.matches()) throw new IllegalArgumentException("Неверный формат времени");
            int hour = Integer.parseInt(matcher.group(1));
            int minute = Integer.parseInt(matcher.group(2));
            int second = matcher.group(3) == null ? 0 : Integer.parseInt(matcher.group(3));
            if (hour < 1 || hour > 12 || minute > 59 || second > 59) throw new IllegalArgumentException("Время вне допустимого диапазона");
            hour = hour % 12 + (matcher.group(4).equalsIgnoreCase("PM") ? 12 : 0);
            return matcher.group(3) == null ? String.format(Locale.ROOT, "%02d:%02d", hour, minute)
                : String.format(Locale.ROOT, "%02d:%02d:%02d", hour, minute, second);
        };
        Function<String, String> standardTime = value -> {
            String normalized = value.trim().replaceFirst("(?i)\\s*([ap]m)$", " $1");
            DateTimeFormatter parser = new DateTimeFormatterBuilder().parseCaseInsensitive()
                .appendPattern("h:mm[:ss] a").toFormatter(Locale.US).withResolverStyle(ResolverStyle.STRICT);
            LocalTime time = LocalTime.parse(normalized, parser);
            String outputFormat = normalized.matches("^\\d{1,2}:\\d{2}:\\d{2} .*$") ? "HH:mm:ss" : "HH:mm";
            return time.format(DateTimeFormatter.ofPattern(outputFormat));
        };
        for (String sample : List.of("12:30 AM", "12:00 PM", "11:59:59PM")) {
            System.out.println("Задание 28: " + sample + " -> " + customTime.apply(sample) + " / " + standardTime.apply(sample));
        }
    }
}
