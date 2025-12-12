package com.comp301.a09dungeon.view;

import com.comp301.a09dungeon.model.board.Board;
import com.comp301.a09dungeon.model.board.BoardImpl;
import com.comp301.a09dungeon.model.board.Posn;
import com.comp301.a09dungeon.model.pieces.*;

import com.comp301.a09dungeon.controller.Controller;
import com.comp301.a09dungeon.model.Model;
import com.comp301.a09dungeon.model.Observer;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.image.Image;
import javafx.scene.paint.ImagePattern;

public class View implements FXComponent, Observer {
  private final Controller controller;
  private final Model model;
  private GridPane grid;
  private Text info;
  private Text score;
  private Text level;
  private Text status;
  private static final int SET_SIZE = 40;

  private final Image whiteKingHero = new Image("white-king.png");
  private final Image blackPawnEnemy = new Image("black-pawn.png");
  private final Image whiteKnightTreasure = new Image("white-knight.png");
  private final Image blackRookWall = new Image("black-rook.png");
  private final Image whiteQueenExit = new Image("white-queen.png");

  public View(Controller c, Model model) {
    this.controller = c;
    this.model = model;
  }

  public Parent render() {
    BorderPane borderPane = new BorderPane();
    borderPane.setPrefSize(800, 700);

    VBox topPanel = new VBox(10);
    topPanel.setStyle("-fx-padding: 10; -fx-background-color: #f0f0f0;");

    info = new Text("Rally the knights, avoid the devilish pawns, and save the queen!");
    score = new Text("Score: 0");
    level = new Text("Level: 0");
    status = new Text("Status: END_GAME");

    topPanel
        .getChildren()
        .addAll(new Text("Chess: The Dungeon Crawler"), info, new Text(""), level, score, status);
    topPanel.setAlignment(Pos.CENTER);
    borderPane.setTop(topPanel);

    grid = new GridPane();
    grid.setStyle("-fx-border-color: black; -fx-border-width: 2;");
    grid.setAlignment(Pos.CENTER);
    grid.setHgap(0);
    grid.setVgap(0);
    borderPane.setCenter(grid);

    Button upButton = new Button("↑");
    Button downButton = new Button("↓");
    Button leftButton = new Button("←");
    Button rightButton = new Button("→");

    upButton.setOnAction(e -> controller.moveUp());
    downButton.setOnAction(e -> controller.moveDown());
    leftButton.setOnAction(e -> controller.moveLeft());
    rightButton.setOnAction(e -> controller.moveRight());

    VBox verticalControls = new VBox(5, upButton, downButton);
    verticalControls.setAlignment(Pos.CENTER);

    HBox horizontalControls = new HBox(10, leftButton, verticalControls, rightButton);
    horizontalControls.setAlignment(Pos.CENTER);
    horizontalControls.setStyle("-fx-padding: 10;");
    horizontalControls.setBackground(Background.fill(Color.WHITE));
    borderPane.setBottom(horizontalControls);

    update();

    BackgroundImage background =
        new BackgroundImage(
            new Image("chess-background.jpg"),
            BackgroundRepeat.NO_REPEAT,
            BackgroundRepeat.NO_REPEAT,
            BackgroundPosition.CENTER,
            new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true));

    borderPane.setBackground(new Background(background));

    borderPane.setOnKeyPressed(this::ifKeysPressed);
    borderPane.setFocusTraversable(true);
    borderPane.requestFocus();

    return borderPane;
  }

  private void ifKeysPressed(KeyEvent e) {
    KeyCode code = e.getCode();

    switch (code) {
      case LEFT, A -> controller.moveLeft();
      case RIGHT, D -> controller.moveRight();
      case UP, W -> controller.moveUp();
      case DOWN, S -> controller.moveDown();
      case SPACE -> controller.startGame();
      default -> {}
    }
    e.consume();
  }

  @Override
  public void update() {
    if (score == null || level == null || status == null || grid == null) {
      return;
    }

    score.setText("Score: " + model.getCurScore());
    level.setText("Level: " + model.getLevel());
    status.setText("Status: " + model.getStatus());

    grid.getChildren().clear();

    int width = model.getWidth();
    int height = model.getHeight();

    for (int i = 0; i < height; i++) {
      for (int j = 0; j < width; j++) {
        Posn pos = new Posn(i, j);
        Piece piece = model.get(pos);

        Rectangle rect = new Rectangle(SET_SIZE, SET_SIZE);
        rect.setStroke(Color.BLACK);
        rect.setStrokeWidth(1);

        boolean colorSwitch = (i + j) % 2 == 0;
        rect.setFill(colorSwitch ? Color.DARKGRAY : Color.WHITE);

        Rectangle piecesRect = new Rectangle(SET_SIZE, SET_SIZE);
        piecesRect.setStroke(Color.TRANSPARENT);
        piecesRect.setFill(Color.TRANSPARENT);

        switch (piece) {
          case null -> {}
          case Hero hero -> piecesRect.setFill(Color.rgb(0, 0, 255, 0.6));
          case Enemy enemy -> piecesRect.setFill(Color.rgb(255, 0, 0, 0.6));
          case Treasure treasure -> piecesRect.setFill(Color.rgb(255, 215, 0, 0.6));
          case Exit exit -> piecesRect.setFill(Color.rgb(0, 255, 0, 0.6));
          default -> {}
        }

        Rectangle pieceImages = new Rectangle(SET_SIZE, SET_SIZE);
        pieceImages.setStroke(Color.TRANSPARENT);
        pieceImages.setFill(Color.TRANSPARENT);

        switch (piece) {
          case null -> {}
          case Hero hero -> pieceImages.setFill(new ImagePattern(whiteKingHero));
          case Enemy enemy -> pieceImages.setFill(new ImagePattern(blackPawnEnemy));
          case Treasure treasure -> pieceImages.setFill(new ImagePattern(whiteKnightTreasure));
          case Wall wall -> pieceImages.setFill(new ImagePattern(blackRookWall));
          case Exit exit -> pieceImages.setFill(new ImagePattern(whiteQueenExit));
          default -> {}
        }

        StackPane each = new StackPane(rect, piecesRect, pieceImages);
        grid.add(each, j, i);
      }
    }
  }
}
