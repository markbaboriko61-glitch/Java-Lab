import java.io.*;
import java.math.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.*;
import java.util.*;
import java.util.regex.Pattern;

class DataException extends Exception {
    DataException(String message) { super(message); }
    DataException(String message, Throwable cause) { super(message, cause); }
}

public class Main {
    static BigDecimal parseNumber(String tag, String value) throws DataException {
        if (!tag.matches("[A-Za-z]{2,3}([_-][A-Za-z]{2}|[_-][0-9]{3})?"))
            throw new DataException("Неверный код локали: " + tag);
        Locale locale = Locale.forLanguageTag(tag.replace('_', '-'));
        boolean known = Arrays.stream(Locale.getAvailableLocales()).anyMatch(l ->
            l.getLanguage().equalsIgnoreCase(locale.getLanguage())
            && (locale.getCountry().isEmpty() || l.getCountry().equalsIgnoreCase(locale.getCountry())));
        if (!known) throw new DataException("Неизвестная локаль: " + tag);
        DecimalFormat format = (DecimalFormat) NumberFormat.getNumberInstance(locale);
        format.setParseBigDecimal(true);
        DecimalFormatSymbols symbols = format.getDecimalFormatSymbols();
        char group = symbols.getGroupingSeparator(), decimal = symbols.getDecimalSeparator();
        String normalized = value.trim().replaceAll("\\p{Cf}", "");
        if (group == '\u00a0' || group == '\u202f')
            normalized = normalized.replace(' ', group).replace(group == '\u00a0' ? '\u202f' : '\u00a0', group);
        boolean negative = normalized.startsWith("-") || normalized.startsWith(String.valueOf(symbols.getMinusSign()));
        if (negative || normalized.startsWith("+")) normalized = normalized.substring(1);
        String[] exponentParts = normalized.split("[eE]", -1);
        if (exponentParts.length > 2) throw new DataException("Некорректная экспонента: " + value);
        int exponent = 0;
        if (exponentParts.length == 2) {
            if (!exponentParts[1].matches("[+-]?[0-9]+")) throw new DataException("Некорректная экспонента: " + value);
            try { exponent = Integer.parseInt(exponentParts[1]); }
            catch (NumberFormatException e) { throw new DataException("Экспонента вне диапазона: " + value, e); }
        }
        String digits = "\\p{Nd}", g = Pattern.quote(String.valueOf(group)), d = Pattern.quote(String.valueOf(decimal));
        int size = format.getGroupingSize();
        String integer = "(?:" + digits + "+|" + digits + "{1," + size + "}(?:" + g + digits + "{" + size + "})+)";
        String mantissa = exponentParts[0];
        if (!mantissa.matches("(?:" + integer + "(?:" + d + digits + "*)?|" + d + digits + "+)"))
            throw new DataException("Некорректная запись числа для " + tag + ": " + value);
        ParsePosition pos = new ParsePosition(0);
        Number parsed = format.parse(mantissa, pos);
        if (!(parsed instanceof BigDecimal) || pos.getIndex() != mantissa.length())
            throw new DataException("Не удалось разобрать число: " + value);
        BigDecimal number = (BigDecimal) parsed;
        if (negative) number = number.negate();
        if (number.signum() != 0 && Math.abs((long) exponent) > 1000)
            throw new DataException("Число вне диапазона double: " + value);
        if (number.signum() != 0) number = number.scaleByPowerOfTen(exponent);
        double converted = number.doubleValue();
        if (!Double.isFinite(converted) || number.abs().compareTo(new BigDecimal(Double.MAX_VALUE)) > 0
                || (number.signum() != 0 && number.abs().compareTo(new BigDecimal(Double.MIN_VALUE)) < 0))
            throw new DataException("Число вне диапазона double: " + value);
        return number;
    }
    static List<BigDecimal> read(Path path) throws IOException, DataException {
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String first = reader.readLine();
            int count;
            try { count = Integer.parseInt(first == null ? "" : first.trim()); }
            catch (NumberFormatException e) { throw new DataException("Первая строка должна содержать количество чисел N", e); }
            if (count <= 0) throw new DataException("N должно быть положительным");
            List<BigDecimal> numbers = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                String line = reader.readLine();
                if (line == null) throw new DataException("Недостаточно записей: отсутствует строка " + (i + 2));
                String[] fields = line.split(";", -1);
                if (fields.length != 2 || fields[0].isBlank() || fields[1].isBlank())
                    throw new DataException("Строка " + (i + 2) + ": ожидается локаль;число");
                try { numbers.add(parseNumber(fields[0].trim(), fields[1])); }
                catch (DataException e) { throw new DataException("Строка " + (i + 2) + ": " + e.getMessage(), e); }
            }
            String extra;
            while ((extra = reader.readLine()) != null)
                if (!extra.isBlank()) throw new DataException("В файле больше записей, чем указано в N");
            return numbers;
        }
    }
    public static void main(String[] args) {
        String file = args.length > 0 ? args[0] : "numbers.txt";
        try {
            List<BigDecimal> numbers = read(Path.of(file));
            BigDecimal sum = numbers.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal average = sum.divide(BigDecimal.valueOf(numbers.size()), MathContext.DECIMAL128);
            System.out.println("Количество: " + numbers.size() + "\nСумма: " + sum.toPlainString() + "\nСреднее: " + average.toPlainString());
        } catch (NoSuchFileException e) {
            System.err.println("Файл не найден: " + file); System.exit(1);
        } catch (DataException | IOException | InvalidPathException e) {
            System.err.println("Ошибка: " + e.getMessage()); System.exit(1);
        } catch (OutOfMemoryError e) {
            System.err.println("Недостаточно памяти для обработки файла"); System.exit(1);
        }
    }
}
