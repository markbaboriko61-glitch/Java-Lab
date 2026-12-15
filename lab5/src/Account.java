import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

 
public class Account {
    public enum Type { DEPOSIT, WITHDRAWAL, PAYMENT }
    private final String number;
    private BigDecimal balance = BigDecimal.ZERO;
    private final List<Operation> operations = new ArrayList<>();
    public Account(String number) {
        if (number == null || number.isBlank()) throw new IllegalArgumentException("Номер счёта обязателен");
        this.number = number;
    }
    public void deposit(BigDecimal amount, String description) { apply(Type.DEPOSIT, amount, description); }
    public void withdraw(BigDecimal amount, String description) { apply(Type.WITHDRAWAL, amount, description); }
    public void pay(BigDecimal amount, String description) { apply(Type.PAYMENT, amount, description); }
    private void apply(Type type, BigDecimal amount, String description) {
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Сумма должна быть положительной");
        BigDecimal next = type == Type.DEPOSIT ? balance.add(amount) : balance.subtract(amount);
        if (next.signum() < 0) throw new IllegalArgumentException("Недостаточно средств");
        balance = next;
        operations.add(new Operation(type, amount, description == null ? "" : description, balance));
    }
    public BigDecimal getBalance() { return balance; }
    public List<Operation> getOperations() { return Collections.unmodifiableList(operations); }
     
    public class Operation {
        private final LocalDateTime time = LocalDateTime.now();
        private final Type type;
        private final BigDecimal amount, balanceAfter;
        private final String description;
        private Operation(Type type, BigDecimal amount, String description, BigDecimal balanceAfter) {
            this.type = type; this.amount = amount; this.description = description; this.balanceAfter = balanceAfter;
        }
        public Type getType() { return type; }
        @Override public String toString() { return time + " | " + number + " | " + type + " | " + amount + " | " + description + " | остаток " + balanceAfter; }
    }
}
