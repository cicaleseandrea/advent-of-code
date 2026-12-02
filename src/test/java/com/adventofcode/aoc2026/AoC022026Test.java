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
public class AoC022026Test extends AbstractSolutionTest {

  private static final Solution INSTANCE = new AoC022026();

  public AoC022026Test(final Type type, final String input, final String result) {
    super( INSTANCE, type, input, result );
  }

  @Parameters(name = PARAMETERS_MESSAGE)
  public static Iterable<Object[]> data() {
    return List.of( new Object[][]{
        {FIRST, "obbvb", "16"},
        {FIRST, "roygbv", "11"},
        {FIRST, "vbgyor", "30"},
        {FIRST, "vvvvvv", "35"},
        {FIRST, getInput( INSTANCE ), "3645"},
        {SECOND, "rybryb", "32"},
        {SECOND, "vrvbvg", "33"},
        {SECOND, "groovyyoyo", "55"},
        {SECOND, "roygbvroygbvroygbv", "103"},
        {SECOND, getInput( INSTANCE ), "5887"}
    } );
  }
}