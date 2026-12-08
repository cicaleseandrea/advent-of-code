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
public class AoC082026Test extends AbstractSolutionTest {

  private static final Solution INSTANCE = new AoC082026();

  public AoC082026Test(final Type type, final String input, final String result) {
    super( INSTANCE, type, input, result );
  }

  @Parameters(name = PARAMETERS_MESSAGE)
  public static Iterable<Object[]> data() {
    return List.of( new Object[][]{
        {FIRST, """
                Seed: abcde
                Password start: 60
                Password length: 8
                """, "dceacbed"},
        {FIRST, getInput( INSTANCE ), "fhdfgshdrwgshqhd"},
        {SECOND, """
                Seed: abcde
                Password start: 60
                Password length: 8
                """, "edebcaac"},
        {SECOND, getInput( INSTANCE ), "frwhsgfdqfrwgsdh"}
    } );
  }
}