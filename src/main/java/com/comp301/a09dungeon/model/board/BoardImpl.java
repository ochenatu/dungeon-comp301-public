package com.comp301.a09dungeon.model.board;

import com.comp301.a09dungeon.model.pieces.*;
import java.util.Random;
import java.util.List;
import java.util.ArrayList;

public class BoardImpl implements Board {
  private final int width; // just in case
  private final int height; // just in case
  private final Piece[][] board;
  private Hero hero;
  private final Random random;

  public BoardImpl(int width, int height) {
    this.width = width;
    this.height = height;
    this.random = new Random();
    this.board = new Piece[height][width];
  }

  public BoardImpl(Piece[][] set) {
    this.width = set[0].length;
    this.height = set.length;
    this.random = new Random();
    this.board = new Piece[height][width];

    // Copies set's pieces onto the board
    for (int i = 0; i < this.height; i++) {
      for (int j = 0; j < this.width; j++) {
        this.board[i][j] = set[i][j];
        if (set[i][j] instanceof Hero) {
          this.hero = (Hero) set[i][j];
        }
      }
    }
  }

  @Override
  public void init(int enemies, int treasures, int walls) {
    for (int i = 0; i < this.height; i++) {
      for (int j = 0; j < this.width; j++) {
        this.board[i][j] = null;
      }
    }

    hero = new Hero();
    place(hero);
    place(new Exit());

    for (int i = 0; i < enemies; i++) {
      if (!place(new Enemy())) {
        throw new IllegalArgumentException("Cannot fit enemies");
      }
    }

    for (int i = 0; i < treasures; i++) {
      if (!place(new Treasure())) {
        throw new IllegalArgumentException("Cannot fit treasures");
      }
    }

    for (int i = 0; i < walls; i++) {
      if (!place(new Wall())) {
        throw new IllegalArgumentException("Cannot fit walls");
      }
    }
  }

  private boolean place(Piece piece) {
    int x = random.nextInt(this.height);
    int y = random.nextInt(this.width);
    int tries = 1;

    // Tries to ensure an empty space
    while (this.board[x][y] != null) {
      x = random.nextInt(this.height);
      y = random.nextInt(this.width);
      tries++;

      if (tries > 10) {
        return false; // Could not find space
      }
    }

    // If an empty space
    if (this.board[x][y] == null) {
      Posn posn = new Posn(x, y);
      piece.setPosn(posn);
      this.board[x][y] = piece;
      return true;
    }
    return false; // Just in case
  }

  @Override
  public int getWidth() {
    return this.width;
  }

  @Override
  public int getHeight() {
    return this.height;
  }

  @Override
  public Piece get(Posn posn) {
    if (posn == null || !checkBounds(posn)) {
      return null;
    }
    return this.board[posn.getRow()][posn.getCol()];
  }

  @Override
  public void set(Piece p, Posn newPos) {
    if (p == null || newPos == null || !checkBounds(newPos)) {
      return;
    }

    int x = newPos.getRow();
    int y = newPos.getCol();

    p.setPosn(newPos);
    this.board[x][y] = p;

    if (p instanceof Hero) {
      hero = (Hero) p;
    }
  }

  @Override
  public CollisionResult moveHero(int drow, int dcol) {
    if (this.hero == null || this.hero.getPosn() == null) {
      return new CollisionResult(0, CollisionResult.Result.CONTINUE);
    }

    Posn initial = hero.getPosn();
    int movedRow = initial.getRow() + drow;
    int movedCol = initial.getCol() + dcol;
    Posn fin = new Posn(movedRow, movedCol);

    Piece requested = get(fin); // Get the piece of the requested position
    if (!checkBounds(fin) || requested instanceof Wall) {
      return new CollisionResult(0, CollisionResult.Result.CONTINUE);
    }

    this.board[initial.getRow()][initial.getCol()] = null;
    hero.setPosn(fin);

    CollisionResult heroCollision = hero.collide(requested);

    this.board[movedRow][movedCol] = hero;

    if (heroCollision.getResults() == CollisionResult.Result.NEXT_LEVEL) {
      return heroCollision;
    }

    CollisionResult enemyCollision = moveEnemies();

    return finalChecks(heroCollision, enemyCollision);
  }

  private CollisionResult moveEnemies() {
    List<Enemy> enemies = new ArrayList<>();
    for (int i = 0; i < this.height; i++) {
      for (int j = 0; j < this.width; j++) {
        if (this.board[i][j] instanceof Enemy) {
          enemies.add((Enemy) this.board[i][j]);
        }
      }
    }

    // Base result
    CollisionResult returnedResult = new CollisionResult(0, CollisionResult.Result.CONTINUE);

    for (Enemy enemy : enemies) {
      CollisionResult individualCollision = moveEnemy(enemy);
      if (individualCollision.getResults() == CollisionResult.Result.GAME_OVER) {
        returnedResult =
            new CollisionResult(
                returnedResult.getPoints() + individualCollision.getPoints(),
                CollisionResult.Result.GAME_OVER);
      } else {
        returnedResult =
            new CollisionResult(
                returnedResult.getPoints() + individualCollision.getPoints(),
                returnedResult.getResults());
      }
    }
    return returnedResult;
  }

  private CollisionResult moveEnemy(Enemy enemy) {
    if (enemy.getPosn() == null) {
      return new CollisionResult(0, CollisionResult.Result.CONTINUE);
    }

    Posn enemyPosition = enemy.getPosn();

    int tries = 0;
    while (tries < 20) {
      int x = this.random.nextInt(3) - 1;
      int y = this.random.nextInt(3) - 1;

      // Check if did not move or moved in 2 directions
      if ((x == 0 && y == 0) || (x != 0 && y != 0)) {
        tries++;
        continue;
      }

      int movedRow = enemyPosition.getRow() + x;
      int movedCol = enemyPosition.getCol() + y;
      Posn movedPosition = new Posn(movedRow, movedCol);

      // Cannot move out of bounds
      if (!checkBounds(movedPosition)) {
        tries++;
        continue;
      }

      Piece requested = get(movedPosition);
      // Cannot collide constraints
      if (requested instanceof Wall || requested instanceof Enemy || requested instanceof Exit) {
        tries++;
        continue;
      }

      this.board[enemyPosition.getRow()][enemyPosition.getCol()] = null;
      enemy.setPosn(movedPosition);
      this.board[movedRow][movedCol] = enemy;
      CollisionResult fin = enemy.collide(requested);
      return fin;
    }
    // If enemy is trapped (>4 tries)
    return new CollisionResult(0, CollisionResult.Result.CONTINUE);
  }

  private boolean checkBounds(Posn posn) {
    int x = posn.getRow();
    int y = posn.getCol();
    return x >= 0 && y >= 0 && x < this.height && y < this.width;
  }

  private CollisionResult finalChecks(CollisionResult heroC, CollisionResult enemyC) {
    int pts = heroC.getPoints() + enemyC.getPoints();
    // Check 1 = Next level
    if (heroC.getResults() == CollisionResult.Result.NEXT_LEVEL) {
      return new CollisionResult(pts, CollisionResult.Result.NEXT_LEVEL);
    }
    // Check 2 = Game Over
    if (heroC.getResults() == CollisionResult.Result.GAME_OVER
        || enemyC.getResults() == CollisionResult.Result.GAME_OVER) {
      return new CollisionResult(pts, CollisionResult.Result.GAME_OVER);
    }
    // Check 3 = Continue game
    return new CollisionResult(pts, CollisionResult.Result.CONTINUE);
  }
}
