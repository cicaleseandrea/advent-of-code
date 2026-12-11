package com.adventofcode.aoc2026;

import static com.adventofcode.utils.Range.mergeRanges;
import static com.google.common.collect.Lists.reverse;
import static java.lang.Long.parseLong;

import com.adventofcode.Solution;
import com.adventofcode.utils.Range;
import com.adventofcode.utils.Utils;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

class AoC112026 implements Solution {

  @Override
  public String solveFirstPart(final Stream<String> input) {
    return solve( input, true );
  }

  @Override
  public String solveSecondPart(final Stream<String> input) {
    return solve( input, false );
  }

  private String solve(final Stream<String> input, final boolean first) {
    if ( first ) {
      long result = 2026;
      for ( final String line : input.toList() ) {
        result = run( line, result );
      }
      return Utils.itoa( result );
    } else {
      List<Range> result = List.of( new Range( 2026, 2026 ) );
      for ( final String line : reverse( input.toList() ) ) {
        result = runReverse( line, result );
      }
      return Utils.itoa( result.stream().mapToLong( Range::size ).sum() );
    }
  }

  private static long run(final String line, final long input) {
    final Instruction instruction = getInstruction( line );
    if ( instruction.comparisonValue.isPresent() ) {
      if ( instruction.lessThan && input >= instruction.comparisonValue.get()
          || !instruction.lessThan && input <= instruction.comparisonValue.get() ) {
        return input;
      }
    }
    if ( instruction.sum ) {
      return instruction.value + input;
    } else {
      return instruction.value - input;
    }
  }

  private static List<Range> runReverse(final String line, final List<Range> input) {
    final Instruction instruction = getInstruction( line );
    final List<Range> result = new ArrayList<>();
    for ( final Range in : input ) {
      final Range out;
      if ( instruction.sum ) {
        out = new Range( in.start() - instruction.value, in.end() - instruction.value );
      } else {
        out = new Range( instruction.value - in.end(), instruction.value - in.start() );
      }
      if ( instruction.comparisonValue.isEmpty() ) {
        result.add( out );
      } else if ( instruction.lessThan ) {
        out.keepLessThan( instruction.comparisonValue.get(), false ).ifPresent( result::add );
        in.keepMoreThan( instruction.comparisonValue.get(), true ).ifPresent( result::add );
      } else {
        out.keepMoreThan( instruction.comparisonValue.get(), false ).ifPresent( result::add );
        in.keepLessThan( instruction.comparisonValue.get(), true ).ifPresent( result::add );
      }
    }
    return mergeRanges( result );
  }

  private static Instruction getInstruction(final String line) {
    final List<String> words = Utils.splitOnTabOrSpace( line );
    final String operation = words.get( 3 );
    final long value;
    final boolean sum;
    if ( operation.equals( "+" ) ) {
      value = parseLong( words.get( 4 ) );
      sum = true;
    } else if ( operation.equals( "-" ) ) {
      value = parseLong( words.get( 2 ) );
      sum = false;
    } else {
      throw new IllegalArgumentException();
    }
    final String comparison = words.get( words.size() - 2 );
    Optional<Long> comparisonValue = Optional.empty();
    boolean lessThan = false;
    if ( comparison.equals( "<" ) || comparison.equals( ">" ) ) {
      comparisonValue = Optional.of( parseLong( words.get( words.size() - 1 ) ) );
      lessThan = comparison.equals( "<" );
    }
    return new Instruction( value, sum, comparisonValue, lessThan );
  }

  private record Instruction(long value, boolean sum, Optional<Long> comparisonValue,
                             boolean lessThan) {

  }
}
