package com.adventofcode.aoc2026;

import static com.adventofcode.utils.Direction.DOWN;
import static com.adventofcode.utils.Direction.LEFT;
import static com.adventofcode.utils.Direction.RIGHT;
import static com.adventofcode.utils.Direction.UP;
import static com.adventofcode.utils.Utils.DOT;
import static com.adventofcode.utils.Utils.HASH;
import static com.adventofcode.utils.Utils.NEIGHBOURS_4;

import com.adventofcode.Solution;
import com.adventofcode.utils.Direction;
import com.adventofcode.utils.DisjointSet;
import com.adventofcode.utils.Point;
import com.adventofcode.utils.Utils;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

class AoC092026 implements Solution {

  @Override
  public String solveFirstPart(final Stream<String> input) {
    return solve( input, true );
  }

  @Override
  public String solveSecondPart(final Stream<String> input) {
    return solve( input, false );
  }

  private String solve(final Stream<String> input, final boolean first) {
    final Character[][] grid = getGrid( input );
    final Set<Point> damagedTraces = new HashSet<>();
    final DisjointSet<Point> connections = new DisjointSet<>();
    for ( int i = 0; i < grid.length; i++ ) {
      for ( int j = 0; j < grid[i].length; j++ ) {
        final Point coord = new Point( i, j );
        if ( grid[i][j] == DOT ) {
          damagedTraces.add( coord );
        }
        if ( !first ) {
          connectTraces( coord, grid, connections );
        }
      }
    }

    boolean modified;
    do {
      modified = false;
      final Iterator<Point> damagedItr = damagedTraces.iterator();
      while ( damagedItr.hasNext() ) {
        final Point damaged = damagedItr.next();
        final List<Point> neighbours = NEIGHBOURS_4.stream()
            .map( n -> new Point( n.getFirst() + damaged.i(), n.getSecond() + damaged.j() ) )
            .toList();
        final Optional<Character> fixed = new Trace( neighbours ).fixTrace( grid, connections );
        if ( fixed.isPresent() ) {
          grid[damaged.i()][damaged.j()] = fixed.get();
          modified = true;
          damagedItr.remove();
          if ( !first ) {
            connectTraces( damaged, grid, connections );
          }
        }
      }
    } while ( modified );
    return Utils.itoa( getPrintTime( grid ) );
  }

  private static void connectTraces(final Point coord, final Character[][] grid,
      final DisjointSet<Point> connections) {
    connections.makeSet( coord );
    final char tile = getTile( grid, coord );
    if ( tile == HASH || tile == DOT ) {
      return;
    }
    // connect this trace to its neighbours
    NEIGHBOURS_4.stream()
        .map( n -> new Point( n.getFirst() + coord.i(), n.getSecond() + coord.j() ) )
        .forEach( connections::makeSet );
    switch ( tile ) {
      case '|' -> {
        connections.union( coord, coord.move( UP ) );
        connections.union( coord, coord.move( DOWN ) );
      }
      case '-' -> {
        connections.union( coord, coord.move( LEFT ) );
        connections.union( coord, coord.move( RIGHT ) );
      }
      case 'F' -> {
        connections.union( coord, coord.move( DOWN ) );
        connections.union( coord, coord.move( RIGHT ) );
      }
      case '7' -> {
        connections.union( coord, coord.move( DOWN ) );
        connections.union( coord, coord.move( LEFT ) );
      }
      case 'L' -> {
        connections.union( coord, coord.move( UP ) );
        connections.union( coord, coord.move( RIGHT ) );
      }
      case 'J' -> {
        connections.union( coord, coord.move( UP ) );
        connections.union( coord, coord.move( LEFT ) );
      }
    }
  }

  private record Trace(Point up, Point down, Point left, Point right) {

    Trace(List<Point> neighbours) {
      this( neighbours.get( 0 ), neighbours.get( 1 ), neighbours.get( 2 ), neighbours.get( 3 ) );
    }

    Optional<Character> fixTrace(final Character[][] grid, final DisjointSet<Point> connections) {
      final boolean connUp = connects( up, UP, grid );
      final boolean connDown = connects( down, DOWN, grid );
      final boolean connLeft = connects( left, LEFT, grid );
      final boolean connRight = connects( right, RIGHT, grid );
      final boolean blockUp = blocks( up, UP, grid );
      final boolean blockDown = blocks( down, DOWN, grid );
      final boolean blockLeft = blocks( left, LEFT, grid );
      final boolean blockRight = blocks( right, RIGHT, grid );
      // the trace is forced by its neighbours
      if ( connUp && connDown || blockLeft && blockRight ) {
        return Optional.of( '|' );
      } else if ( connLeft && connRight || blockUp && blockDown ) {
        return Optional.of( '-' );
      } else if ( connDown && connRight || blockUp && blockLeft ) {
        return Optional.of( 'F' );
      } else if ( connDown && connLeft || blockUp && blockRight ) {
        return Optional.of( '7' );
      } else if ( connUp && connRight || blockDown && blockLeft ) {
        return Optional.of( 'L' );
      } else if ( connUp && connLeft || blockDown && blockRight ) {
        return Optional.of( 'J' );
      }

      if ( connections.getSize() == 0 ) {
        // part 1 doesn't track connections
        return Optional.empty();
      }

      final boolean blockOrLoopUp = blocks( up, UP, grid, connections );
      final boolean blockOrLoopDown = blocks( down, DOWN, grid, connections );
      final boolean blockOrLoopLeft = blocks( left, LEFT, grid, connections );
      final boolean blockOrLoopRight = blocks( right, RIGHT, grid, connections );
      // fix the trace if it doesn't create a loop with another damaged trace (and it wasn't already forced above)
      if ( blockOrLoopLeft && blockOrLoopRight ) {
        return Optional.of( '|' );
      } else if ( blockOrLoopUp && blockOrLoopDown ) {
        return Optional.of( '-' );
      } else if ( blockOrLoopUp && blockOrLoopLeft ) {
        return Optional.of( 'F' );
      } else if ( blockOrLoopUp && blockOrLoopRight ) {
        return Optional.of( '7' );
      } else if ( blockOrLoopDown && blockOrLoopLeft ) {
        return Optional.of( 'L' );
      } else if ( blockOrLoopDown && blockOrLoopRight ) {
        return Optional.of( 'J' );
      }
      return Optional.empty();
    }
  }

  private static boolean connects(final Point dest, final Direction entering,
      final Character[][] grid) {
    return switch ( getTile( grid, dest ) ) {
      case HASH, DOT -> false;
      case '|' -> entering == UP || entering == DOWN;
      case '-' -> entering == LEFT || entering == RIGHT;
      case 'F' -> entering == UP || entering == LEFT;
      case '7' -> entering == UP || entering == RIGHT;
      case 'L' -> entering == DOWN || entering == LEFT;
      case 'J' -> entering == DOWN || entering == RIGHT;
      default -> throw new IllegalArgumentException();
    };
  }

  private static boolean blocks(final Point dest, final Direction entering,
      final Character[][] grid, final DisjointSet<Point> connections) {
    final char tile = getTile( grid, dest );
    final Point source = dest.move( entering.reverse() );
    return switch ( tile ) {
      case HASH -> true;
      case DOT -> connections != null && isConnected( source, dest, connections );
      case '|' -> entering == LEFT || entering == RIGHT;
      case '-' -> entering == UP || entering == DOWN;
      case 'F' -> entering == DOWN || entering == RIGHT;
      case '7' -> entering == DOWN || entering == LEFT;
      case 'L' -> entering == UP || entering == RIGHT;
      case 'J' -> entering == UP || entering == LEFT;
      default -> throw new IllegalArgumentException();
    };
  }

  private static boolean blocks(final Point dest, final Direction entering,
      final Character[][] grid) {
    return blocks( dest, entering, grid, null );
  }

  private static boolean isConnected(final Point a, final Point b,
      final DisjointSet<Point> connections) {
    return connections.find( a ).equals( connections.find( b ) );
  }

  private static char getTile(final Character[][] grid, final Point coord) {
    final int i = coord.i();
    final int j = coord.j();
    if ( i < 0 || j < 0 || i >= grid.length || j >= grid[0].length ) {
      return HASH;
    }
    return grid[i][j];
  }

  private static Character[][] getGrid(final Stream<String> input) {
    return input.map( row -> row.chars().mapToObj( c -> (char) c ).toArray( Character[]::new ) )
        .toArray( Character[][]::new );
  }

  private static long getPrintTime(final Character[][] grid) {
    long time = 0;
    for ( int i = 0; i < grid.length; i++ ) {
      for ( int j = 0; j < grid[i].length; j++ ) {
        final long basePrintTime =
            switch ( grid[i][j] ) {
              case '|' -> 2;
              case '-' -> 3;
              case 'F' -> 5;
              case '7' -> 7;
              case 'L' -> 11;
              case 'J' -> 13;
              default -> 0;
            };
        time += basePrintTime * (1 + i + 1000L * j);
      }
    }
    return time;
  }
}
