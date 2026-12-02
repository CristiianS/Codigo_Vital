package org.example.services;
import java.util.*;
import java.time.*;
import org.example.entities.*;
import org.example.repositories.*;
/** PatientServiceImpl: componente de Código Vital. */
public class PatientServiceImpl implements IPatientService {
    private final PatientRepository repo=new PatientRepository();
    private final String role;
    public PatientServiceImpl() { this("Administrador"); }
    public PatientServiceImpl(String role) {
        this.role=role;
        String[] documents = {"CC 42861973", "CC 1038647291", "TI 1095837264", "CC 1064829157", "CC 52739184", "CC 19648372"};
        if(repo.isInitialized()) {
            for(int i=0;i<documents.length;i++) {
                Patient old=repo.find("DEMO-00"+(i+1));
                if(old!=null && repo.find(documents[i])==null) {
                    Patient updated=make(documents[i],old.getName(),old.getAge(),old.getAdditionalInformation().replaceFirst("^[^:]+: ",""));
                    updated.copyHistory(old);
                    repo.replace(old.getDocument(),updated);
                }
            }
            return;
        }
        String[] names= {
            "Marta Rojas","Julián Pardo","Sofía Arévalo","Camilo Ortega","Laura Quintero","Andrés Cuello"
        };
        int[] ages= {
            54,31,8,27,45,62
        }, levels= {
            1,2,3,3,4,5
        }, minutes= {
            2,8,21,34,47,58
        };
        String[] reasons= {
            "Caso simulado A","Caso simulado B","Caso simulado C","Caso simulado D","Caso simulado E","Caso simulado F"
        };
        for(int i=0;i<names.length;i++) {
            Patient p=make(documents[i],names[i],ages[i],"Sin registro");
            p.addAdmission(new Admission(reasons[i],levels[i],LocalDateTime.now().minusMinutes(minutes[i])));
            repo.save(p);
        } MedicalHistory h=repo.find(documents[0]).getHistory();
        h.setDiseases("Diabetes tipo 2 e hipertensión (ficticio)");
        h.setFather(new FamilyMember("José Rojas",75,"Padre","Sin antecedentes reportados"));
        h.setMother(new FamilyMember("Elena Martínez",74,"Madre","Diabetes tipo 2"));
        h.setObservations("Antecedente familiar; no demuestra herencia directa.");
        h=repo.find(documents[2]).getHistory();
        h.setFather(new FamilyMember("Daniel Arévalo",35,"Padre","Sin antecedentes reportados"));
        h.setMother(new FamilyMember("Carolina Martínez",33,"Madre","Sin registro"));
        repo.persist();
    } private Patient make(String d,String n,int a,String c) {
        return a<18?new MinorPatient(d,n,a,c):new AdultPatient(d,n,a,c);
    } public List<Patient> all() {
        return repo.all();
    } public void save(String d,String n,int a,String c,String reason,int level,boolean edit) {
        d=d.trim().toUpperCase(Locale.ROOT).replaceAll("\\s+", " ");
        if(d.matches("[0-9]{5,10}")) d=(a<18?"TI ":"CC ")+d;
        if(!d.matches("(CC|TI|RC) [0-9]{5,10}")) throw new IllegalArgumentException("Documento: CC, TI o RC y 5 a 10 dígitos");
        Patient old=repo.find(d);
        if(edit&&old==null)throw new IllegalArgumentException("Paciente no encontrado");
        if(!edit&&old!=null&&!old.getCurrent().isAttended())throw new IllegalArgumentException("Ya tiene un ingreso pendiente");
        Patient p=make(d,n,a,c);
        if(old!=null)p.copyHistory(old);
        if(!edit)p.addAdmission(new Admission(reason,level,LocalDateTime.now()));
        repo.save(p);
    } public void delete(Patient p) {
        if(!"Administrador".equals(role)) throw new IllegalStateException("Solo el administrador puede eliminar");
        repo.delete(p.getDocument());
    }
    public void checkpoint(){repo.persist();}
    public void attend(Patient p) {
        p.getCurrent().attend();
        repo.persist();
    }
}
