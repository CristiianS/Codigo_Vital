package org.example.services;
import java.util.List;
import org.example.entities.*;
/** IPatientService: componente de Código Vital. */
public interface IPatientService {
    List<Patient> all();
    void save(String d,String n,int age,String contact,String reason,int level,boolean edit);
    void delete(Patient p);
    void attend(Patient p);
    void checkpoint();
}
