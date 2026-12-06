package com.adventofcode.aoc2026;

import static com.adventofcode.utils.GraphUtils.computeShortestPaths;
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
    if ( first ) {
      return getCenter( graph );
    } else {
      return getCoordinates( graph, inputList.size() < 10 );
    }
  }

  private static String getCenter(final Graph<Integer> graph) {
    final List<Integer> corners = graph.nodes().stream()
        .filter( n -> isCorner( graph, n ) )
        .toList();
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

  private static String getCoordinates(final Graph<Integer> graph, final boolean test) {
    Integer[][] grid = getGrid( graph );
    final Point expectedOne = test ? new Point( 11, 20 ) : new Point( 47, 30 );
    final Point expectedTwo = test ? new Point( 10, 22 ) : new Point( 29, 59 );
    final Point expectedThree = test ? new Point( 12, 20 ) : new Point( 56, 35 );
    Point shift = new Point( 0, 0 );
    // check all grid rotations and mirroring until a result is found
    for ( int i = 0; i < 8; i++ ) {
      if ( i == 4 ) {
        grid = mirror( grid );
      }
      final Point shiftedOne = findCoordinates( grid, 1 );
      shift = new Point( shiftedOne.i() - expectedOne.i(), shiftedOne.j() - expectedOne.j() );
      final Optional<Integer> shiftedTwo = getNode( grid, expectedTwo.add( shift ) );
      final Optional<Integer> shiftedThree = getNode( grid, expectedThree.add( shift ) );
      if ( shiftedTwo.orElse( 0 ) == 2 && shiftedThree.orElse( 0 ) == 3 ) {
        break;
      }
      grid = rotateClockwise( grid );
    }
    final int goal = test ? 7 : 2026;
    final Point shiftedGoal = findCoordinates( grid, goal );
    return (shiftedGoal.i() - shift.i()) + "," + (shiftedGoal.j() - shift.j());
  }

  private static Integer[][] getGrid(final Graph<Integer> graph) {
    final int length = (int) Math.sqrt( graph.nodes().size() );
    final Integer[][] grid = new Integer[length][length];
    final Set<Integer> visited = new HashSet<>();
    for ( int i = 0; i < length; i++ ) {
      for ( int j = 0; j < length; j++ ) {
        if ( i == 0 ) {
          if ( j == 0 ) {
            // start from a corner
            grid[i][j] = graph.nodes().stream()
                .filter( n -> isCorner( graph, n ) )
                .findAny().orElseThrow();
          } else {
            // move to the unvisited node that is an edge or a corner, i.e. on the same row
            grid[i][j] = graph.adjacentNodes( grid[i][j - 1] ).stream()
                .filter( not( visited::contains ) )
                .filter( n -> isEdge( graph, n ) || isCorner( graph, n ) )
                .findAny().orElseThrow();
          }
        } else {
          // move to the unvisited node from the row above
          grid[i][j] = graph.adjacentNodes( grid[i - 1][j] ).stream()
              .filter( not( visited::contains ) )
              .findAny().orElseThrow();
        }
        visited.add( grid[i][j] );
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

  private static boolean isCorner(final Graph<Integer> graph, final int node) {
    return graph.degree( node ) == 2;
  }

  private static boolean isEdge(final Graph<Integer> graph, final int node) {
    return graph.degree( node ) == 3;
  }

  private static Graph<Integer> getGraph(final List<String> input) {
    final Builder<Integer> graphBuilder = GraphBuilder.undirected().immutable();
    input.stream().map( Utils::toPositiveLongList ).forEach( line -> line.subList( 1, line.size() )
        .forEach( node -> graphBuilder.putEdge( node.intValue(), line.get( 0 ).intValue() ) ) );
    return graphBuilder.build();
  }
}
