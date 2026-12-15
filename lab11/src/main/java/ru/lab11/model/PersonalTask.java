package ru.lab11.model;
import java.util.UUID;
public final class PersonalTask extends Task {
    public PersonalTask(UUID id,String title,Priority priority,boolean done){super(id,title,priority,done);}
    @Override public String getKind(){return "Личное";}
    @Override public Task withDone(boolean done){return new PersonalTask(getId(),getTitle(),getPriority(),done);}
}
