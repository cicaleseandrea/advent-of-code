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
public class AoC042026Test extends AbstractSolutionTest {

  private static final Solution INSTANCE = new AoC042026();

  public AoC042026Test(final Type type, final String input, final String result) {
    super( INSTANCE, type, input, result );
  }

  @Parameters(name = PARAMETERS_MESSAGE)
  public static Iterable<Object[]> data() {
    return List.of( new Object[][]{
        {FIRST, "rgbrgbrgbr", "3"},
        {FIRST, "?rv", "2"},
        {FIRST, "o??v???y", "5"},
        {FIRST, "??bg?v??", "4"},
        {FIRST, "??b?????", "1"},
        {FIRST, "???", "1"},
        {FIRST, """
                rgbrgbrgbr
                ?rv
                o??v???y
                ??bg?v??
                ??b?????
                ???
                """, "16"},
        {FIRST, getInput( INSTANCE ), "7995"},
        {SECOND, """
                rro??
                ?g
                ?g???
                ??r?????
                ??g?
                ??
                yy?v?o
                ???v
                b?g??
                ?y??v?or
                ????r?o
                ??
                ?????
                ?r??v?r
                """, "16"},
        {SECOND, getInput( INSTANCE ), "1813"}
    } );
  }
}