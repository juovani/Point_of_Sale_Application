import javafx.stage.Stage;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Login{
    public void show(Stage stage){

        TextField username = new TextField();
        username.setPromptText("Username...");
        PasswordField password = new PasswordField();
        password.setPromptText("Password...");
        Button loginBtn = new Button("Login");
        Button signUp = new Button("SignUp");
        Label msg = new Label();

        VBox root = new VBox(10,
                username,
                password,
                loginBtn,
                signUp,
                msg
        );

        root.setPadding(new Insets(20));

        signUp.setOnAction( e -> {
            if(!username.getText().isEmpty() && !password.getText().isEmpty()){
                if(!foundUser(username.getText(), password.getText())){
                    storeNamePass(username.getText(), password.getText());
                    POSApp pos = new POSApp();
                    pos.show(new Stage());
                    stage.close();
                }
            } else {
                msg.setText("Enter Username & Password");
            }
        });

        loginBtn.setOnAction(e -> {
            // take off to work
//            POSApp pos = new POSApp();
//            pos.show(new Stage());
//            stage.close();
            // until here

            if(foundUser(username.getText(), password.getText())){
                POSApp pos = new POSApp();
                pos.show(new Stage());
                stage.close();
            } else{
                username.clear();
                password.clear();
                msg.setText("Wrong:  Username / Password");
            }
        });
        stage.setScene(new Scene(root, 300, 250));
        stage.setTitle("Login");
        stage.show();
    }

    public static void storeNamePass(String username, String password){
        try (Connection con = Database.connect()){
            String sql = "INSERT INTO login_info(username, password) VALUES (?, ?)";
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);

            stmt.executeUpdate();

        } catch (Exception e){
            e.printStackTrace();
        }
    }
    public static boolean foundUser(String username, String password){
        try (Connection con =  Database.connect()){
            String sql = "SELECT * FROM login_info WHERE username = ? AND password = ?";
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();
            if(rs.next()){
                return true;
            }


        } catch (Exception e){
            e.printStackTrace();
        }
        return false;
    }
}
