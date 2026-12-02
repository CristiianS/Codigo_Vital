package org.example.entities;
/** MedicalHistory: componente de Código Vital. */
public class MedicalHistory implements java.io.Serializable {
    private static final long serialVersionUID=1L;
    private String diseases="Sin registro", allergies="Sin registro", medications="Sin registro", observations="Sin registro";
    private FamilyMember father,mother;
    public String getDiseases() {
        return diseases;
    } public String getAllergies() {
        return allergies;
    } public String getMedications() {
        return medications;
    } public String getObservations() {
        return observations;
    } public FamilyMember getFather() {
        return father;
    } public FamilyMember getMother() {
        return mother;
    } public void setDiseases(String s) {
        diseases=s;
    } public void setAllergies(String s) {
        allergies=s;
    } public void setMedications(String s) {
        medications=s;
    } public void setObservations(String s) {
        observations=s;
    } public void setFather(FamilyMember f) {
        father=f;
    } public void setMother(FamilyMember m) {
        mother=m;
    }
}
