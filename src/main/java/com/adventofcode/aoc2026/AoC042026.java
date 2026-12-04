package com.adventofcode.aoc2026;

import static java.util.stream.Collectors.joining;

import com.adventofcode.Solution;
import com.adventofcode.utils.Utils;
import java.util.stream.Stream;

class AoC042026 implements Solution {

  private static final char QUESTION_MARK = '?';

  @Override
  public String solveFirstPart(final Stream<String> input) {
    return solve( input, true );
  }

  @Override
  public String solveSecondPart(final Stream<String> input) {
    return solve( input, false );
  }

  private String solve(final Stream<String> input, final boolean first) {
    final Stream<String> barcodes = first ? input : Stream.of( input.collect( joining() ) );
    final long result = barcodes.mapToInt( AoC042026::getMinimumLength ).sum();
    return Utils.itoa( result );
  }

  private static boolean isValidLength(final String barcode, final int length) {
    final char[] instructions = barcode.substring( 0, length ).toCharArray();
    for ( int i = length; i < barcode.length(); i += length ) {
      for ( int j = 0; j < length && i + j < barcode.length(); j++ ) {
        final char instruction = instructions[j];
        final char colour = barcode.charAt( i + j );
        if ( instruction == QUESTION_MARK ) {
          instructions[j] = colour;
        } else if ( colour != QUESTION_MARK && colour != instruction ) {
          return false;
        }
      }
    }
    return true;
  }

  private static int getMinimumLength(final String barcode) {
    for ( int length = 1; length < barcode.length(); length++ ) {
      if ( isValidLength( barcode, length ) ) {
        return length;
      }
    }
    return barcode.length();
  }
}
