package org.example.entities;
// Aquí se usó abstracción: Person define los datos y métodos comunes.
/** Person: componente de Código Vital. */
public abstract class Person implements java.io.Serializable {
    private static final long serialVersionUID=1L;
    // Aquí se usó encapsulación: los atributos son privados.
    private String name;
    private int age;
    public Person(String name,int age) {
        setName(name);
        setAge(age);
    } public String getName() {
        return name;
    } public int getAge() {
        return age;
    } public void setName(String n) {
        if(n==null||n.isBlank())throw new IllegalArgumentException("Nombre requerido");
        name=n.trim();
    } public void setAge(int a) {
        if(a<0||a>120)throw new IllegalArgumentException("Edad inválida");
        age=a;
    } public abstract String getType();
}
