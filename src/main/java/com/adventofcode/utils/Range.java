package com.adventofcode.utils;

import static java.lang.Math.addExact;
import static java.lang.Math.max;
import static java.lang.Math.min;
import static java.lang.Math.subtractExact;
import static java.util.Comparator.comparingLong;

import com.google.common.base.Preconditions;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;


public record Range(long start, long end) {

  public Range {
    Preconditions.checkArgument( start <= end, "start must be <= end" );
  }

  public boolean contains(long value) {
    return start <= value && value <= end;
  }

  public long size() {
    return end - start + 1;
  }

  public Optional<Range> keepLessThan(final long value, final boolean includeEqual) {
    return keepBetween( Long.MIN_VALUE, value, includeEqual );
  }

  public Optional<Range> keepMoreThan(final long value, final boolean includeEqual) {
    return keepBetween( value, Long.MAX_VALUE, includeEqual );
  }

  public Optional<Range> keepBetween(final long min, final long max, final boolean includeEqual) {
    if ( max < start() || (max == start() && !includeEqual) ) {
      return Optional.empty();
    }
    if ( min > end() || (min == end() && !includeEqual) ) {
      return Optional.empty();
    }
    long start = max( min, start() );
    if ( start == min && !includeEqual ) {
      start = addExact( start, 1 );
    }
    long end = min( max, end() );
    if ( end == max && !includeEqual ) {
      end = subtractExact( end, 1 );
    }
    if ( start > end ) {
      return Optional.empty();
    }
    return Optional.of( new Range( start, end ) );
  }

  public static List<Range> mergeRanges(Collection<Range> ranges) {
    if ( ranges.isEmpty() ) {
      return List.of();
    }
    Iterator<Range> sortedRanges = ranges.stream()
        .sorted( comparingLong( Range::start ) ).iterator();
    LinkedList<Range> mergedRanges = new LinkedList<>();
    mergedRanges.add( sortedRanges.next() );
    while ( sortedRanges.hasNext() ) {
      Range curr = sortedRanges.next();
      Range prev = mergedRanges.getLast();
      if ( overlap( prev, curr ) ) {
        mergedRanges.removeLast();
        mergedRanges.add( mergeRanges( prev, curr ) );
      } else {
        mergedRanges.add( curr );
      }
    }
    return mergedRanges;
  }

  private static Range mergeRanges(Range a, Range b) {
    return new Range( min( a.start, b.start ), max( a.end, b.end ) );
  }

  private static boolean overlap(Range a, Range b) {
    //overlap or adjacent
    return !(a.start > b.end + 1 || b.start > a.end + 1);
  }
}
