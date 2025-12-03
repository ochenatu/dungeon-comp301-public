package com.comp301.a09dungeon.view;

import com.comp301.a09dungeon.controller.Controller;
import com.comp301.a09dungeon.model.Model;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
import javafx.scene.layout.VBox;

public class TitleScreenView implements FXComponent {
    private final Controller controller;
    private final Model model;

    public TitleScreenView(Controller controller, Model model) {
        this.controller = controller;
        this.model = model;
    }

    @Override
    public Parent render() {
        Image titleLogo = new Image("title-image.png");
        ImageView titleView = new ImageView(titleLogo);
        titleView.setPreserveRatio(true);
        titleView.setFitWidth(400);

        Text highScore = new Text("High Score: " + model.getHighScore());
        Text previousScore = new Text("Last Score: " + model.getCurScore());

        Button startButton = new Button("Start Game");
        startButton.setOnAction(e -> controller.startGame());

        VBox vbox = new VBox(10, titleView, highScore, previousScore, startButton);
        vbox.setAlignment(Pos.CENTER);
        vbox.setTranslateY(-55);

        BackgroundImage background = new BackgroundImage(
                new Image("title-background.png"),
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true)
        );

        StackPane pane = new StackPane(vbox);
        pane.setBackground(new Background(background));

        return pane;
    }
}
