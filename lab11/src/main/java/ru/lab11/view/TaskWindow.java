package ru.lab11.view;
import ru.lab11.model.*;
import ru.lab11.service.*;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.Locale;
import java.util.logging.*;

public final class TaskWindow extends JFrame {
    private static final Logger LOG=Logger.getLogger(TaskWindow.class.getName());
    private final TaskService service; private final DefaultListModel<Task> model=new DefaultListModel<>();private final JList<Task> list=new JList<>(model);
    private TaskFilter filter=t->true;
    public TaskWindow(TaskService service){super("Менеджер задач");this.service=service;setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(620,400);setLocationRelativeTo(null);
        add(new JScrollPane(list),BorderLayout.CENTER);JPanel buttons=new JPanel();
        JButton add=new JButton("Добавить"),toggle=new JButton("Готово / вернуть"),delete=new JButton("Удалить"),search=new JButton("Поиск"),reset=new JButton("Все задачи");
        for(JButton b:new JButton[]{add,toggle,delete,search,reset})buttons.add(b);add(buttons,BorderLayout.SOUTH);
        add.addActionListener(e->showAddDialog());toggle.addActionListener(e->run(()->service.toggle(selected().getId())));delete.addActionListener(e->run(()->service.delete(selected().getId())));
        search.addActionListener(e->showSearchDialog());reset.addActionListener(e->{filter=t->true;refresh();});refresh();
    }
    private void showAddDialog(){
        JTextField title=new JTextField(20);JComboBox<Priority> priority=new JComboBox<>(Priority.values());JComboBox<String> kind=new JComboBox<>(new String[]{"Учёба","Личное"});
        JPanel form=new JPanel(new GridLayout(0,2,5,5));form.add(new JLabel("Название:"));form.add(title);form.add(new JLabel("Приоритет:"));form.add(priority);form.add(new JLabel("Тип:"));form.add(kind);
        while(JOptionPane.showConfirmDialog(this,form,"Новая задача",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION){
            try{service.add(title.getText(),(Priority)priority.getSelectedItem(),kind.getSelectedIndex()==0);refresh();return;}
            catch(IllegalArgumentException ex){LOG.warning(ex.getMessage());JOptionPane.showMessageDialog(this,ex.getMessage(),"Проверка ввода",JOptionPane.WARNING_MESSAGE);}
            catch(IOException ex){showError(ex);return;}
        }
    }
    private void showSearchDialog(){String q=JOptionPane.showInputDialog(this,"Часть названия:","Поиск задач",JOptionPane.QUESTION_MESSAGE);if(q!=null){String term=q.trim().toLowerCase(Locale.ROOT);filter=t->t.getTitle().toLowerCase(Locale.ROOT).contains(term);refresh();}}
    private Task selected(){Task t=list.getSelectedValue();if(t==null)throw new IllegalArgumentException("Сначала выберите задачу");return t;}
    private void refresh(){model.clear();service.list(filter).forEach(model::addElement);}
    @FunctionalInterface private interface Action{void execute() throws IOException;}
    private void run(Action action){try{action.execute();refresh();}catch(IllegalArgumentException e){LOG.warning(e.getMessage());JOptionPane.showMessageDialog(this,e.getMessage(),"Проверка ввода",JOptionPane.WARNING_MESSAGE);}catch(IOException e){showError(e);}}
    private void showError(IOException e){LOG.log(Level.SEVERE,"Ошибка работы с файлом",e);JOptionPane.showMessageDialog(this,"Ошибка работы с файлом: "+e.getMessage(),"Ошибка",JOptionPane.ERROR_MESSAGE);}
}
