package ru.lab11.repository;
import ru.lab11.model.Task;
import java.io.IOException;
import java.util.List;
public interface TaskRepository { List<Task> load() throws IOException; void save(List<Task> tasks) throws IOException; }
