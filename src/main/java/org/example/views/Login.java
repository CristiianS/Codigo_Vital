package org.example.views;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.*;
import javafx.scene.paint.Color;
import javafx.geometry.*;
import javafx.stage.Stage;
import org.example.services.*;
/** Pantalla de acceso del sistema. */
public class Login {
    public void show(Stage stage) {
        Label mark=new Label("+"); mark.getStyleClass().add("brand-mark");
        Label hospital=new Label("Hospital Triage"); hospital.getStyleClass().add("hospital");
        HBox logo=new HBox(12,mark,hospital); logo.setAlignment(Pos.CENTER_LEFT);
        Label first=new Label("Código"); first.getStyleClass().add("brand-title");
        Label second=new Label("Vital"); second.getStyleClass().addAll("brand-title","accent");
        HBox title=new HBox(12,first,second);
        Label slogan=new Label("Clasificar es salvar: cada segundo cuenta\ncuando la vida está en riesgo."); slogan.getStyleClass().add("slogan"); slogan.setWrapText(true);
        VBox brand=new VBox(22,logo,title,slogan,feature("Registro rápido de pacientes"),feature("Cinco niveles de prioridad por color"),feature("Cola ordenada según la urgencia"));
        brand.setPadding(new Insets(48,45,40,55));
        StackPane left=new StackPane(); left.getStyleClass().add("login-brand");
        Circle circle=new Circle(185,Color.web("#ffffff",0.045)); circle.setMouseTransparent(true); StackPane.setAlignment(circle,Pos.TOP_RIGHT);
        Polyline pulse=new Polyline(0,30,180,30,200,0,228,60,252,15,270,30,600,30); pulse.setStroke(Color.web("#56c9cd",0.35)); pulse.setStrokeWidth(2); StackPane.setAlignment(pulse,Pos.BOTTOM_CENTER); StackPane.setMargin(pulse,new Insets(0,0,30,0));
        left.getChildren().addAll(circle,pulse,brand); left.setMinWidth(0);
        Label welcome=new Label("Bienvenido"); welcome.getStyleClass().add("welcome");
        Label heading=new Label("Iniciar sesión"); heading.getStyleClass().add("heading");
        TextField user=new TextField(); user.setPromptText("nombre.apellido");
        PasswordField pass=new PasswordField(); pass.setPromptText("Tu contraseña");
        Label status=new Label("Simulación académica · Datos ficticios"); status.getStyleClass().add("muted"); status.setWrapText(true);
        Button enter=new Button("Entrar"); enter.setMaxWidth(Double.MAX_VALUE); enter.setDefaultButton(true);
        enter.setOnAction(e->{ try { String role=new AuthService().login(user.getText(),pass.getText()); if(role==null)status.setText("Credenciales incorrectas"); else new Dashboard(new PatientServiceImpl(role),role).show(stage); } catch(RuntimeException ex){status.setText(ex.getMessage());} });
        VBox form=new VBox(13,welcome,heading,new Label("Usuario"),user,new Label("Contraseña"),pass,enter,status); form.getStyleClass().add("login-form"); form.setMaxSize(370,Region.USE_PREF_SIZE);
        StackPane right=new StackPane(form); right.setPadding(new Insets(28)); right.setMinWidth(0);
        HBox root=new HBox(left,right); root.getStyleClass().add("login-root"); HBox.setHgrow(right,Priority.ALWAYS); left.prefWidthProperty().bind(root.widthProperty().multiply(.55));
        Scene scene=new Scene(root,1200,720); scene.getStylesheets().add(getClass().getResource("/dashboard.css").toExternalForm()); stage.setTitle("Código Vital - Iniciar sesión"); stage.setScene(scene); stage.show();
    }
    private HBox feature(String text){ Label check=new Label("✓"); check.getStyleClass().add("feature-check"); Label label=new Label(text); label.getStyleClass().add("feature-text"); HBox row=new HBox(12,check,label); row.setAlignment(Pos.CENTER_LEFT); return row; }
}
