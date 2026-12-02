package org.example.entities;
import java.util.*;
/** Patient: componente de Código Vital. */
public abstract class Patient extends Person {
    private final String document;
    private MedicalHistory history=new MedicalHistory();
    private final List<Admission> admissions=new ArrayList<>();
    public Patient(String d,String n,int a) {
        super(n,a);
        if(d.isBlank())throw new IllegalArgumentException("Documento requerido");
        document=d.trim();
    } public String getDocument() {
        return document;
    } public MedicalHistory getHistory() {
        return history;
    } public List<Admission> getAdmissions() {
        return List.copyOf(admissions);
    } public Admission getCurrent() {
        return admissions.get(admissions.size()-1);
    } public void addAdmission(Admission a) {
        admissions.add(a);
    } public void copyHistory(Patient p) {
        history=p.history;
        admissions.addAll(p.admissions);
    } public abstract String getAdditionalInformation();
}
