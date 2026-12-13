package com.adventofcode.utils;

import static java.util.Comparator.comparingLong;
import static java.util.Comparator.naturalOrder;

import com.google.common.base.Preconditions;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToLongBiFunction;
import java.util.function.ToLongFunction;

public class GraphUtils {

  private GraphUtils() {
  }

  public static <T> Map<T, Long> computeShortestPaths(final T start, final Predicate<T> end,
      final Function<T, Collection<T>> getNeighbours) {
    //unweighted graph
    return computeShortestPathsInternal( start, end, getNeighbours, null, null );
  }

  public static <T> Map<T, Long> computeShortestPaths(final T start, final Predicate<T> end,
      final Function<T, Collection<T>> getNeighbours,
      final ToLongBiFunction<T, T> getNeighbourDistance) {
    //weighted graph
    Preconditions.checkNotNull( getNeighbourDistance );
    return computeShortestPathsInternal( start, end, getNeighbours, getNeighbourDistance, null );
  }

  public static <T> Map<T, Long> computeShortestPathsAStar(final T start, final Predicate<T> end,
      final Function<T, Collection<T>> getNeighbours, final ToLongFunction<T> heuristic) {
    //unweighted graph with heuristic
    Preconditions.checkNotNull( heuristic );
    return computeShortestPathsInternal( start, end, getNeighbours, null, heuristic );
  }

  public static <T> Map<T, Long> computeShortestPaths(final T start,
      final Function<T, Collection<T>> getNeighbours) {
    return computeShortestPaths( start, end -> false, getNeighbours );
  }

  public static <T> Map<T, Long> computeShortestPaths(final T start,
      final Function<T, Collection<T>> getNeighbours,
      final ToLongBiFunction<T, T> getNeighbourDistance) {
    return computeShortestPaths( start, end -> false, getNeighbours, getNeighbourDistance );
  }

  public static <T> Optional<Long> computeShortestPath(final T start, final Predicate<T> end,
      final Function<T, Collection<T>> getNeighbours) {
    final Map<T, Long> distances = computeShortestPaths( start, end, getNeighbours );
    return getShortest( distances, end );
  }

  public static <T> Optional<Long> computeShortestPath(final T start, final Predicate<T> end,
      final Function<T, Collection<T>> getNeighbours,
      final ToLongBiFunction<T, T> getNeighbourDistance) {
    final Map<T, Long> distances = computeShortestPaths( start, end, getNeighbours,
        getNeighbourDistance );
    return getShortest( distances, end );
  }

  public static <T> Optional<Long> computeShortestPathAStar(final T start, final Predicate<T> end,
      final Function<T, Collection<T>> getNeighbours, final ToLongFunction<T> heuristic) {
    final Map<T, Long> distances = computeShortestPathsAStar( start, end, getNeighbours,
        heuristic );
    return getShortest( distances, end );
  }

  public static <T> Set<T> fill(final T start, final Function<T, Collection<T>> getNeighbours) {
    return computeShortestPaths( start, end -> false, getNeighbours ).keySet();
  }

  public static <T> Set<T> fill(final T start, final Function<T, Collection<T>> getNeighbours,
      final ToLongBiFunction<T, T> getNeighbourDistance) {
    return computeShortestPaths( start, end -> false, getNeighbours,
        getNeighbourDistance ).keySet();
  }

  private static <T> Map<T, Long> computeShortestPathsInternal(final T start,
      final Predicate<T> end, final Function<T, Collection<T>> getNeighbours,
      ToLongBiFunction<T, T> getNeighbourDistance, final ToLongFunction<T> heuristic) {
    final Map<T, Long> distances = new HashMap<>();
    distances.put( start, 0L );
    final Queue<T> queue;
    if ( getNeighbourDistance == null ) {
      //unweighted graph
      getNeighbourDistance = (curr, next) -> 1L;
      if ( heuristic == null ) {
        //unweighted graph: BFS
        queue = new LinkedList<>();
      } else {
        //A*: use heuristic
        queue = new PriorityQueue<>(
            comparingLong( n -> distances.get( n ) + heuristic.applyAsLong( n ) ) );
      }
    } else if ( heuristic == null ) {
      //weighted graph: Dijkstra
      queue = new PriorityQueue<>( comparingLong( distances::get ) );
    } else {
      throw new IllegalArgumentException( "A* currently only supported for unweighted graph" );
    }
    queue.add( start );

    while ( !queue.isEmpty() ) {
      final T curr = queue.remove();
      if ( end.test( curr ) ) {
        return distances;
      }
      for ( final T neighbour : getNeighbours.apply( curr ) ) {
        final long neighbourDistance = getNeighbourDistance.applyAsLong( curr, neighbour );
        final long newDistance = distances.get( curr ) + neighbourDistance;
        if ( newDistance < distances.getOrDefault( neighbour, Long.MAX_VALUE ) ) {
          //update distance
          distances.put( neighbour, newDistance );
          //add to the queue
          //queue.remove( neighbour );
          queue.add( neighbour );
        }
      }
    }

    return distances;
  }

  private static <T> Optional<Long> getShortest(final Map<T, Long> distances,
      final Predicate<T> end) {
    return distances.keySet().stream().filter( end ).map( distances::get ).min( naturalOrder() );
  }
}
