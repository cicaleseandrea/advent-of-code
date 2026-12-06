package com.adventofcode.aoc2026;

import static com.adventofcode.utils.GraphUtils.computeShortestPaths;
import static java.util.Comparator.comparingLong;
import static java.util.function.Predicate.not;

import com.adventofcode.Solution;
import com.adventofcode.utils.Point;
import com.adventofcode.utils.Utils;
import com.google.common.base.Preconditions;
import com.google.common.graph.Graph;
import com.google.common.graph.GraphBuilder;
import com.google.common.graph.ImmutableGraph.Builder;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

@SuppressWarnings("UnstableApiUsage")
class AoC062026 implements Solution {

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
    final Graph<Integer> graph = getGraph( inputList );
    final List<Integer> corners = graph.nodes().stream()
        .filter( n -> graph.degree( n ) == 2 )
        .toList();
    Preconditions.checkArgument( corners.size() == 4 );
    if ( first ) {
      return getCenter( graph, corners );
    } else {
      return getCoordinates( graph, corners, inputList.size() < 10 );
    }
  }

  private static String getCenter(final Graph<Integer> graph, final List<Integer> corners) {
    final var cornersShortestPaths = corners.stream()
        .map( corner -> computeShortestPaths( corner, graph::adjacentNodes ) )
        .toList();
    final Map<Integer, Long> result = cornersShortestPaths.get( 0 );
    // the center is the point with same distance from 3 corners
    cornersShortestPaths.subList( 1, 3 )
        .forEach( cornerShortestPaths -> {
          final Iterator<Entry<Integer, Long>> resultIterator = result.entrySet().iterator();
          while ( resultIterator.hasNext() ) {
            final Entry<Integer, Long> nodeWithDistance = resultIterator.next();
            final int node = nodeWithDistance.getKey();
            final long distanceFromCorner = nodeWithDistance.getValue();
            if ( cornerShortestPaths.get( node ) != distanceFromCorner ) {
              resultIterator.remove();
            }
          }
        } );
    Preconditions.checkArgument( result.size() == 1 );
    return Utils.itoa( result.keySet().iterator().next() );
  }

  private static String getCoordinates(final Graph<Integer> graph, final List<Integer> corners,
      final boolean test) {
    final int goal = test ? 7 : 2026;
    final Point expectedOne = test ? new Point( 11, 20 ) : new Point( 47, 30 );
    final Point expectedTwo = test ? new Point( 10, 22 ) : new Point( 29, 59 );
    final Point expectedThree = test ? new Point( 12, 20 ) : new Point( 56, 35 );
    Integer[][] grid = getGrid( graph, corners );
    Point shift = new Point( 0, 0 );
    // check all grid rotations and mirroring until a result is found
    for ( int i = 0; i < 8; i++ ) {
      if ( i == 4 ) {
        grid = mirror( grid );
      }
      final Point actualOne = findCoordinates( grid, 1 );
      shift = new Point( actualOne.i() - expectedOne.i(), actualOne.j() - expectedOne.j() );
      final Optional<Integer> shiftedTwo = getNode( grid, expectedTwo.add( shift ) );
      final Optional<Integer> shiftedThree = getNode( grid, expectedThree.add( shift ) );
      if ( shiftedTwo.orElse( 0 ) == 2 && shiftedThree.orElse( 0 ) == 3 ) {
        break;
      }
      grid = rotateClockwise( grid );
    }
    final Point shiftedGoal = findCoordinates( grid, goal );
    return (shiftedGoal.i() - shift.i()) + "," + (shiftedGoal.j() - shift.j());
  }

  private static Integer[][] getGrid(final Graph<Integer> graph, final List<Integer> corners) {
    final int cornerOne = corners.get( 0 );
    final Map<Integer, Long> cornerOneShortestPaths = computeShortestPaths( cornerOne,
        graph::adjacentNodes );
    // find a corner on the same row, i.e. one of the two closest corners
    final int cornerTwo = corners.subList( 1, corners.size() ).stream()
        .min( comparingLong( cornerOneShortestPaths::get ) ).orElseThrow();
    final Map<Integer, Long> cornerTwoShortestPaths = computeShortestPaths( cornerTwo,
        graph::adjacentNodes );
    // the number of columns and rows can be calculated from the distance between the two corners
    final int cols = cornerOneShortestPaths.get( cornerTwo ).intValue() + 1;
    final int rows = graph.nodes().size() / cols;
    final Integer[][] grid = new Integer[rows][cols];
    final Set<Integer> visited = new HashSet<>();
    // start from a corner
    int rowStart = cornerOne;
    for ( int i = 0; i < rows; i++ ) {
      // start on the new row
      int node = rowStart;
      for ( int j = 0; j < cols; j++ ) {
        if ( j == 0 ) {
          // the next row will start from the adjacent node that is farthest from the other corner
          rowStart = graph.adjacentNodes( node ).stream()
              .max( comparingLong( cornerTwoShortestPaths::get ) ).orElseThrow();
        }
        grid[i][j] = node;
        visited.add( node );
        // move to the adjacent unvisited node that is closer to the other corner, i.e. on the same row
        node = graph.adjacentNodes( node ).stream()
            .filter( not( visited::contains ) )
            .min( comparingLong( cornerTwoShortestPaths::get ) ).orElse( -1 );
      }
    }
    return grid;
  }

  private static Point findCoordinates(final Integer[][] grid, final int n) {
    for ( int i = 0; i < grid.length; i++ ) {
      final Integer[] row = grid[i];
      for ( int j = 0; j < row.length; j++ ) {
        if ( row[j] == n ) {
          return new Point( i, j );
        }
      }
    }
    throw new IllegalArgumentException();
  }

  private static Optional<Integer> getNode(final Integer[][] grid, final Point coord) {
    final int i = coord.i();
    final int j = coord.j();
    if ( i < 0 || j < 0 || i >= grid.length || j >= grid[0].length ) {
      return Optional.empty();
    }
    return grid[i][j].describeConstable();
  }

  private static Integer[][] mirror(final Integer[][] grid) {
    return moveGrid( grid, true );
  }

  private static Integer[][] rotateClockwise(final Integer[][] grid) {
    return moveGrid( grid, false );
  }

  private static Integer[][] moveGrid(final Integer[][] grid, final boolean mirror) {
    //grid is mirrored vertically or rotated clockwise
    final var rows = grid.length;
    final var cols = grid[0].length;
    final var nextGrid = mirror ? new Integer[rows][cols] : new Integer[cols][rows];
    for ( int i = 0; i < rows; i++ ) {
      for ( int j = 0; j < cols; j++ ) {
        final var newI = mirror ? i : j;
        final var newJ = mirror ? cols - 1 - j : rows - 1 - i;
        nextGrid[newI][newJ] = grid[i][j];
      }
    }
    return nextGrid;
  }

  private static Graph<Integer> getGraph(final List<String> input) {
    final Builder<Integer> graphBuilder = GraphBuilder.undirected().immutable();
    input.stream().map( Utils::toPositiveLongList ).forEach( line -> line.subList( 1, line.size() )
        .forEach( node -> graphBuilder.putEdge( node.intValue(), line.get( 0 ).intValue() ) ) );
    return graphBuilder.build();
  }
}
