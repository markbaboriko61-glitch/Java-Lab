package ru.lab11.service;
import ru.lab11.model.*;
import ru.lab11.repository.TaskRepository;
import java.io.IOException;
import java.util.*;
import java.util.logging.Logger;

public final class TaskService {
    private static final Logger LOG=Logger.getLogger(TaskService.class.getName());
    private final TaskRepository repository; private List<Task> tasks;
    public TaskService(TaskRepository repository) throws IOException {this.repository=Objects.requireNonNull(repository);tasks=new ArrayList<>(repository.load());LOG.info("Загружено задач: "+tasks.size());}
    public List<Task> list(TaskFilter filter){Objects.requireNonNull(filter);LOG.fine("Применяется фильтр списка");return tasks.stream().filter(filter::matches).toList();}
    public Task add(String title,Priority priority,boolean study) throws IOException {
        Task t=study?new StudyTask(UUID.randomUUID(),title,priority,false):new PersonalTask(UUID.randomUUID(),title,priority,false);
        List<Task> next=new ArrayList<>(tasks);next.add(t);commit(next);LOG.info("Добавлена задача "+t.getId());return t;
    }
    public void toggle(UUID id) throws IOException {int i=index(id);List<Task> next=new ArrayList<>(tasks);next.set(i,next.get(i).withDone(!next.get(i).isDone()));commit(next);LOG.info("Изменён статус задачи "+id);}
    public void delete(UUID id) throws IOException {int i=index(id);List<Task> next=new ArrayList<>(tasks);next.remove(i);commit(next);LOG.info("Удалена задача "+id);}
    private int index(UUID id){for(int i=0;i<tasks.size();i++)if(tasks.get(i).getId().equals(id))return i;LOG.warning("Задача не найдена: "+id);throw new IllegalArgumentException("Задача не найдена");}
    private void commit(List<Task> next) throws IOException {repository.save(List.copyOf(next));tasks=next;}
}
