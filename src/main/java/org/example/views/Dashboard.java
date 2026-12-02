package org.example.views;
import java.util.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.example.entities.*;
import org.example.services.*;
/** Dashboard: componente de Código Vital. */
public class Dashboard {
    private final IPatientService service;
    private final String role;
    private final ToggleGroup levels=new ToggleGroup();
    private final Label levelHint=new Label("Selecciona un nivel");
    private final BorderPane root=new BorderPane();
    private final TableView<Patient> table=new TableView<>();
    private final TextField search=new TextField(),doc=new TextField(),name=new TextField(),age=new TextField(),contact=new TextField(),reason=new TextField();
    private final ComboBox<Integer> level=new ComboBox<>();
    private final Label status=new Label();
    private final Label waitingValue=new Label(),criticalValue=new Label(),averageValue=new Label(),attendedValue=new Label();
    private final Label listTitle=new Label("Cola de espera");
    private boolean editing=false;
    private final ComboBox<String> filter=new ComboBox<>();
    private HBox actions;
    private VBox content, list;
    private HBox columns, cards;
    private ScrollPane formScroll;
    private Label title, description;
    private final List<Button> navigation=new ArrayList<>();
    private int page;
    private javafx.animation.Timeline timer;
    public Dashboard(IPatientService s) {
        this(s,"Administrador");
    } public Dashboard(IPatientService s,String role) { service=s; this.role=role;
    } public void show(Stage stage) {
        VBox side=new VBox(12,new Label("✚  Código Vital"));
        side.getStyleClass().add("sidebar");
        Label subtitle=new Label("GESTIÓN HOSPITALARIA"); subtitle.getStyleClass().add("sidebar-caption");
        side.getChildren().add(subtitle);
        String[] names={"⊕  Registrar pacientes","♙  Gestión de pacientes","▥  Reportes"};
        for(int i=0;i<names.length;i++){ final int index=i; Button nav=button(names[i],()->navigate(index)); navigation.add(nav); side.getChildren().add(nav); }
        Region spacer=new Region(); VBox.setVgrow(spacer,Priority.ALWAYS);
        side.getChildren().addAll(spacer,new Label(role),button("Cerrar sesión",()->{timer.stop();service.checkpoint();new Login().show(stage);}));
        root.setLeft(side);
        search.setPromptText("Buscar paciente o motivo");
        search.textProperty().addListener((o,a,b)->refresh());
        column("N.º",p->p.getDocument());
        column("Paciente",p->p.getName()+" · "+p.getAge());
        column("Motivo",p->p.getCurrent().getReason());
        levelColumn();
        column("Espera",p->String.format("%02d min",p.getCurrent().getWaiting()));
        column("Estado",p->p.getCurrent().isAttended()?"Atendido":"Pendiente");
        actionColumn();
        table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        table.setOnMouseClicked(e-> {
            if(e.getClickCount()==2)history();
        });
        actions=new HBox(8,button("Historial",this::history),button("Editar",this::edit),button("Eliminar",this::confirmDelete),button("Atendido",()-> {
            Patient p=selected();if(p!=null) {
                service.attend(p);refresh();
            }
        }));
        listTitle.getStyleClass().add("section-title");
        filter.getItems().addAll("Todos", "Pendientes", "Atendidos");
        filter.setValue("Todos"); filter.setOnAction(e->refresh());
        list=new VBox(0,listTitle,filter,table,actions); actions.setPadding(new Insets(10));
        list.getStyleClass().add("panel");
        VBox.setVgrow(table,Priority.ALWAYS);
        HBox.setHgrow(list,Priority.ALWAYS);
        doc.setPromptText("Documento ficticio");
        name.setPromptText("Nombre");
        age.setPromptText("Edad");
        contact.setPromptText("Contacto / acudiente");
        reason.setPromptText("Motivo de ingreso");
        level.getItems().addAll(1,2,3,4,5);
        level.setPromptText("Nivel asignado manualmente");
        Label formTitle=new Label("Registrar paciente");
        formTitle.getStyleClass().add("section-title");
        Button saveButton=button("Guardar paciente",this::save);
        Button clearButton=button("Limpiar",this::clear);
        clearButton.getStyleClass().add("secondary-button");
        saveButton.setMaxWidth(Double.MAX_VALUE);
        clearButton.setMaxWidth(Double.MAX_VALUE);
        level.setMaxWidth(Double.MAX_VALUE);
        VBox form=new VBox(8,formTitle,new Label("Documento ficticio"),doc,new HBox(8,field("Nombre completo",name),field("Edad",age)),new Label("Contacto / acudiente"),contact,new Label("Motivo de consulta"),reason,new Label("Nivel de triaje"),levelButtons(),levelHint,new HBox(8,saveButton,clearButton),status);
        formScroll=new ScrollPane(form);
        formScroll.setFitToWidth(true);
        formScroll.setPrefWidth(300);
        formScroll.setMinWidth(260);
        form.setPrefWidth(290);
        form.getStyleClass().add("panel");
        status.setWrapText(true);
        columns=new HBox(16,list,formScroll);
        VBox.setVgrow(columns,Priority.ALWAYS);
        title=new Label("Registro de pacientes");
        title.getStyleClass().add("heading");
        cards=new HBox(12,statCard("En espera",waitingValue,"teal"),statCard("Críticos",criticalValue,"red"),statCard("Espera promedio",averageValue,"amber"),statCard("Atendidos hoy",attendedValue,"green"));
        Region gap=new Region(); HBox.setHgrow(gap,Priority.ALWAYS); search.setPrefWidth(270); HBox header=new HBox(12,title,gap,search); header.setAlignment(Pos.CENTER_LEFT); description=new Label(); content=new VBox(12,header,description,cards,columns);
        content.setPadding(new Insets(20));
        root.setCenter(content);
        Scene scene=new Scene(root,1280,780);
        scene.getStylesheets().add(getClass().getResource("/dashboard.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
        navigate(0);
        timer=new javafx.animation.Timeline(new javafx.animation.KeyFrame(javafx.util.Duration.seconds(30),e->{service.checkpoint();if(root.getCenter()==content)refresh();}));
        timer.setCycleCount(javafx.animation.Animation.INDEFINITE); timer.play();
        scene.windowProperty().addListener((o,a,b)->{if(b==null){timer.stop();service.checkpoint();}});
    }
    private void navigate(int index){
        page=index; root.setCenter(content);
        for(Button b:navigation)b.getStyleClass().remove("nav-active"); navigation.get(index).getStyleClass().add("nav-active");
        title.setText(new String[]{"Registro de pacientes","Gestión de pacientes","Reportes"}[index]);
        description.setText(new String[]{"Nuevo ingreso · Simulación académica","Consulta pendientes y atendidos en un solo lugar","Resumen de la actividad registrada"}[index]);
        listTitle.setText(index==0?"Últimos ingresos":"Gestión de pacientes");
        columns.getChildren().clear();
        if(index==2){columns.getChildren().add(report());}else{columns.getChildren().add(list);if(index==0)columns.getChildren().add(formScroll);}
        filter.setVisible(index==1); filter.setManaged(index==1); actions.setVisible(index==1); actions.setManaged(index==1);
        search.setVisible(index!=2); search.setManaged(index!=2); refresh();
    }
    private VBox report(){
        VBox box=new VBox(15); box.getStyleClass().add("panel"); HBox.setHgrow(box,Priority.ALWAYS);
        Label heading=new Label("Distribución de pacientes pendientes"); heading.getStyleClass().add("section-title"); box.getChildren().add(heading);
        var pending=service.all().stream().filter(p->!p.getCurrent().isAttended()).toList();
        for(int i=1;i<=5;i++){final int n=i; long count=pending.stream().filter(p->p.getCurrent().getLevel()==n).count(); ProgressBar bar=new ProgressBar(pending.isEmpty()?0:(double)count/pending.size()); bar.setMaxWidth(Double.MAX_VALUE); Label label=new Label("Nivel "+i+" · "+levelName(i)+" — "+count); box.getChildren().addAll(label,bar);}
        return box;
    }
    private VBox field(String title,TextField input){ VBox box=new VBox(4,new Label(title),input); HBox.setHgrow(box,Priority.ALWAYS); if(input==age)box.setMaxWidth(65); return box; }
    private String levelName(int n){return new String[]{"Crítico","Emergencia","Urgente","Menor","Leve"}[n-1];}
    private HBox levelButtons(){ HBox row=new HBox(6); for(int i=1;i<=5;i++){ ToggleButton b=new ToggleButton(""+i); b.setUserData(i); b.setToggleGroup(levels); b.getStyleClass().addAll("level-choice","level-"+i); b.disableProperty().bind(level.disableProperty()); row.getChildren().add(b); } levels.selectedToggleProperty().addListener((o,a,b)->{level.setValue(b==null?null:(Integer)b.getUserData());levelHint.setText(b==null?"Selecciona un nivel":"Seleccionado: "+levelName((Integer)b.getUserData()));}); return row; }
    private void actionColumn(){ TableColumn<Patient,Void> c=new TableColumn<>("Acciones"); c.setPrefWidth(160); c.setMinWidth(150); c.setCellFactory(x->new TableCell<>(){ protected void updateItem(Void item,boolean empty){super.updateItem(item,empty); if(empty){setGraphic(null);return;} Button h=button("H",()->{table.getSelectionModel().select(getIndex());history();}); Button e=button("✎",()->{table.getSelectionModel().select(getIndex());edit();}); Button d=button("×",()->{table.getSelectionModel().select(getIndex());confirmDelete();}); Button a=button("✓",()->{table.getSelectionModel().select(getIndex()); Patient p=selected(); if(p!=null){service.attend(p);refresh();}}); for(Button b:List.of(h,e,d,a))b.getStyleClass().add("row-action"); setGraphic(new HBox(4,h,e,d,a)); }}); table.getColumns().add(c); }
    private VBox statCard(String title,Label value,String color) {
        value.getStyleClass().add("stat-value");
        Label symbol=new Label(color.equals("teal")?"◷":color.equals("red")?"△":color.equals("amber")?"▥":"✓"); symbol.getStyleClass().addAll("stat-icon",color+"-icon"); Region space=new Region(); HBox.setHgrow(space,Priority.ALWAYS); HBox top=new HBox(new Label(title),space,symbol); VBox card=new VBox(5,top,value);
        card.getStyleClass().addAll("stat-card",color);
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card,Priority.ALWAYS);
        return card;
    }
    private void levelColumn() {
        TableColumn<Patient,String> c=new TableColumn<>("Nivel");
        c.setCellValueFactory(v->new SimpleStringProperty(""+v.getValue().getCurrent().getLevel()));
        c.setCellFactory(col->new TableCell<Patient,String>() {
            @Override protected void updateItem(String item,boolean empty) {
                super.updateItem(item,empty);
                setText(null);
                if(empty||item==null) {setGraphic(null);return;}
                Label badge=new Label("● "+item+" · "+levelName(Integer.parseInt(item)));
                badge.getStyleClass().addAll("level-badge","level-"+item);
                setGraphic(badge);
            }
        });
        table.getColumns().add(c);
    }
    private Button button(String t,Runnable r) {
        Button b=new Button(t);
        b.setOnAction(e->{try{r.run();}catch(RuntimeException ex){notice(ex.getMessage());}});
        return b;
    } private void column(String n,java.util.function.Function<Patient,String> f) {
        TableColumn<Patient,String> c=new TableColumn<>(n); c.setPrefWidth(n.equals("Paciente")||n.equals("Motivo")?165:110);
        c.setCellValueFactory(v->new SimpleStringProperty(f.apply(v.getValue())));
        table.getColumns().add(c);
    } private void refresh() {
        List<Patient> all=service.all();
        var waiting=all.stream().filter(p->!p.getCurrent().isAttended()).toList();
        long critical=waiting.stream().filter(p->p.getCurrent().getLevel()==1).count();
        double average=waiting.stream().mapToLong(p->p.getCurrent().getWaiting()).average().orElse(0);
        waitingValue.setText(""+waiting.size());
        criticalValue.setText(""+critical);
        averageValue.setText(String.format("%.0f min",average));
        attendedValue.setText(""+(all.stream().flatMap(p->p.getAdmissions().stream()).filter(a->a.isAttended()&&a.getAttended().toLocalDate().equals(java.time.LocalDate.now())).count()));
        String s=search.getText().toLowerCase(Locale.ROOT);
        Patient previous=table.getSelectionModel().getSelectedItem();
        var order=page==0?Comparator.comparing((Patient p)->p.getCurrent().getDate()).reversed():Comparator.comparingInt((Patient p)->p.getCurrent().getLevel()).thenComparing(Comparator.comparingLong((Patient p)->p.getCurrent().getWaiting()).reversed());
        table.setItems(FXCollections.observableArrayList(all.stream().filter(p->page!=1||"Todos".equals(filter.getValue())||("Atendidos".equals(filter.getValue())==p.getCurrent().isAttended())).filter(p->p.getName().toLowerCase(Locale.ROOT).contains(s)||p.getDocument().toLowerCase(Locale.ROOT).contains(s)||p.getCurrent().getReason().toLowerCase(Locale.ROOT).contains(s)).sorted(order).limit(page==0?5:Long.MAX_VALUE).toList()));
        if(previous!=null)table.getSelectionModel().select(previous);
    } private Patient selected() {
        Patient p=table.getSelectionModel().getSelectedItem();
        if(p==null)notice("Selecciona un paciente");
        return p;
    } private void history() {
        Patient p=selected();
        if(p!=null)root.setCenter(new PatientHistory().create(p,service::checkpoint,()-> {
            root.setCenter(content);refresh();
        }));
    } private void edit() {
        Patient p=selected();
        if(p==null)return;
        navigate(0);
        editing=true;
        doc.setText(p.getDocument());
        doc.setDisable(true);
        name.setText(p.getName());
        age.setText(String.valueOf(p.getAge()));
        contact.setText(p.getAdditionalInformation().split(": ",2)[1]);
        reason.setText(p.getCurrent().getReason());
        level.setValue(p.getCurrent().getLevel()); for(Toggle t:levels.getToggles())if(t.getUserData().equals(level.getValue()))levels.selectToggle(t);
        reason.setDisable(true);
        level.setDisable(true);
        status.setText("Editando datos personales");
    } private void save() {
        try {
            if(level.getValue()==null)throw new IllegalArgumentException("Selecciona un nivel");
            service.save(doc.getText(),name.getText(),Integer.parseInt(age.getText()),contact.getText(),reason.getText(),level.getValue(),editing);
            clear();
            refresh();
            status.setText("Guardado correctamente");
        }
        catch(RuntimeException e) {
            status.setText(e instanceof NumberFormatException?"Edad inválida":e.getMessage());
        }
    } private void clear() {
        editing=false;
        doc.setDisable(false);
        reason.setDisable(false);
        level.setDisable(false);
        for(TextField f:List.of(doc,name,age,contact,reason))f.clear();
        level.setValue(null); levels.selectToggle(null);
        status.setText("");
    } private void confirmDelete() {
        Patient p=selected();
        if(p==null)return;
        if(!role.equals("Administrador")){notice("Solo el administrador puede eliminar");return;}
        VBox confirm=new VBox(15,new Label("¿Eliminar el registro de "+p.getName()+"?"),button("Confirmar eliminación",()-> {
            service.delete(p);clear();root.setCenter(content);refresh();
        }),button("Cancelar",()->root.setCenter(content)));
        confirm.getStyleClass().add("panel");
        root.setCenter(confirm);
    }
    private void notice(String message) {
        Label text = new Label(message);
        text.setWrapText(true);
        VBox panel = new VBox(15, text, button("Volver", () -> root.setCenter(content)));
        panel.getStyleClass().add("panel");
        root.setCenter(panel);
    }
}
