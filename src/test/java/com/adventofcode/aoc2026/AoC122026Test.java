package com.adventofcode.aoc2026;

import static com.adventofcode.AbstractSolutionTest.Type.FIRST;
import static com.adventofcode.AbstractSolutionTest.Type.SECOND;
import static com.adventofcode.utils.Utils.EARLY_CHRISTMAS;

import com.adventofcode.AbstractSolutionTest;
import com.adventofcode.Solution;
import java.util.List;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Parameterized.class)
public class AoC122026Test extends AbstractSolutionTest {

  private static final Solution INSTANCE = new AoC122026();

  public AoC122026Test(final Type type, final String input, final String result) {
    super( INSTANCE, type, input, result );
  }

  @Parameters(name = PARAMETERS_MESSAGE)
  public static Iterable<Object[]> data() {
    return List.of( new Object[][]{
        {FIRST, """
                Room "T":
                
                92tt9
                2929t
                TTt2T
                ttt29
                99t9t
                
                ##.##
                ##..#
                ..#..
                #...#
                ##.##
                
                
                Room "t":
                
                t9tt9
                9t2tt
                t9t9t
                tt22t
                9tt29
                
                ##.##
                ##..#
                ..#..
                #..##
                ##.##
                
                
                Room "9":
                
                92229
                ttt9t
                t2ttt
                t9t29
                9tt9t
                
                ##.##
                ###.#
                ..#..
                #.###
                ##.##
                
                
                Room "2":
                
                92299
                222t2
                222t2
                9t222
                29229
                
                ##.##
                #..##
                ..#..
                ##..#
                ##.##
                """, "19472200"},
        {FIRST, getInput( INSTANCE ), "814758789113324"},
        {SECOND, getInput( INSTANCE ), EARLY_CHRISTMAS}
    } );
  }
}