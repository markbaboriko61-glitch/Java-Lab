package ru.lab11;
import ru.lab11.repository.FileTaskRepository;
import ru.lab11.service.TaskService;
import ru.lab11.view.TaskWindow;
import javax.swing.*;
import java.nio.file.Path;
import java.util.logging.*;

public final class App {
    public static void main(String[] args){
        try {configureLogging();Path path=Path.of(System.getProperty("user.home"),".lab11-tasks","tasks.txt");TaskService service=new TaskService(new FileTaskRepository(path));SwingUtilities.invokeLater(()->new TaskWindow(service).setVisible(true));}
        catch(Exception e){Logger.getLogger(App.class.getName()).log(Level.SEVERE,"Не удалось запустить приложение",e);JOptionPane.showMessageDialog(null,"Не удалось запустить приложение: "+e.getMessage(),"Ошибка",JOptionPane.ERROR_MESSAGE);}
    }
    private static void configureLogging() throws Exception {
        Logger root=Logger.getLogger("");for(Handler h:root.getHandlers())root.removeHandler(h);root.setLevel(Level.FINE);
        ConsoleHandler console=new ConsoleHandler();console.setLevel(Level.FINE);console.setEncoding("UTF-8");console.setFormatter(new SimpleFormatter());root.addHandler(console);
        Path dir=Path.of(System.getProperty("user.home"),".lab11-tasks");java.nio.file.Files.createDirectories(dir);FileHandler file=new FileHandler(dir.resolve("app.log").toString(),true);file.setLevel(Level.FINE);file.setEncoding("UTF-8");file.setFormatter(new SimpleFormatter());root.addHandler(file);
    }
}
