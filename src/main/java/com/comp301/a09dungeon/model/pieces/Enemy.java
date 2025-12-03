package com.comp301.a09dungeon.model.pieces;

public class Enemy extends APiece implements MovablePiece {

  public Enemy() {
    super("Enemy", "src/main/resources/enemy.png");
  }

  @Override
  public CollisionResult collide(Piece other) {
    if (other == null) {
      return new CollisionResult(0, CollisionResult.Result.CONTINUE);
    }

    return switch (other) {
      case Treasure treasure -> new CollisionResult(0, CollisionResult.Result.CONTINUE);
      case Hero hero -> new CollisionResult(0, CollisionResult.Result.GAME_OVER);
      case Exit exit ->
          throw new IllegalArgumentException("Enemy and Exit cannot collide together");
      case Wall wall ->
          throw new IllegalArgumentException("Enemy and Wall cannot collide together");
      default -> throw new IllegalArgumentException("Cannot find piece");
    };
  }
}
