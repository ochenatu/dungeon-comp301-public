package com.comp301.a09dungeon.model.pieces;

public class Treasure extends APiece {
  private final int treasureVal;

  public Treasure() {
    super("Treasure", "src/main/resources/treasure.png");
    this.treasureVal = 50;
  }

  public int getValue() {
    return this.treasureVal;
  }
}
