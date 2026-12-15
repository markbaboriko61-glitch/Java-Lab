package ru.lab11.repository;
import ru.lab11.model.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
 
public final class FileTaskRepository implements TaskRepository {
    private final Path path;
    public FileTaskRepository(Path path){this.path=path;}
    public List<Task> load() throws IOException {
        if(!Files.exists(path))return new ArrayList<>();
        List<Task> result=new ArrayList<>();int number=0;
        for(String line:Files.readAllLines(path,StandardCharsets.UTF_8)){number++;if(line.isBlank())continue;
            try {String[] p=line.split(";",-1);if(p.length!=5 || !(p[3].equals("true")||p[3].equals("false")))throw new IllegalArgumentException();
                UUID id=UUID.fromString(p[0]);Priority priority=Priority.valueOf(p[2]);boolean done=Boolean.parseBoolean(p[3]);String title=new String(Base64.getDecoder().decode(p[4]),StandardCharsets.UTF_8);
                Task task=switch(p[1]){case "STUDY"->new StudyTask(id,title,priority,done);case "PERSONAL"->new PersonalTask(id,title,priority,done);default->throw new IllegalArgumentException();};
                if(result.stream().anyMatch(t->t.getId().equals(id)))throw new IllegalArgumentException();result.add(task);
            } catch(RuntimeException e){throw new IOException("Некорректная запись данных, строка "+number,e);}}
        return result;
    }
    public void save(List<Task> tasks) throws IOException {
        Path absolute=path.toAbsolutePath();Path parent=absolute.getParent();Files.createDirectories(parent);Path tmp=Files.createTempFile(parent,"tasks-",".tmp");
        try {List<String> lines=new ArrayList<>();for(Task t:tasks){String kind=t instanceof StudyTask?"STUDY":t instanceof PersonalTask?"PERSONAL":null;if(kind==null)throw new IOException("Неизвестный тип задачи");
            lines.add(t.getId()+";"+kind+";"+t.getPriority()+";"+t.isDone()+";"+Base64.getEncoder().encodeToString(t.getTitle().getBytes(StandardCharsets.UTF_8)));}
            Files.write(tmp,lines,StandardCharsets.UTF_8);try{Files.move(tmp,absolute,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,absolute,StandardCopyOption.REPLACE_EXISTING);}
        } finally {Files.deleteIfExists(tmp);}
    }
}
