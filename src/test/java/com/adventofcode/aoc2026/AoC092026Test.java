package com.adventofcode.aoc2026;

import static com.adventofcode.AbstractSolutionTest.Type.FIRST;
import static com.adventofcode.AbstractSolutionTest.Type.SECOND;

import com.adventofcode.AbstractSolutionTest;
import com.adventofcode.Solution;
import java.util.List;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Parameterized.class)
public class AoC092026Test extends AbstractSolutionTest {

  private static final Solution INSTANCE = new AoC092026();

  public AoC092026Test(final Type type, final String input, final String result) {
    super( INSTANCE, type, input, result );
  }

  @Parameters(name = PARAMETERS_MESSAGE)
  public static Iterable<Object[]> data() {
    return List.of( new Object[][]{
        {FIRST, """
                ...#..
                ......
                F...F.
                L..7..
                ......
                ...#..
                """, "290521"},
        {FIRST, """
                F-7
                |#|
                L-J
                """, "50104"},
        {FIRST, """
                ..........
                .|.F..|...
                ..|....-..
                ...L.F-..J
                L...#...-.
                .....-...|
                ..7#L..|..
                |.........
                ..||..-.-.
                ..........
                """, "1853455"},
        {FIRST, getInput( INSTANCE ), "8091056495"},
        {SECOND, """
                F-7#F7
                L.....
                F..JF.
                L..7..
                F.....
                L-J#LJ
                """, "662985"},
        {SECOND, """
                ...#..
                ......
                F...F.
                L..7..
                ......
                ...#..
                """, "662985"},
        {SECOND, """
                ..........
                .|.F..|...
                ..|....-..
                ...L.F-..J
                L...#...-.
                .....-...|
                ..7#L..|..
                |.........
                ..||..-.-.
                ..........
                """, "2663193"},
        {SECOND, getInput( INSTANCE ), "8792628563"}
    } );
  }
}