package org.example.entities;
// Aquí se usó herencia: MinorPatient extiende Patient.
/** MinorPatient: componente de Código Vital. */
public class MinorPatient extends Patient {
    private final String contact;
    public MinorPatient(String d,String n,int a,String c) {
        super(d,n,a);
        contact=c;
    } public String getType() {
        return "Menor";
    } public String getAdditionalInformation() {
        return "Acudiente: "+contact;
    }
}
