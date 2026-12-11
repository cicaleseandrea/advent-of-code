package com.adventofcode.aoc2025;

import static com.adventofcode.utils.Range.mergeRanges;
import static com.adventofcode.utils.Utils.atol;
import static com.adventofcode.utils.Utils.itoa;

import com.adventofcode.Solution;
import com.adventofcode.utils.Range;
import com.adventofcode.utils.Utils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

class AoC052025 implements Solution {

  @Override
  public String solveFirstPart(Stream<String> input) {
    return solve( input, true );
  }

  @Override
  public String solveSecondPart(Stream<String> input) {
    return solve( input, false );
  }

  private String solve(Stream<String> input, boolean first) {
    Iterator<String> inputIterator = input.iterator();
    List<Range> mergedRanges = mergeRanges( getRanges( inputIterator ) );
    List<Long> ids = getIds( inputIterator );

    long result;
    if ( first ) {
      result = ids
          .stream()
          .filter( id -> mergedRanges.stream().anyMatch( range -> range.contains( id ) ) )
          .count();
    } else {
      result = mergedRanges
          .stream()
          .mapToLong( range -> range.end() - range.start() + 1 )
          .sum();
    }
    return itoa( result );
  }

  private List<Range> getRanges(Iterator<String> inputIterator) {
    List<Range> ranges = new ArrayList<>();
    while ( inputIterator.hasNext() ) {
      String line = inputIterator.next();
      if ( line.isEmpty() ) {
        break;
      }
      String[] range = line.split( "-" );
      long start = atol( range[0] );
      long end = atol( range[1] );
      ranges.add( new Range( start, end ) );
    }
    return ranges;
  }

  private List<Long> getIds(Iterator<String> inputIterator) {
    return Utils.iteratorToStream( inputIterator ).map( Long::parseLong ).toList();
  }
}
