package org.example.entities;
/** FamilyMember: componente de Código Vital. */
public class FamilyMember extends Person {
    private final String relationship, background;
    public FamilyMember(String n,int a,String r,String b) {
        super(n,a);
        relationship=r;
        background=b;
    } public String getType() {
        return relationship;
    } public String getBackground() {
        return background;
    }
}
