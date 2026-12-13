package com.adventofcode.aoc2026;

import static com.adventofcode.utils.Direction.DOWN;
import static com.adventofcode.utils.Direction.LEFT;
import static com.adventofcode.utils.Direction.RIGHT;
import static com.adventofcode.utils.Direction.UP;
import static com.adventofcode.utils.GraphUtils.computeShortestPath;
import static com.adventofcode.utils.Utils.EARLY_CHRISTMAS;
import static com.adventofcode.utils.Utils.HASH;
import static com.adventofcode.utils.Utils.NEIGHBOURS_4;
import static com.google.common.collect.Sets.combinations;
import static java.util.Comparator.comparingInt;
import static java.util.stream.Collectors.toSet;

import com.adventofcode.Solution;
import com.adventofcode.utils.Direction;
import com.adventofcode.utils.Pair;
import com.adventofcode.utils.Point;
import com.adventofcode.utils.Utils;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

class AoC122026 implements Solution {

  @Override
  public String solveFirstPart(final Stream<String> input) {
    return solve( input, true );
  }

  @Override
  public String solveSecondPart(final Stream<String> input) {
    return solve( input, false );
  }

  private String solve(final Stream<String> input, final boolean first) {
    if ( !first ) {
      return EARLY_CHRISTMAS;
    }
    final List<Room> rooms = getRooms( input.toList() );
    Map<Character, Map<Pair<Direction, Direction>, Long>> exitDistances = getBaseDistances( rooms );
    for ( int i = 1; i <= 9; i++ ) {
      exitDistances = getRecursiveDistances( rooms, exitDistances );
    }
    final long result = exitDistances.get( 'T' ).get( getSortedDirections( LEFT, RIGHT ) );
    return Utils.itoa( result );
  }

  private Map<Character, Map<Pair<Direction, Direction>, Long>> getBaseDistances(
      final Collection<Room> rooms) {
    final Map<Character, Map<Pair<Direction, Direction>, Long>> distances = new HashMap<>();
    for ( final Room room : rooms ) {
      final Character[][] grid = room.mundaneGrid;
      // for each room, compute the shortest distances between all pair of exists
      for ( final Set<Point> pair : combinations( getExits( grid.length ), 2 ) ) {
        final Iterator<Point> itr = pair.iterator();
        final Point start = itr.next();
        final Point end = itr.next();
        final Direction startDirection = getDirection( start );
        final Direction endDirection = getDirection( end );
        final Optional<Long> distance = computeShortestPath( start, coord -> coord.equals( end ),
            coord -> getNeighbours( coord, grid ) );
        distance.ifPresent( dist -> distances.computeIfAbsent( room.name, k -> new HashMap<>() )
            .put( getSortedDirections( startDirection, endDirection ), dist ) );
      }
    }
    return distances;
  }

  private Map<Character, Map<Pair<Direction, Direction>, Long>> getRecursiveDistances(
      final Collection<Room> rooms,
      final Map<Character, Map<Pair<Direction, Direction>, Long>> distances) {
    final Map<Character, Map<Pair<Direction, Direction>, Long>> nextDistances = new HashMap<>();
    for ( final Room room : rooms ) {
      final Character[][] grid = room.recursiveGrid;
      final Set<Point> exits = getExits( grid.length );
      // for each room, compute the shortest distances between all pair of exists, using previous recursion
      for ( final Set<Point> pair : combinations( exits, 2 ) ) {
        final Iterator<Point> itr = pair.iterator();
        final Point startCoord = itr.next();
        final Point endCoord = itr.next();
        final Direction startDirection = getDirection( startCoord );
        final Direction endDirection = getDirection( endCoord );
        final Optional<Long> distance = computeShortestPath(
            new State( startCoord, startDirection ),
            // stop one step *outside* the grid
            curr -> curr.coord.equals( endCoord.move( endDirection ) ),
            curr -> getNeighbours( curr, grid, distances ),
            // use distances from previous recursion
            (curr, next) -> getDistance( curr, next, grid, distances ) )
            // distance to last step *inside* the grid
            .map( d -> d - 1 );
        distance.ifPresent( dist -> nextDistances.computeIfAbsent( room.name, k -> new HashMap<>() )
            .put( getSortedDirections( startDirection, endDirection ), dist ) );
      }
    }
    return nextDistances;
  }

  private static long getDistance(final State curr, final State next, final Character[][] grid,
      final Map<Character, Map<Pair<Direction, Direction>, Long>> distances) {
    final Optional<Character> room = getNode( curr.coord, grid );
    if ( room.isEmpty() ) {
      throw new IllegalArgumentException();
    }
    final long dist = distances.getOrDefault( room.get(), Map.of() )
        .getOrDefault( getSortedDirections( curr.from, next.from.reverse() ), -1L );
    return dist >= 0 ? dist + 1 : -1;
  }

  private static List<State> getNeighbours(final State curr, final Character[][] grid,
      final Map<Character, Map<Pair<Direction, Direction>, Long>> distances) {
    if ( getNode( curr.coord, grid ).isEmpty() ) {
      return List.of();
    }
    return Stream.of( Direction.values() )
        .filter( d -> !d.equals( curr.from ) )
        .map( d -> new State( curr.coord.move( d ), d.reverse() ) )
        .filter( next -> getDistance( curr, next, grid, distances ) > 0 ) // reachable
        .toList();
  }

  private static List<Point> getNeighbours(final Point coord, final Character[][] grid) {
    return Stream.of( Direction.values() )
        .map( coord::move )
        .filter( n -> 0 <= n.i() && n.i() < grid.length && 0 <= n.j() && n.j() < grid[0].length )
        .filter( n -> grid[n.i()][n.j()] != HASH )
        .toList();
  }

  private static Direction getDirection(final Point coord) {
    if ( coord.i() == 0 ) {
      return UP;
    } else if ( coord.j() == 0 ) {
      return LEFT;
    } else if ( coord.i() > coord.j() ) {
      return DOWN;
    } else {
      return RIGHT;
    }
  }

  private static Set<Point> getExits(final int gridLength) {
    return NEIGHBOURS_4.stream().map( exit -> new Point( (exit.getFirst() + 1) * (gridLength / 2),
        (exit.getSecond() + 1) * (gridLength / 2) ) ).collect( toSet() );
  }

  private static List<Room> getRooms(final List<String> inputList) {
    final List<Room> rooms = new ArrayList<>();
    int i = 0;
    while ( i < inputList.size() ) {
      final char name = inputList.get( i ).charAt( 6 );
      int startGrid = i + 2;
      for ( int j = startGrid; j < inputList.size(); j++ ) {
        final String line = inputList.get( j );
        if ( line.isBlank() ) {
          int endGrid = j;
          final Character[][] recursiveGrid = getGrid( inputList.subList( startGrid, endGrid ) );
          startGrid = j + 1;
          endGrid = startGrid + recursiveGrid.length;
          final Character[][] mundaneGrid = getGrid( inputList.subList( startGrid, endGrid ) );
          rooms.add( new Room( name, recursiveGrid, mundaneGrid ) );
          i = endGrid + 2;
          break;
        }
      }
    }
    return rooms;
  }

  private static Pair<Direction, Direction> getSortedDirections(final Direction start,
      final Direction end) {
    final List<Direction> directions = Stream.of( start, end )
        .sorted( comparingInt( Direction::getValue ) ).toList();
    return new Pair<>( directions.get( 0 ), directions.get( 1 ) );
  }

  private static Optional<Character> getNode(final Point coord, final Character[][] grid) {
    final int i = coord.i();
    final int j = coord.j();
    if ( i < 0 || j < 0 || i >= grid.length || j >= grid[0].length ) {
      return Optional.empty();
    }
    return Optional.of( grid[i][j] );
  }

  private static Character[][] getGrid(final List<String> input) {
    return input.stream()
        .map( row -> row.chars().mapToObj( c -> (char) c ).toArray( Character[]::new ) )
        .toArray( Character[][]::new );
  }

  private record Room(char name, Character[][] recursiveGrid, Character[][] mundaneGrid) {

  }

  private record State(Point coord, Direction from) {

  }
}
