package com.comp301.a09dungeon.model;

import com.comp301.a09dungeon.model.board.Board;
import com.comp301.a09dungeon.model.board.BoardImpl;
import com.comp301.a09dungeon.model.board.Posn;
import com.comp301.a09dungeon.model.pieces.CollisionResult;
import com.comp301.a09dungeon.model.pieces.Piece;
import com.comp301.a09dungeon.model.Observer;


import java.util.*;

public class ModelImpl implements Model {
  private final Board board;
  private int curScore;
  private int highScore;
  private int level;
  private STATUS status;
  private final List<Observer> observers;

  public ModelImpl(int width, int height) {
    this.board = new BoardImpl(width, height);
    this.curScore = 0;
    this.highScore = 0;
    this.level = 0;
    this.status = STATUS.END_GAME;
    this.observers = new ArrayList<>();
  }

  public ModelImpl(Board board) {
    this.board = board;
    this.curScore = 0;
    this.highScore = 0;
    this.level = 0;
    this.status = STATUS.END_GAME;
    this.observers = new ArrayList<>();
  }

  @Override
  public int getWidth() {
    return this.board.getWidth();
  }

  @Override
  public int getHeight() {
    return this.board.getHeight();
  }

  @Override
  public Piece get(Posn p) {
    return this.board.get(p);
  }

  @Override
  public int getCurScore() {
    return this.curScore;
  }

  @Override
  public int getHighScore() {
    return this.highScore;
  }

  @Override
  public int getLevel() {
    return this.level;
  }

  @Override
  public STATUS getStatus() {
    return this.status;
  }

  @Override
  public void startGame() {
    this.status = STATUS.IN_PROGRESS;
    this.curScore = 0;
    this.level = 1;
    int enemyCount = this.level + 1;
    int treasureCount = 3;
    int wallCount = 4;

    this.board.init(enemyCount, treasureCount, wallCount);
    notifyObservers();
  }

  @Override
  public void endGame() {
    this.status = STATUS.END_GAME;
    if (this.curScore > this.highScore) {
      this.highScore = this.curScore;
    }
    notifyObservers();
  }

  @Override
  public void moveUp() {
    CollisionResult up = board.moveHero(-1, 0);
    processCollision(up);
  }

  @Override
  public void moveDown() {
    CollisionResult down = board.moveHero(1, 0);
    processCollision(down);
  }

  @Override
  public void moveLeft() {
    CollisionResult left = board.moveHero(0, -1);
    processCollision(left);
  }

  @Override
  public void moveRight() {
    CollisionResult right = board.moveHero(0, 1);
    processCollision(right);
  }

  private void processCollision(CollisionResult collision) {
    this.curScore += collision.getPoints();
    switch (collision.getResults()) {
      case GAME_OVER -> {
        endGame();
      }
      case NEXT_LEVEL -> {
        this.level++;
        int enemyCount = this.level + 1;
        int treasureCount = 3;
        int wallCount = 4;
        this.board.init(enemyCount, treasureCount, wallCount);
        notifyObservers();
      }
      case CONTINUE -> {
        notifyObservers();
      }
    }
  }

  @Override
  public void addObserver(Observer o) {
    if (!this.observers.contains(o) && o != null) {
      this.observers.add(o);
    }
  }

  public void notifyObservers() {
    for (Observer o : this.observers) {
      o.update();
    }
  }
}
