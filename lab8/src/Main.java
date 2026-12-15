import java.util.*;
import java.nio.file.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.regex.*;
import java.util.stream.*;

public class Main {
     
    static String correctString(String text) { return text.replaceAll("(?<=Р)А","О").replaceAll("(?<=Р)а","о").replaceAll("(?<=р)А","О").replaceAll("(?<=р)а","о"); }
    static String correctStreamReal(String text) {
        Matcher m=Pattern.compile("[Рр][Аа]").matcher(text);
        List<MatchResult> matches=m.results().toList();
        final int[] last={0};
        String body=matches.stream().map(r->{String s=text.substring(last[0],r.start())+r.group().charAt(0)+(r.group().charAt(1)=='А'?"О":"о");last[0]=r.end();return s;}).collect(Collectors.joining());
        return body+text.substring(last[0]);
    }
    static List<String> words(String text) { return Pattern.compile("\\p{L}+").matcher(text).results().map(MatchResult::group).toList(); }
    static Set<Integer> commonString(String text) {
        Set<Integer> common=new TreeSet<>(); Matcher matcher=Pattern.compile("\\p{L}+").matcher(text.toLowerCase(Locale.ROOT));
        boolean first=true;
        while(matcher.find()) {String word=matcher.group();Set<Integer> chars=new TreeSet<>();
            for(int i=0;i<word.length();) {int cp=word.codePointAt(i);chars.add(cp);i+=Character.charCount(cp);}
            if(first){common.addAll(chars);first=false;}else common.retainAll(chars);
        }
        return common;
    }
    static Set<Integer> commonStream(String text) {
        return words(text.toLowerCase(Locale.ROOT)).stream().map(w->w.codePoints().boxed().collect(Collectors.toCollection(TreeSet::new))).reduce((a,b)->{a.retainAll(b);return a;}).orElseGet(TreeSet::new);
    }
     
    static String removeString(String text) {
        int start=-1,end=-1;
        for(int i=0;i<text.length();) { int cp=text.codePointAt(i), j=text.lastIndexOf(new String(Character.toChars(cp))); if(j>=i && (end<0 || text.codePointCount(i,j+Character.charCount(cp))>text.codePointCount(start,end))){start=i;end=j+Character.charCount(cp);} i+=Character.charCount(cp); }
        return start<0?text:text.substring(0,start)+text.substring(end);
    }
    static String removeStream(String text) {
        int[] offsets=IntStream.range(0,text.length()).filter(i->!Character.isLowSurrogate(text.charAt(i))).toArray();
        Optional<int[]> best=Arrays.stream(offsets).mapToObj(i->{int cp=text.codePointAt(i),j=text.lastIndexOf(new String(Character.toChars(cp)));return new int[]{i,j>=i?j+Character.charCount(cp):i};}).filter(p->p[1]>p[0]).max(Comparator.<int[]>comparingInt(p->text.codePointCount(p[0],p[1])).thenComparingInt(p->-p[0]));
        return best.map(p->text.substring(0,p[0])+text.substring(p[1])).orElse(text);
    }
    static String show(Set<Integer> s){return s.stream().map(Character::toString).collect(Collectors.joining(", "));}
    public static void main(String[] args) throws IOException {
        String text;
        if(args.length>0) text=Files.readString(Path.of(args[0]),StandardCharsets.UTF_8);
        else { Scanner sc=new Scanner(System.in, StandardCharsets.UTF_8); System.out.println("Введите текст (одна строка):"); text=sc.hasNextLine()?sc.nextLine():""; }
        System.out.println("А3 String: "+correctString(text)); System.out.println("А3 Stream: "+correctStreamReal(text));
        System.out.println("А16 String: "+show(commonString(text))); System.out.println("А16 Stream: "+show(commonStream(text)));
        System.out.println("C3 String: "+removeString(text)); System.out.println("C3 Stream: "+removeStream(text));
    }
}
