package org.example.views;
import org.example.entities.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.*;
import java.time.format.DateTimeFormatter;
/** Presenta el expediente ficticio del paciente por secciones. */
public class PatientHistory {
    public VBox create(Patient p,Runnable save,Runnable back) {
        MedicalHistory h=p.getHistory();
        Button b=new Button("‹  Volver al panel"); b.setOnAction(e->back.run());
        Label title=new Label("Historial del paciente"); title.getStyleClass().add("heading");
        Label avatar=new Label(p.getName().substring(0,1).toUpperCase()); avatar.getStyleClass().add("history-avatar");
        Label name=new Label(p.getName()); name.getStyleClass().add("history-name");
        Label meta=new Label(p.getDocument()+"  ·  "+p.getAge()+" años  ·  "+p.getType()); meta.getStyleClass().add("history-meta");
        Label badge=new Label(p.getCurrent().isAttended()?"Atendido":"Nivel "+p.getCurrent().getLevel()+" · Pendiente"); badge.getStyleClass().addAll("level-badge","level-"+p.getCurrent().getLevel());
        Region gap=new Region(); HBox.setHgrow(gap,Priority.ALWAYS);
        HBox profile=new HBox(16,avatar,new VBox(5,name,meta),gap,badge); profile.setAlignment(Pos.CENTER_LEFT); profile.getStyleClass().add("history-profile");
        // Aquí se usó polimorfismo: cada tipo de paciente aporta su información adicional.
        TabPane tabs=new TabPane();
        tabs.getTabs().addAll(tab("Personal",row(field("Nombre completo",p.getName()),field("Documento",p.getDocument())),row(field("Edad",p.getAge()+" años"),field("Tipo de paciente",p.getType())),field("Contacto / acudiente",p.getAdditionalInformation())), medicalTab(h,save), familyTab(h,save));
        VBox admissions=new VBox(12); DateTimeFormatter format=DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm");
        long finished=p.getAdmissions().stream().filter(Admission::isAttended).count();
        admissions.getChildren().add(row(field("Total de ingresos", ""+p.getAdmissions().size()),field("Finalizados", ""+finished)));
        admissions.getChildren().add(section("Cronología de ingresos"));
        for(Admission a:p.getAdmissions().reversed()) {
            Label date=new Label(a.getDate().format(format)); date.getStyleClass().add("history-key");
            Label badgeStatus=new Label(a.isAttended()?"Atendido":"Pendiente"); badgeStatus.getStyleClass().addAll("level-badge",a.isAttended()?"level-4":"level-3");
            Region space=new Region(); HBox.setHgrow(space,Priority.ALWAYS);
            HBox top=new HBox(10,date,space,badgeStatus);
            VBox entry=new VBox(10,top,section(a.getReason()),row(field("Nivel asignado", "Nivel "+a.getLevel()),field("Espera simulada",a.getWaiting()+" min")),field("Finalización",a.isAttended()?a.getAttended().format(format):"Pendiente"));
            entry.getStyleClass().add("history-entry"); admissions.getChildren().add(entry);
        }
        tabs.getTabs().add(tab("Ingresos",admissions));
        VBox v=new VBox(16,b,title,profile,tabs); v.setPadding(new Insets(22)); VBox.setVgrow(tabs,Priority.ALWAYS); return v;
    }
    private HBox row(VBox... fields){ HBox row=new HBox(14,fields); for(VBox f:fields)HBox.setHgrow(f,Priority.ALWAYS); return row; }
    private VBox field(String title,String value){Label key=new Label(title);key.getStyleClass().add("history-key");Label text=new Label(value);text.setWrapText(true);text.getStyleClass().add("history-value");VBox box=new VBox(8,key,text);box.getStyleClass().add("history-field");box.setMaxWidth(Double.MAX_VALUE);return box;}
    private Tab tab(String title,javafx.scene.Node... nodes){VBox details=new VBox(14,nodes);details.getStyleClass().add("history-details");ScrollPane scroll=new ScrollPane(details);scroll.setFitToWidth(true);Tab t=new Tab(title,scroll);t.setClosable(false);return t;}
    private Label section(String text){Label label=new Label(text);label.getStyleClass().add("history-section");label.setWrapText(true);return label;}
    private TextArea area(String value){TextArea a=new TextArea(value);a.setWrapText(true);a.setPrefRowCount(2);return a;}
    private Tab medicalTab(MedicalHistory h,Runnable save){
        TextArea diseases=area(h.getDiseases()), allergies=area(h.getAllergies()), medications=area(h.getMedications()), observations=area(h.getObservations());
        Label status=new Label(); Button button=new Button("Guardar antecedentes");
        button.setOnAction(e->{try{h.setDiseases(diseases.getText());h.setAllergies(allergies.getText());h.setMedications(medications.getText());h.setObservations(observations.getText());save.run();status.setText("Cambios guardados");}catch(RuntimeException ex){status.setText(ex.getMessage());}});
        return tab("Médico",section("Antecedentes médicos"),row(editor("Enfermedades",diseases),editor("Alergias",allergies)),row(editor("Medicamentos",medications),editor("Observaciones",observations)),new HBox(12,button,status));
    }
    private VBox editor(String title,javafx.scene.Node input){VBox box=new VBox(8,section(title),input);box.getStyleClass().add("history-field");box.setMaxWidth(Double.MAX_VALUE);return box;}
    private Tab familyTab(MedicalHistory h,Runnable save){
        FamilyEditor father=new FamilyEditor("Padre",h.getFather()), mother=new FamilyEditor("Madre",h.getMother());
        Label status=new Label(); Button button=new Button("Guardar antecedentes familiares");
        button.setOnAction(e->{try{FamilyMember f=father.value(),m=mother.value();h.setFather(f);h.setMother(m);save.run();status.setText("Cambios guardados");}catch(RuntimeException ex){status.setText(ex.getMessage());}});
        return tab("Familiar",section("Antecedentes familiares"),row(father.box,mother.box),field("Nota","Los antecedentes familiares no confirman por sí solos una enfermedad hereditaria."),new HBox(12,button,status));
    }
    private class FamilyEditor {
        final VBox box; final CheckBox present=new CheckBox("Familiar registrado"); final TextField name=new TextField(),age=new TextField(); final TextArea background; final String role;
        FamilyEditor(String role,FamilyMember member){this.role=role;present.setSelected(member!=null);name.setPromptText("Nombre completo");age.setPromptText("Edad");background=area(member==null?"":member.getBackground());if(member!=null){name.setText(member.getName());age.setText(""+member.getAge());}VBox fields=new VBox(8,new Label("Nombre"),name,new Label("Edad"),age,new Label("Antecedentes médicos"),background);fields.disableProperty().bind(present.selectedProperty().not());box=new VBox(12,section(role),present,fields);box.getStyleClass().add("history-field");box.setMaxWidth(Double.MAX_VALUE);}
        FamilyMember value(){if(!present.isSelected())return null;try{return new FamilyMember(name.getText(),Integer.parseInt(age.getText()),role,background.getText());}catch(NumberFormatException ex){throw new IllegalArgumentException("Edad inválida: "+role);}}
    }
}
