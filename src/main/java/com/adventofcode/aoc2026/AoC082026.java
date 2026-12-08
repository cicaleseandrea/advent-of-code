package com.adventofcode.aoc2026;

import static com.adventofcode.utils.Utils.splitOnTabOrSpace;
import static com.adventofcode.utils.Utils.toPositiveLongList;

import com.adventofcode.Solution;
import java.util.List;
import java.util.stream.Stream;

class AoC082026 implements Solution {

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
    final String seed = splitOnTabOrSpace( inputList.get( 0 ) ).get( 1 );
    final int seedLength = seed.length();
    final long pwdStart =
        toPositiveLongList( inputList.get( 1 ) ).get( 0 ) + (first ? 0 : 100000000000000L);
    final int pwdLength = toPositiveLongList( inputList.get( 2 ) ).get( 0 ).intValue();

    final StringBuilder password = new StringBuilder();
    // compute each character from seed
    for ( long i = pwdStart; i < pwdStart + pwdLength; i++ ) {
      long position = i; // 1-indexed position
      // keep going back to previous steps while outside of seed
      while ( position > seedLength ) {
        // this character was generated at this step
        final int step = getSteps( position - seedLength );
        // this step generates characters from startChar to startChar+step-1
        final long startChar = getLength( step - 1 ) + seedLength + 1;
        // this character is at this offset for this step
        final long offset = position - startChar;
        // compute this character previous position in the seed
        position = 2L * (step - 1) - offset + 1;
      }
      password.append( seed.charAt( (int) position - 1 ) );
    }
    return password.toString();
  }

  private static long getLength(final long step) {
    // sum of all integers from 1 to n: triangular step formula
    return (step * (step + 1)) / 2;
  }

  private static int getSteps(final long length) {
    // inverse triangular number formula
    return (int) Math.ceil( (Math.sqrt( length * 8 + 1 ) - 1) / 2 );
  }
}
