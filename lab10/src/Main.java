import java.io.*;
import java.math.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.*;
import java.util.*;

class DataException extends Exception {
    DataException(String message){super(message);} DataException(String message,Throwable cause){super(message,cause);}
}
public class Main {
     
    static BigDecimal parseNumber(String tag,String value) throws DataException {
        if(!tag.matches("[A-Za-z]{2,3}([_-][A-Za-z]{2}|[_-][0-9]{3})?")) throw new DataException("Неверный код локали: "+tag);
        Locale locale=Locale.forLanguageTag(tag.replace('_','-'));
        boolean known=Arrays.stream(Locale.getAvailableLocales()).anyMatch(l->l.getLanguage().equalsIgnoreCase(locale.getLanguage()) && (locale.getCountry().isEmpty() || l.getCountry().equalsIgnoreCase(locale.getCountry())));
        if(!known) throw new DataException("Неизвестная локаль: "+tag);
        DecimalFormat format=(DecimalFormat)NumberFormat.getNumberInstance(locale);
        format.setParseBigDecimal(true);
        DecimalFormatSymbols symbols=format.getDecimalFormatSymbols(); char group=symbols.getGroupingSeparator(),decimal=symbols.getDecimalSeparator();
        String normalized=value.trim(); if(group=='\u00a0'||group=='\u202f')normalized=normalized.replace(' ',group).replace(group=='\u00a0'?'\u202f':'\u00a0',group);
        String sign="[+-]?", digits="[0-9]", g=PatternHelper.quote(group), d=PatternHelper.quote(decimal);
        int size=format.getGroupingSize();
        String integer="(?:"+digits+"+|"+digits+"{1,"+size+"}(?:"+g+digits+"{"+size+"})+)";
        if(!normalized.matches(sign+integer+"(?:"+d+digits+"+)?"))throw new DataException("Некорректная запись числа для "+tag+": "+value);
         
        if(normalized.startsWith("+"))normalized=normalized.substring(1);
        ParsePosition pos=new ParsePosition(0); Number parsed=format.parse(normalized,pos);
        if(!(parsed instanceof BigDecimal) || pos.getIndex()!=normalized.length())throw new DataException("Не удалось разобрать число: "+value);
        BigDecimal n=(BigDecimal)parsed; double asDouble=n.doubleValue();
        if(!Double.isFinite(asDouble) || n.abs().compareTo(new BigDecimal(Double.MAX_VALUE))>0 || (n.signum()!=0 && n.abs().compareTo(new BigDecimal(Double.MIN_VALUE))<0))throw new DataException("Число вне диапазона double: "+value);
        return n;
    }
    static List<BigDecimal> read(Path path) throws IOException,DataException {
        try(BufferedReader r=Files.newBufferedReader(path,StandardCharsets.UTF_8)) {
            String first=r.readLine(); int count;
            try{count=Integer.parseInt(first==null?"":first.trim());}catch(NumberFormatException e){throw new DataException("Первая строка должна содержать количество чисел N",e);}
            if(count<=0)throw new DataException("N должно быть положительным");
            List<BigDecimal> numbers=new ArrayList<>();
            for(int i=0;i<count;i++){String line=r.readLine();if(line==null)throw new DataException("Недостаточно записей: отсутствует строка "+(i+2));
                String[] fields=line.split(";",-1);if(fields.length!=2||fields[0].isBlank()||fields[1].isBlank())throw new DataException("Строка "+(i+2)+": ожидается локаль;число");
                try{numbers.add(parseNumber(fields[0].trim(),fields[1]));}catch(DataException e){throw new DataException("Строка "+(i+2)+": "+e.getMessage(),e);}}
            String extra;while((extra=r.readLine())!=null)if(!extra.isBlank())throw new DataException("В файле больше записей, чем указано в N");
            return numbers;
        }
    }
    public static void main(String[] args){
        String file=args.length>0?args[0]:"numbers.txt";
        try{Path path=Path.of(file);List<BigDecimal> nums=read(path);BigDecimal sum=nums.stream().reduce(BigDecimal.ZERO,BigDecimal::add);BigDecimal avg=sum.divide(BigDecimal.valueOf(nums.size()),MathContext.DECIMAL128);System.out.println("Количество: "+nums.size()+"\nСумма: "+sum.toPlainString()+"\nСреднее: "+avg.toPlainString());}
        catch(NoSuchFileException e){System.err.println("Файл не найден: "+file);System.exit(1);}
        catch(DataException|IOException|InvalidPathException e){System.err.println("Ошибка: "+e.getMessage());System.exit(1);}
        catch(OutOfMemoryError e){System.err.println("Недостаточно памяти для обработки файла");System.exit(1);}
    }
}
class PatternHelper {static String quote(char c){return java.util.regex.Pattern.quote(String.valueOf(c));}}
