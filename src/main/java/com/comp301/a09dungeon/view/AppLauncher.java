package com.comp301.a09dungeon.view;

import com.comp301.a09dungeon.model.Model;
import com.comp301.a09dungeon.model.ModelImpl;
import com.comp301.a09dungeon.controller.Controller;
import com.comp301.a09dungeon.controller.ControllerImpl;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class AppLauncher extends Application {
  @Override
  public void start(Stage stage) {
    stage.setTitle("Chess: The Dungeon Crawler 1.0");

    Model model = new ModelImpl(10, 10);
    Controller c = new ControllerImpl(model);
    View v = new View(c, model);
    TitleScreenView title = new TitleScreenView(c, model);

    BorderPane borderPane = new BorderPane();

    Scene scene = new Scene(borderPane, 800, 800);
    scene.getStylesheets().add("dungeon.css");

    borderPane.setCenter(title.render());
    model.addObserver(v);

    model.addObserver(
        () -> {
          if (model.getStatus() == Model.STATUS.IN_PROGRESS) {
            borderPane.setCenter(v.render());
          } else {
            borderPane.setCenter(title.render());
          }
        });

    stage.setResizable(false);
    stage.setMinWidth(800);
    stage.setMaxWidth(800);
    stage.setMinHeight(700);
    stage.setMaxHeight(700);

    stage.setScene(scene);
    stage.show();
  }

  public static void main(String[] args) {
    Application.launch(args);
  }
}
