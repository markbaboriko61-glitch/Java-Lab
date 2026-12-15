package ru.lab11.model;
import java.util.UUID;
public final class StudyTask extends Task {
    public StudyTask(UUID id,String title,Priority priority,boolean done){super(id,title,priority,done);}
    @Override public String getKind(){return "Учёба";}
    @Override public Task withDone(boolean done){return new StudyTask(getId(),getTitle(),getPriority(),done);}
}
