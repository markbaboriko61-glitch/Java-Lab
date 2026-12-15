import java.math.BigDecimal;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;

public class Main {
    record User(int id, String name, int age, String country) {}
    @FunctionalInterface interface CustomPredicate<T> { boolean test(T value); }
    @FunctionalInterface interface CustomFunction<T,R> { R apply(T value); }
    @FunctionalInterface interface CustomComparator<T> { int compare(T a,T b); }
    static BigDecimal sum(Object[] items) {
        BigDecimal result=BigDecimal.ZERO;
        for(Object x:items) {
            if (!(x instanceof Number)) throw new IllegalArgumentException("Допустимы только числовые типы: " + x);
            try { result=result.add(new BigDecimal(x.toString())); } catch(NumberFormatException e){throw new IllegalArgumentException("Некорректное число: "+x,e);}
        }
        return result;
    }
    static String time24(String value) {
        DateTimeFormatter in=new DateTimeFormatterBuilder().parseCaseInsensitive().appendPattern("h:mm[:ss] a").toFormatter(Locale.US).withResolverStyle(ResolverStyle.STRICT);
        LocalTime t=LocalTime.parse(value.trim(),in);
        return t.format(DateTimeFormatter.ofPattern(value.trim().matches(".*:\\d{2}:\\d{2}.*") ? "HH:mm:ss" : "HH:mm"));
    }
    static void runUsers(User[] users, int age, char initial, Comparator<User> order, Predicate<User> condition) {
        List<User> result=Arrays.stream(users).sorted(order).filter(condition).toList();
        System.out.println("Отобранные: "+result);
        Map<String,List<User>> groups=result.stream().collect(Collectors.groupingBy(User::country,TreeMap::new,Collectors.toList()));
        groups.forEach((country,list)->System.out.println(country+": минимум "+list.stream().min(Comparator.comparingInt(User::age)).orElseThrow()+", максимум "+list.stream().max(Comparator.comparingInt(User::age)).orElseThrow()));
    }
    public static void main(String[] args) {
        User[] users={new User(1,"Анна",21,"Россия"),new User(2,"Алексей",30,"Россия"),new User(3,"Алина",25,"Беларусь"),new User(4,"Борис",40,"Россия")};
        int age=20; char letter='А';
        CustomComparator<User> customOrder=(a,b)->{int c=a.country().compareTo(b.country()); return c!=0?c:Integer.compare(a.age(),b.age());};
        CustomPredicate<User> customFilter=u->u.age()>age && u.name().toLowerCase(Locale.ROOT).startsWith(String.valueOf(letter).toLowerCase(Locale.ROOT));
        System.out.println("Задание 3 — собственные интерфейсы:"); runUsers(users,age,letter,customOrder::compare,customFilter::test);
        Comparator<User> order=Comparator.comparing(User::country).thenComparingInt(User::age);
        Predicate<User> filter=u->u.age()>age && u.name().regionMatches(true,0,String.valueOf(letter),0,1);
        System.out.println("Задание 3 — интерфейсы Java:"); runUsers(users,age,letter,order,filter);
        Object[] numbers={1,2L,3.5f,new BigDecimal("4.25")};
        CustomFunction<Object[],BigDecimal> customSum=Main::sum; Function<Object[],BigDecimal> standardSum=Main::sum;
        System.out.println("Задание 16: "+customSum.apply(numbers)+" / "+standardSum.apply(numbers));
        CustomFunction<String,String> customTime=Main::time24; Function<String,String> standardTime=Main::time24;
        System.out.println("Задание 28: "+customTime.apply("12:30 AM")+" / "+standardTime.apply("12:30 AM"));
        System.out.println("Полдень: "+standardTime.apply("12:00 PM"));
    }
}
