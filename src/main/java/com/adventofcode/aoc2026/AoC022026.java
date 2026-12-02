package com.adventofcode.aoc2026;

import static java.util.function.UnaryOperator.identity;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toMap;

import com.adventofcode.Solution;
import com.adventofcode.utils.Utils;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;

class AoC022026 implements Solution {

  @Override
  public String solveFirstPart(final Stream<String> input) {
    return solve( input, true );
  }

  @Override
  public String solveSecondPart(final Stream<String> input) {
    return solve( input, false );
  }

  private String solve(final Stream<String> input, final boolean first) {
    String program = Utils.getFirstString( input );
    if ( !first ) {
      final Map<Character, Long> frequencies = program.chars().mapToObj( c -> (char) c )
          .collect( groupingBy( identity(), counting() ) );
      final StringBuilder modifiedProgram = new StringBuilder();
      final String bestPattern = "rvbgyo";
      for ( char c : bestPattern.toCharArray() ) {
        for ( int i = 0; i < frequencies.getOrDefault( c, 0L ); i++ ) {
          modifiedProgram.append( c );
        }
      }
      program = modifiedProgram.toString();
    }
    return getDistance( program );
  }

  private static String getDistance(final String program) {
    final String pattern = "roygbv";
    final Map<Character, Integer> positions = IntStream.range( 0, pattern.length() )
        .boxed()
        .collect( toMap( pattern::charAt, identity() ) );
    final String modifiedProgram = "r" + program;
    long result = 0;
    for ( int i = 1; i < modifiedProgram.length(); i++ ) {
      int diff = positions.get( modifiedProgram.charAt( i ) )
          - positions.get( modifiedProgram.charAt( i - 1 ) );
      diff = Utils.decrementMod( diff, pattern.length() ) + 1;
      result += diff;
    }
    return Utils.itoa( result );
  }
}
