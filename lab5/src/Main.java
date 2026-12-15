import java.math.BigDecimal;
import java.util.function.Consumer;

public class Main {
    public static void main(String[] args) {
        Account account = new Account("BY-001");
        account.deposit(new BigDecimal("1500.00"), "Зарплата");
        account.withdraw(new BigDecimal("100.50"), "Снятие наличных");
        account.pay(new BigDecimal("250.00"), "Оплата услуг");
         
        Consumer<Account.Operation> printer = new Consumer<Account.Operation>() {
            @Override public void accept(Account.Operation operation) { System.out.println(operation); }
        };
        account.getOperations().forEach(printer);
        System.out.println("Текущий баланс: " + account.getBalance());
    }
}
