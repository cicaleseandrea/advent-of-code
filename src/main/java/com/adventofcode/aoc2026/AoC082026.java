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

    // the password will be created with characters found between these steps
    final int startStep = getSteps( pwdStart - seedLength );
    final int endStep = getSteps( pwdStart - seedLength + pwdLength );
    // we only need an expanded seed of total length = endstep - 1 + endstep, so that we have all characters needed for the final step
    final String expandedSeed = computePassword( seed, 2 * endStep - 1 );
    final StringBuilder password = new StringBuilder();
    for ( int step = startStep; step <= endStep; step++ ) {
      // this step will generate characters in the expanded seed from startChar+1 to startChar+step
      final long startChar = getLength( step - 1 ) + seedLength;
      // from the characters generated at this step, read only the characters needed
      for ( int i = 1; i <= step; i++ ) {
        final long currentChar = startChar + i;
        // select this character if it's needed in the final password
        if ( pwdStart <= currentChar && currentChar < pwdStart + pwdLength ) {
          final int position = 2 * (step - 1) - (i - 1);
          password.append( expandedSeed.charAt( position ) );
        }
      }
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

  private static String computePassword(final String seed, final int maxLength) {
    final StringBuilder password = new StringBuilder( seed );
    for ( int step = 1; password.length() < maxLength; step++ ) {
      for ( int i = 2 * (step - 1); i >= step - 1 && password.length() < maxLength; i-- ) {
        password.append( password.charAt( i ) );
      }
    }
    return password.toString();
  }
}
