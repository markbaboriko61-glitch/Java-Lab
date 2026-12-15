import java.util.*;

interface ProductionManagement {
    void addProduct(Candy candy);
    void editProduct(String name, String newName, String manufacturer);
    void addIngredient(String product, String ingredient);
    void produceBatch(String product, int quantity);
    void discontinue(String product);
    List<Candy> byManufacturer(String manufacturer);
}

abstract class Candy {
    private String name;
    private String manufacturer;
    private boolean active = true;
    private int produced;
    private final Set<String> ingredients = new LinkedHashSet<>();

    Candy(String name, String manufacturer) { setInfo(name, manufacturer); }
    final void setInfo(String name, String manufacturer) {
        if (name == null || name.isBlank() || manufacturer == null || manufacturer.isBlank())
            throw new IllegalArgumentException("Название и производитель обязательны");
        this.name = name.trim();
        this.manufacturer = manufacturer.trim();
    }
    String getName() { return name; }
    String getManufacturer() { return manufacturer; }
    void addIngredient(String ingredient) {
        if (ingredient == null || ingredient.isBlank()) throw new IllegalArgumentException("Ингредиент не указан");
        ingredients.add(ingredient.trim());
    }
    void produce(int quantity) {
        if (!active) throw new IllegalStateException("Продукт снят с производства");
        if (quantity <= 0) throw new IllegalArgumentException("Размер партии должен быть положительным");
        produced = Math.addExact(produced, quantity);
    }
    void discontinue() { active = false; }
    int getProduced() { return produced; }
    boolean isActive() { return active; }
    Set<String> getIngredients() { return Collections.unmodifiableSet(ingredients); }
    public String toString() {
        return getClass().getSimpleName() + ": " + name + ", производитель: " + manufacturer
            + ", состав: " + ingredients + ", выпущено: " + produced + ", производится: " + active;
    }
}

class FilledCandy extends Candy {
    private String filling;
    FilledCandy(String name, String manufacturer) { super(name, manufacturer); }
    void setFilling(String filling) { addIngredient(filling); this.filling = filling.trim(); }
    String getFilling() { return filling; }
}

class Chocolate extends Candy {
    private int cocoaPercent;
    Chocolate(String name, String manufacturer) { super(name, manufacturer); }
    void setCocoaPercent(int percent) {
        if (percent < 0 || percent > 100) throw new IllegalArgumentException("Доля какао должна быть от 0 до 100");
        cocoaPercent = percent;
    }
    int getCocoaPercent() { return cocoaPercent; }
}

class Lollipop extends Candy {
    private boolean onStick;
    Lollipop(String name, String manufacturer) { super(name, manufacturer); }
    void setOnStick(boolean onStick) { this.onStick = onStick; }
    boolean isOnStick() { return onStick; }
}

class Toffee extends Candy {
    private boolean soft;
    Toffee(String name, String manufacturer) { super(name, manufacturer); }
    void setSoft(boolean soft) { this.soft = soft; }
    boolean isSoft() { return soft; }
}

class Factory implements ProductionManagement {
    private final List<Candy> catalog = new ArrayList<>();
    private Candy find(String name) {
        return catalog.stream().filter(c -> c.getName().equalsIgnoreCase(name)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Товар не найден: " + name));
    }
    public void addProduct(Candy candy) {
        Objects.requireNonNull(candy);
        if (catalog.stream().anyMatch(c -> c.getName().equalsIgnoreCase(candy.getName())))
            throw new IllegalArgumentException("Название уже существует");
        catalog.add(candy);
    }
    public void editProduct(String oldName, String newName, String manufacturer) {
        Candy candy = find(oldName);
        if (newName == null || newName.isBlank()) throw new IllegalArgumentException("Название обязательно");
        if (catalog.stream().anyMatch(c -> c != candy && c.getName().equalsIgnoreCase(newName.trim())))
            throw new IllegalArgumentException("Название уже существует");
        candy.setInfo(newName, manufacturer);
    }
    public void addIngredient(String product, String ingredient) { find(product).addIngredient(ingredient); }
    public void produceBatch(String product, int quantity) { find(product).produce(quantity); }
    public void discontinue(String product) { find(product).discontinue(); }
    public List<Candy> byManufacturer(String manufacturer) {
        return catalog.stream().filter(c -> c.getManufacturer().equalsIgnoreCase(manufacturer)).toList();
    }
}

public class Main {
    public static void main(String[] args) {
        ProductionManagement factory = new Factory();
        FilledCandy candy = new FilledCandy("Трюфель", "Сладко");
        Chocolate chocolate = new Chocolate("Горький", "Сладко");
        Lollipop lollipop = new Lollipop("Петушок", "Сладко");
        Toffee toffee = new Toffee("Золотой ключик", "Сладко");
        candy.setFilling("Крем");
        chocolate.setCocoaPercent(75);
        lollipop.setOnStick(true);
        toffee.setSoft(true);
        for (Candy product : List.of(candy, chocolate, lollipop, toffee)) {
            factory.addProduct(product);
            factory.addIngredient(product.getName(), "Сахар");
            factory.produceBatch(product.getName(), 100);
        }
        factory.editProduct("Трюфель", "Трюфель новый", "Сладко");
        factory.discontinue("Петушок");
        factory.byManufacturer("Сладко").forEach(System.out::println);
        System.out.println("Начинка: " + candy.getFilling());
        System.out.println("Какао: " + chocolate.getCocoaPercent() + "%");
        System.out.println("Леденец на палочке: " + lollipop.isOnStick());
        System.out.println("Мягкий ирис: " + toffee.isSoft());
    }
}
