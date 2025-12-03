package com.comp301.a09dungeon.model.pieces;

public class Hero extends APiece implements MovablePiece {
  public Hero() {
    super("Hero", "src/main/resources/hero.png");
  }

  @Override
  public CollisionResult collide(Piece other) {
    if (other == null) {
      return new CollisionResult(0, CollisionResult.Result.CONTINUE);
    }

    return switch (other) {
      case Treasure treasure ->
          new CollisionResult(treasure.getValue(), CollisionResult.Result.CONTINUE);
      case Enemy enemy -> new CollisionResult(0, CollisionResult.Result.GAME_OVER);
      case Exit exit -> new CollisionResult(0, CollisionResult.Result.NEXT_LEVEL);
      case Wall wall -> throw new IllegalArgumentException("Hero and Wall cannot collide together");
      default -> throw new IllegalArgumentException("Cannot find piece");
    };
  }
}
