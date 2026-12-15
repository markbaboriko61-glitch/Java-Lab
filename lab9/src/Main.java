import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

 
record TextCharacter(int codePoint) { public String toString(){return Character.toString(codePoint);} }
abstract class Lexeme {
    private final List<TextCharacter> characters;
    Lexeme(String text){ characters=text.codePoints().mapToObj(TextCharacter::new).toList(); }
    public String toString(){StringBuilder b=new StringBuilder();characters.forEach(b::append);return b.toString();}
}
class Word extends Lexeme { Word(String text){super(text);} String key(){return toString().toLowerCase(Locale.ROOT);} }
class Punctuation extends Lexeme { Punctuation(String text){super(text);} }
class Other extends Lexeme { Other(String text){super(text);} }
class Sentence {
    private final List<Lexeme> lexemes=new ArrayList<>();
    Sentence(String text){
        Matcher m=Pattern.compile("\\p{L}+(?:[-’']\\p{L}+)*|[\\p{Punct}\\p{P}]|[^\\p{L}\\p{Punct}\\p{P}]+").matcher(text);
        while(m.find()){String s=m.group();if(s.codePoints().anyMatch(Character::isLetter))lexemes.add(new Word(s));else if(s.matches("[\\p{Punct}\\p{P}]"))lexemes.add(new Punctuation(s));else lexemes.add(new Other(s));}
    }
    List<Word> words(){return lexemes.stream().filter(Word.class::isInstance).map(Word.class::cast).toList();}
}
class Paragraph {
    private final List<Sentence> sentences = new ArrayList<>();
    private static final Set<String> ABBREVIATIONS = Set.of("г", "ул", "им", "рис", "стр", "т.е", "т.к", "т.д", "т.п", "др");
    Paragraph(String text) {
        int start = 0;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch != '.' && ch != '!' && ch != '?') continue;
            if (ch == '.' && isInternalDot(text, i)) continue;
            int end = i + 1;
            while (end < text.length() && ".!?»\"”)]".indexOf(text.charAt(end)) >= 0) end++;
            if (end < text.length() && !Character.isWhitespace(text.charAt(end))) continue;
            String part = text.substring(start, end);
            if (!part.isBlank()) sentences.add(new Sentence(part));
            start = end;
            i = end - 1;
        }
        if (start < text.length() && !text.substring(start).isBlank()) sentences.add(new Sentence(text.substring(start)));
    }
    private boolean isInternalDot(String text, int index) {
        if (index > 0 && index + 1 < text.length()
                && Character.isLetterOrDigit(text.charAt(index - 1)) && Character.isLetterOrDigit(text.charAt(index + 1))) return true;
        int start = index - 1;
        while (start >= 0 && (Character.isLetter(text.charAt(start)) || text.charAt(start) == '.')) start--;
        String abbreviation = text.substring(start + 1, index).toLowerCase(Locale.ROOT);
        if (!ABBREVIATIONS.contains(abbreviation)) return false;
        int next = index + 1;
        while (next < text.length() && Character.isWhitespace(text.charAt(next))) next++;
        return next < text.length();
    }
    List<Sentence> sentences() { return sentences; }
}
class TextDocument {
    private final List<Paragraph> paragraphs=new ArrayList<>();
    TextDocument(String text){for(String p:text.replaceAll("[\\t ]+"," ").split("\\R+")) if(!p.isBlank()) paragraphs.add(new Paragraph(p));}
    List<Sentence> sentences(){return paragraphs.stream().flatMap(p->p.sentences().stream()).toList();}
    Optional<String> firstUniqueWord(){
        List<Sentence> all=sentences(); if(all.isEmpty())return Optional.empty();
        Set<String> later=new HashSet<>(); all.stream().skip(1).flatMap(s->s.words().stream()).map(Word::key).forEach(later::add);
        return all.get(0).words().stream().filter(w->!later.contains(w.key())).map(Word::toString).findFirst();
    }
}
public class Main {
    public static void main(String[] args) {
        Path input=Path.of(args.length>0?args[0]:"input.txt"), output=Path.of(args.length>1?args[1]:"output.txt");
        try {String text=Files.readString(input,StandardCharsets.UTF_8); Optional<String> result=new TextDocument(text).firstUniqueWord();
            String answer=result.map(w->"Слово: "+w).orElse("Подходящее слово не найдено."); Files.writeString(output,answer+System.lineSeparator(),StandardCharsets.UTF_8);System.out.println(answer+" Результат записан в "+output);
        } catch(IOException e){System.err.println("Ошибка файла: "+e.getMessage());System.exit(1);}
    }
}
