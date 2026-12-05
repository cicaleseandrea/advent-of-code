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
public class AoC052026Test extends AbstractSolutionTest {

  private static final Solution INSTANCE = new AoC052026();

  public AoC052026Test(final Type type, final String input, final String result) {
    super( INSTANCE, type, input, result );
  }

  @Parameters(name = PARAMETERS_MESSAGE)
  public static Iterable<Object[]> data() {
    return List.of( new Object[][]{
        {FIRST, "[9] [*9] [/2] [1->9] [oct] [bksp]", "4268"},
        {FIRST, getInput( INSTANCE ), "14845"},
        {SECOND, "[9] [*9] [/2] [1->9] [oct] [bksp]", "35332647"},
        {SECOND, getInput( INSTANCE ), "42224328"}
    } );
  }
}