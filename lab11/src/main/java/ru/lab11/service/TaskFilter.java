package ru.lab11.service;
import ru.lab11.model.Task;
 
@FunctionalInterface public interface TaskFilter { boolean matches(Task task); }
