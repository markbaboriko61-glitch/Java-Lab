package ru.lab11.model;
import java.util.Objects;
import java.util.UUID;
public abstract class Task {
    private final UUID id; private final String title; private final Priority priority; private final boolean done;
    protected Task(UUID id,String title,Priority priority,boolean done){
        this.id=Objects.requireNonNull(id,"id"); if(title==null || title.isBlank() || title.length()>200)throw new IllegalArgumentException("Название должно содержать от 1 до 200 символов");
        this.title=title.trim();this.priority=Objects.requireNonNull(priority,"priority");this.done=done;
    }
    public UUID getId(){return id;} public String getTitle(){return title;} public Priority getPriority(){return priority;} public boolean isDone(){return done;}
    public abstract String getKind(); public abstract Task withDone(boolean done);
    public String toString(){return (done?"[✓] ":"[ ] ")+title+" — "+getKind()+", "+priority;}
}
