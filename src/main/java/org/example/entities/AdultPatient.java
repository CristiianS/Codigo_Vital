package org.example.entities;
// Aquí se usó herencia: AdultPatient extiende Patient.
/** AdultPatient: componente de Código Vital. */
public class AdultPatient extends Patient {
    private final String contact;
    public AdultPatient(String d,String n,int a,String c) {
        super(d,n,a);
        contact=c;
    } public String getType() {
        return "Adulto";
    } public String getAdditionalInformation() {
        return "Contacto: "+contact;
    }
}
