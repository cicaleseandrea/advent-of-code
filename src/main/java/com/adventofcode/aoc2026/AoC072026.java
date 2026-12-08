package com.adventofcode.aoc2026;

import com.adventofcode.Solution;
import com.adventofcode.utils.Point;
import com.adventofcode.utils.Utils;
import com.google.common.collect.ArrayListMultimap;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;

class AoC072026 implements Solution {

  @Override
  public String solveFirstPart(final Stream<String> input) {
    return solve( input, true );
  }

  @Override
  public String solveSecondPart(final Stream<String> input) {
    return solve( input, false );
  }

  private String solve(final Stream<String> input, final boolean first) {
    final List<LocationInstruction> locationInstructions = input.map( this::getLocationInstruction )
        .toList();
    final ArrayListMultimap<String, LocationInstruction> dependents = ArrayListMultimap.create();
    locationInstructions.forEach( l -> l.needed().forEach( n -> dependents.put( n, l ) ) );
    final LinkedList<LocationInstruction> queue = new LinkedList<>();
    locationInstructions.stream().filter( instr -> instr.needed().isEmpty() ).forEach( queue::add );
    final Map<String, Point> knownLocations = new HashMap<>();
    while ( !queue.isEmpty() ) {
      final LocationInstruction curr = queue.remove();
      knownLocations.put( curr.name, curr.compute( knownLocations ) );
      dependents.get( curr.name ).forEach( unblocked -> {
        if ( unblocked.needed.stream().allMatch( knownLocations::containsKey ) ) {
          queue.add( unblocked );
        }
      } );
    }
    final Point result = knownLocations.get( "SHOVEL" );
    return result.i() + "," + result.j();
  }

  private LocationInstruction getLocationInstruction(final String line) {
    final List<Long> numbers = Utils.toLongList( line );
    final List<String> words = Utils.splitOnTabOrSpace( line );
    final String name = words.get( 0 );
    if ( words.get( 2 ).equals( "at" ) ) {
      return new LocationInstruction( name, Instruction.AT,
          new Point( numbers.get( 0 ).intValue(), numbers.get( 1 ).intValue() ) );
    } else if ( words.get( 2 ).equals( "between" ) ) {
      return new LocationInstruction( name, Instruction.BETWEEN,
          List.of( words.get( 3 ), words.get( 5 ) ) );
    } else {
      return new LocationInstruction( name, Instruction.FROM,
          new Point( numbers.get( 0 ).intValue(), numbers.get( 1 ).intValue() ),
          List.of( words.get( 4 ) ) );
    }
  }

  private enum Instruction {
    AT( points -> points.get( 0 ) ),
    FROM( points -> points.get( 0 ).add( points.get( 1 ) ) ),
    BETWEEN( points -> {
      final Point sum = points.get( 0 ).add( points.get( 1 ) );
      return new Point( sum.i() / 2, sum.j() / 2 );
    } );

    private final Function<List<Point>, Point> instruction;

    Instruction(Function<List<Point>, Point> instruction) {
      this.instruction = instruction;
    }

    public Point apply(final List<Point> inputPoints) {
      return instruction.apply( inputPoints );
    }
  }

  private record LocationInstruction(String name, Instruction instruction, Point known,
                                     List<String> needed) {

    LocationInstruction(String name, Instruction instruction, Point known) {
      this( name, instruction, known, List.of() );
    }

    LocationInstruction(String name, Instruction instruction, List<String> needed) {
      this( name, instruction, null, needed );
    }

    Point compute(Map<String, Point> locations) {
      final Stream<Point> neededPoints = needed.stream().map( locations::get );
      final List<Point> inputPoints = Stream.concat( Stream.of( known ), neededPoints )
          .filter( Objects::nonNull ).toList();
      return instruction.apply( inputPoints );
    }
  }
}
