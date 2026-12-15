import java.util.*;

interface ProductionManagement {
    void addProduct(Candy candy);
    void editProduct(String name, String newName, String manufacturer);
    void addIngredient(String product, String ingredient);
    void produceBatch(String product, int quantity);
    void discontinue(String product);
    List<Candy> byManufacturer(String manufacturer);
}
interface SweetAction { String specialAction(); }
abstract class Candy implements SweetAction {
    private String name, manufacturer;
    private boolean active = true;
    private int produced;
    private final Set<String> ingredients = new LinkedHashSet<>();
    Candy(String name, String manufacturer) { setInfo(name, manufacturer); }
    final void setInfo(String name, String manufacturer) {
        if (name == null || name.isBlank() || manufacturer == null || manufacturer.isBlank()) throw new IllegalArgumentException("Название и производитель обязательны");
        this.name=name; this.manufacturer=manufacturer;
    }
    String getName() { return name; }
    String getManufacturer() { return manufacturer; }
    void ingredient(String value) { if(value==null || value.isBlank()) throw new IllegalArgumentException("Пустой ингредиент"); ingredients.add(value); }
    void produce(int n) { if(!active || n<=0) throw new IllegalArgumentException("Тип снят с производства или размер партии неверен"); produced=Math.addExact(produced,n); }
    void stop() { active=false; }
    public String toString() { return getClass().getSimpleName()+": "+name+", производитель: "+manufacturer+", ингредиенты: "+ingredients+", выпущено: "+produced+", активен: "+active; }
}
class FilledCandy extends Candy { FilledCandy(String n,String m){super(n,m);} public String specialAction(){return "Добавлена начинка";} }
class Chocolate extends Candy { Chocolate(String n,String m){super(n,m);} public String specialAction(){return "Шоколад темперирован";} }
class Lollipop extends Candy { Lollipop(String n,String m){super(n,m);} public String specialAction(){return "Леденец сформован";} }
class Toffee extends Candy { Toffee(String n,String m){super(n,m);} public String specialAction(){return "Ирис уварен";} }
class Factory implements ProductionManagement {
    private final List<Candy> catalog = new ArrayList<>();
    private Candy find(String name){return catalog.stream().filter(c->c.getName().equalsIgnoreCase(name)).findFirst().orElseThrow(()->new IllegalArgumentException("Товар не найден: "+name));}
    public void addProduct(Candy c){ Objects.requireNonNull(c); if(catalog.stream().anyMatch(x->x.getName().equalsIgnoreCase(c.getName()))) throw new IllegalArgumentException("Название уже существует"); catalog.add(c); }
    public void editProduct(String old,String name,String manufacturer){ Candy c=find(old); if(catalog.stream().anyMatch(x->x!=c && x.getName().equalsIgnoreCase(name))) throw new IllegalArgumentException("Название уже существует"); c.setInfo(name,manufacturer); }
    public void addIngredient(String p,String i){find(p).ingredient(i);}
    public void produceBatch(String p,int n){find(p).produce(n);}
    public void discontinue(String p){find(p).stop();}
    public List<Candy> byManufacturer(String m){return catalog.stream().filter(c->c.getManufacturer().equalsIgnoreCase(m)).toList();}
}
public class Main {
    public static void main(String[] args) {
        ProductionManagement factory=new Factory();
        Candy[] sweets={new FilledCandy("Трюфель","Сладко"),new Chocolate("Горький","Сладко"),new Lollipop("Петушок","Сладко"),new Toffee("Золотой ключик","Сладко")};
        for(Candy c:sweets){factory.addProduct(c);factory.addIngredient(c.getName(),"Сахар");factory.produceBatch(c.getName(),100);System.out.println(c.specialAction());}
        factory.editProduct("Трюфель","Трюфель новый","Сладко");
        factory.discontinue("Петушок");
        factory.byManufacturer("Сладко").forEach(System.out::println);
    }
}
