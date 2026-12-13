package com.adventofcode.aoc2026;

import static com.adventofcode.utils.GraphUtils.computeShortestPath;
import static com.adventofcode.utils.GraphUtils.computeShortestPathAStar;
import static com.adventofcode.utils.GraphUtils.computeShortestPaths;
import static com.adventofcode.utils.Utils.AT;
import static com.adventofcode.utils.Utils.EMPTY;
import static com.adventofcode.utils.Utils.HASH;

import com.adventofcode.Solution;
import com.adventofcode.utils.Direction;
import com.adventofcode.utils.Point;
import com.adventofcode.utils.Utils;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

class AoC102026 implements Solution {

  private static final char SHELTER = 'S';

  @Override
  public String solveFirstPart(final Stream<String> input) {
    return solve( input, true );
  }

  @Override
  public String solveSecondPart(final Stream<String> input) {
    return solve( input, false );
  }

  private String solve(final Stream<String> input, final boolean first) {
    final List<String> inputList = input.toList();
    final List<Character[][]> grids = getGrids( inputList );
    long result = grids.stream()
        .mapToLong( grid -> first ? getInstructions( grid ) : getBroadcastInstructions( grid ) )
        .reduce( 1, Math::multiplyExact );
    return Utils.itoa( result );
  }

  private long getInstructions(final Character[][] grid) {
    final List<Point> robots = getPositions( grid, AT );
    return robots.stream()
        .mapToLong( robot -> computeShortestPath( robot, coord -> isShelter( coord, grid ),
            coord -> getNeighbours( coord, grid ) ).orElseThrow() )
        .sum();
  }

  private long getBroadcastInstructions(final Character[][] grid) {
    final List<Point> shelters = getPositions( grid, SHELTER );
    final List<Map<Point, Long>> distancesToShelters = shelters.stream()
        .map( shelter -> computeShortestPaths( shelter, coord -> getNeighbours( coord, grid ) ) )
        .toList();
    final List<Point> robots = getPositions( grid, AT );
    return computeShortestPathAStar( robots,
        coords -> coords.stream().allMatch( coord -> isShelter( coord, grid ) ),
        coords -> getNeighbours( coords, grid ),
        coords -> getMaxDistanceToShelter( coords, distancesToShelters )
    ).orElseThrow();
  }

  private long getMaxDistanceToShelter(final List<Point> robots,
      final List<Map<Point, Long>> distances) {
    long max = Long.MIN_VALUE;
    for ( int i = 0; i < robots.size(); i++ ) {
      final long distance = distances.get( i ).get( robots.get( i ) );
      if ( distance > max ) {
        max = distance;
      }
    }
    return max;
  }

  private List<Point> getNeighbours(final Point robot, final Character[][] grid) {
    return Stream.of( Direction.values() )
        .map( robot::move )
        .filter( n -> 0 <= n.i() && n.i() < grid.length && 0 <= n.j() && n.j() < grid[0].length )
        .filter( n -> grid[n.i()][n.j()] != HASH )
        .toList();
  }

  private List<List<Point>> getNeighbours(final List<Point> robots, final Character[][] grid) {
    return Stream.of( Direction.values() )
        .map( direction -> move( robots, direction, grid ) )
        .toList();
  }

  private static List<Point> move(List<Point> robots, final Direction direction,
      final Character[][] grid) {
    final List<Point> moved = new ArrayList<>( 4 );
    for ( final Point robot : robots ) {
      Point next = robot.move( direction );
      if ( next.i() < 0 || grid.length <= next.i() || next.j() < 0 || grid[0].length <= next.j()
          || grid[next.i()][next.j()] == HASH ) {
        next = robot; // don't move
      }
      moved.add( next );
    }
    return moved;
  }

  private List<Point> getPositions(final Character[][] grid, final char c) {
    final List<Point> robots = new ArrayList<>();
    for ( int i = 0; i < grid.length; i++ ) {
      for ( int j = 0; j < grid[i].length; j++ ) {
        if ( grid[i][j] == c ) {
          robots.add( new Point( i, j ) );
        }
      }
    }
    return robots;
  }

  private static boolean isShelter(final Point coord, final Character[][] grid) {
    return grid[coord.i()][coord.j()] == SHELTER;
  }

  private static Character[][] getGrid(final List<String> input) {
    return input.stream()
        .map( row -> row.chars().mapToObj( c -> (char) c ).toArray( Character[]::new ) )
        .toArray( Character[][]::new );
  }

  private static List<Character[][]> getGrids(final List<String> inputList) {
    final List<Character[][]> grids = new ArrayList<>();
    int start = 0;
    for ( int i = 0; i <= inputList.size(); i++ ) {
      final String line = i < inputList.size() ? inputList.get( i ) : EMPTY;
      if ( line.isBlank() ) {
        grids.add( getGrid( inputList.subList( start, i ) ) );
        start = i + 1;
      }
    }
    return grids;
  }
}