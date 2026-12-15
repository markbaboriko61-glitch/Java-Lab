package ru.lab11;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.io.TempDir;
import ru.lab11.model.*;
import ru.lab11.repository.*;
import ru.lab11.service.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaskServiceTest {
    TaskRepository repo; TaskService service;
    @BeforeEach void init() throws Exception {repo=mock(TaskRepository.class);when(repo.load()).thenReturn(List.of());service=new TaskService(repo);}
    @Test void addStudy() throws Exception {Task t=service.add("Математика",Priority.HIGH,true);assertInstanceOf(StudyTask.class,t);assertEquals(1,service.list(x->true).size());verify(repo).save(anyList());}
    @Test void addPersonal() throws Exception {assertInstanceOf(PersonalTask.class,service.add("Дом",Priority.LOW,false));}
    @Test void trimsTitle() throws Exception {assertEquals("Дом",service.add("  Дом  ",Priority.LOW,false).getTitle());}
    @ParameterizedTest @ValueSource(strings={"", "  ", "\t"}) void invalidTitle(String input){assertThrows(IllegalArgumentException.class,()->service.add(input,Priority.LOW,true));}
    @Test void nullTitle(){assertThrows(IllegalArgumentException.class,()->service.add(null,Priority.LOW,true));}
    @Test void tooLong(){assertThrows(IllegalArgumentException.class,()->service.add("a".repeat(201),Priority.LOW,true));}
    @Test void toggle() throws Exception {Task t=service.add("Дом",Priority.LOW,false);service.toggle(t.getId());assertTrue(service.list(x->true).get(0).isDone());service.toggle(t.getId());assertFalse(service.list(x->true).get(0).isDone());}
    @Test void delete() throws Exception {Task t=service.add("Дом",Priority.LOW,false);service.delete(t.getId());assertTrue(service.list(x->true).isEmpty());}
    @Test void missingId(){assertThrows(IllegalArgumentException.class,()->service.delete(UUID.randomUUID()));}
    @Test void strategyFilter() throws Exception {service.add("A",Priority.HIGH,true);service.add("B",Priority.LOW,false);assertEquals(1,service.list(t->t.getPriority()==Priority.HIGH).size());}
    @Test void failedSaveDoesNotMutate() throws Exception {doThrow(new IOException("нет доступа")).when(repo).save(anyList());assertThrows(IOException.class,()->service.add("Задача",Priority.HIGH,true));assertTrue(service.list(t->true).isEmpty());}
    @Test void loadError() throws Exception {when(repo.load()).thenThrow(new IOException("ошибка"));assertThrows(IOException.class,()->new TaskService(repo));}
    @Test void fileRoundTrip(@TempDir Path dir) throws Exception {FileTaskRepository file=new FileTaskRepository(dir.resolve("tasks.txt"));Task task=new StudyTask(UUID.randomUUID(),"Название; с юникодом",Priority.MEDIUM,true);file.save(List.of(task));Task loaded=file.load().get(0);assertEquals(task.getId(),loaded.getId());assertEquals(task.getTitle(),loaded.getTitle());assertTrue(loaded.isDone());}
    @Test void invalidFile(@TempDir Path dir) throws Exception {Path p=dir.resolve("bad.txt");Files.writeString(p,"неверно");assertThrows(IOException.class,()->new FileTaskRepository(p).load());}
}
