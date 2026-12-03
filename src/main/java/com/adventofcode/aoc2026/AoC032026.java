package com.adventofcode.aoc2026;

import static com.adventofcode.utils.Utils.HASH;

import com.adventofcode.Solution;
import com.adventofcode.utils.Utils;
import java.util.stream.Stream;

class AoC032026 implements Solution {

  @Override
  public String solveFirstPart(final Stream<String> input) {
    return solve( input, true );
  }

  @Override
  public String solveSecondPart(final Stream<String> input) {
    return solve( input, false );
  }

  private String solve(final Stream<String> input, final boolean first) {
    long result = 0;
    final var grid = getGrid( input );
    for ( int i = 0; i < grid.length; i++ ) {
      for ( int j = 0; j < grid[i].length; j++ ) {
        if ( grid[i][j] == HASH ) {
          result += countSquares( grid, i, j, !first );
        }
      }
    }
    return Utils.itoa( result );
  }

  private static long countSquares(final Character[][] grid, final int i1, final int j1,
      final boolean countRotated) {
    long result = 0;
    for ( int i2 = i1; i2 <= (countRotated ? grid.length - 1 : i1); i2++ ) {
      for ( int j2 = j1 + 1; j2 <= grid[i2].length - 1; j2++ ) {
        if ( grid[i2][j2] == HASH && isSquare( grid, i1, j1, i2, j2 ) ) {
          result++;
        }
      }
    }
    return result;
  }

  private static boolean isSquare(final Character[][] grid, final int i1, final int j1,
      final int i2, final int j2) {
    final int diffI = i2 - i1;
    final int diffJ = j2 - j1;
    if ( i2 + diffJ >= grid.length || j1 - diffI < 0 ) {
      return false;
    }
    return grid[i1][j1] == HASH && grid[i2][j2] == HASH
        && grid[i1 + diffJ][j1 - diffI] == HASH
        && grid[i2 + diffJ][j2 - diffI] == HASH;
  }

  private static Character[][] getGrid(final Stream<String> input) {
    return input.map( row -> row.chars().mapToObj( c -> (char) c ).toArray( Character[]::new ) )
        .toArray( Character[][]::new );
  }
}
