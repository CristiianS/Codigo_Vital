package org.example.repositories;
import java.util.*;
import java.io.*;
import java.nio.file.*;
import org.example.entities.Patient;
/** Guarda los pacientes ficticios en un archivo local. */
public class PatientRepository {
    private final Path file=Path.of("data","patients.dat");
    private final ArrayList<Patient> data=new ArrayList<>();
    private final boolean initialized;
    public PatientRepository(){
        initialized=Files.exists(file);
        if(initialized)try(ObjectInputStream in=new ObjectInputStream(Files.newInputStream(file))){
            Object value=in.readObject();
            if(!(value instanceof ArrayList<?> list))throw new IOException("Formato inválido");
            for(Object item:list)data.add((Patient)item);
        }catch(IOException|ClassNotFoundException|ClassCastException ex){throw new IllegalStateException("No se pudo leer patients.dat",ex);}
    }
    public boolean isInitialized(){return initialized;}
    public void save(Patient p){data.removeIf(x->x.getDocument().equals(p.getDocument()));data.add(p);persist();}
    public void replace(String oldDocument, Patient patient){data.removeIf(p->p.getDocument().equals(oldDocument));data.add(patient);persist();}
    public Patient find(String d){for(Patient p:data)if(p.getDocument().equals(d))return p;return null;}
    public List<Patient> all(){return new ArrayList<>(data);}
    public void delete(String d){data.removeIf(p->p.getDocument().equals(d));persist();}
    public void persist(){try{Files.createDirectories(file.getParent());Path temp=Files.createTempFile(file.getParent(),"patients-",".tmp");try(ObjectOutputStream out=new ObjectOutputStream(Files.newOutputStream(temp))){out.writeObject(data);}Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING);}catch(IOException ex){throw new IllegalStateException("No se pudieron guardar los pacientes",ex);}}
}
