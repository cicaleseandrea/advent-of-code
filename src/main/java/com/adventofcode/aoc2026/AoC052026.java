package com.adventofcode.aoc2026;

import static com.adventofcode.utils.Utils.getFirstString;
import static com.adventofcode.utils.Utils.splitOnTabOrSpace;
import static com.adventofcode.utils.Utils.toPositiveLongList;
import static java.lang.Character.forDigit;
import static java.lang.Long.parseLong;
import static java.lang.Long.toOctalString;
import static java.lang.Math.addExact;
import static java.lang.Math.multiplyExact;

import com.adventofcode.Solution;
import com.adventofcode.utils.Utils;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.LongBinaryOperator;
import java.util.stream.Stream;

class AoC052026 implements Solution {

  @Override
  public String solveFirstPart(final Stream<String> input) {
    return solve( input, true );
  }

  @Override
  public String solveSecondPart(final Stream<String> input) {
    return solve( input, false );
  }

  private String solve(final Stream<String> input, final boolean first) {
    final List<Button> buttons = splitOnTabOrSpace( getFirstString( input ) )
        .stream().map( this::getButton ).toList();
    final Set<Long> numbers = new HashSet<>( Set.of( 0L ) );
    for ( int i = 0; i < (first ? 3 : Integer.MAX_VALUE); i++ ) {
      final Set<Long> nextNumbers = new HashSet<>();
      buttons.forEach( button -> numbers.stream().map( button::push ).forEach( nextNumbers::add ) );
      if ( !numbers.addAll( nextNumbers ) ) {
        break;
      }
    }
    final long result = numbers.stream().mapToLong( Long::longValue ).sum();
    return Utils.itoa( result );
  }

  private Button getButton(final String button) {
    final List<Long> numbers = toPositiveLongList( button );
    return switch ( button.charAt( 1 ) ) {
      case '*' -> new Button( Instruction.MULTIPLY, numbers.get( 0 ) );
      case '/' -> new Button( Instruction.DIVIDE, numbers.get( 0 ) );
      case 'o' -> new Button( Instruction.OCTAL );
      case 'b' -> new Button( Instruction.BACKSPACE );
      default -> switch ( numbers.size() ) {
        case 1 -> new Button( Instruction.APPEND, numbers.get( 0 ) );
        case 2 -> new Button( Instruction.REPLACE, numbers.get( 0 ), numbers.get( 1 ) );
        default -> throw new IllegalStateException();
      };
    };
  }

  private enum Instruction {
    APPEND( (input) -> (a, b) -> addExact( multiplyExact( input, 10 ), a ) ),
    MULTIPLY( (input) -> (a, b) -> multiplyExact( input, a ) ),
    DIVIDE( (input) -> (a, b) -> input / a ),
    REPLACE( (input) -> (a, b) -> parseLong( input.toString()
        .replace( forDigit( (int) a, 10 ), forDigit( (int) b, 10 ) ) ) ),
    OCTAL( (input) -> (a, b) -> parseLong( toOctalString( input ) ) ),
    BACKSPACE( (input) -> (a, b) -> input / 10 );

    private final Function<Long, LongBinaryOperator> instruction;

    Instruction(Function<Long, LongBinaryOperator> instruction) {
      this.instruction = instruction;
    }

    long apply(long input, long a, long b) {
      return instruction.apply( input ).applyAsLong( a, b );
    }
  }

  private record Button(Instruction instruction, long a, long b) {

    Button(Instruction instruction) {
      this( instruction, 0, 0 );
    }

    Button(Instruction instruction, long a) {
      this( instruction, a, 0 );
    }

    long push(long input) {
      final long output = instruction.apply( input, a, b );
      final int outputLength = (int) (Math.log10( output ) + 1);
      return outputLength <= 4 ? output : input;
    }
  }
}
