package com.adventofcode.aoc2026;

import static java.util.function.UnaryOperator.identity;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toList;

import com.adventofcode.Solution;
import com.adventofcode.utils.Utils;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;

class AoC012026 implements Solution {

  @Override
  public String solveFirstPart(final Stream<String> input) {
    return solve( input, true );
  }

  @Override
  public String solveSecondPart(final Stream<String> input) {
    return solve( input, false );
  }

  private String solve(final Stream<String> input, final boolean first) {
    final Map<Integer, Long> frequencies = input.map( Utils::extractIntegerFromString )
        .collect( groupingBy( identity(), counting() ) );
    final NavigableMap<Long, List<Integer>> inverseFrequencies = frequencies.entrySet()
        .stream()
        .collect( groupingBy( Map.Entry::getValue, TreeMap::new,
            mapping( Map.Entry::getKey, toList() )
        ) );
    final long result = firstNValues(
        first ? inverseFrequencies.descendingMap() : inverseFrequencies, 3 )
        .reduce( 1, (a, b) -> a * b );
    return Utils.itoa( result );
  }

  private static <V> Stream<V> firstNValues(
      final SortedMap<?, ? extends Collection<V>> map, int n) {
    return map.values().stream()
        .flatMap( Collection::stream )
        .limit( n );
  }
}
