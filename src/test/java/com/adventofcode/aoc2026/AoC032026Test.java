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
public class AoC032026Test extends AbstractSolutionTest {

  private static final Solution INSTANCE = new AoC032026();

  public AoC032026Test(final Type type, final String input, final String result) {
    super( INSTANCE, type, input, result );
  }

  @Parameters(name = PARAMETERS_MESSAGE)
  public static Iterable<Object[]> data() {
    return List.of( new Object[][]{
        {FIRST, """
                #...#
                .....
                .....
                .....
                #...#
                """, "1"},
        {FIRST, """
                .#..#
                .....
                .....
                .#..#
                .....
                """, "1"},
        {FIRST, """
                .....
                .....
                .##..
                .##..
                .....
                """, "1"},
        {FIRST, """
                #.###
                .##.#
                ##.##
                .#.#.
                .##.#
                """, "1"},
        {FIRST, """
                #..#
                .##.
                .##.
                #..#
                """, "2"},
        {FIRST, """
                #...#
                .....
                ..#.#
                .....
                #.#.#
                """, "2"},
        {FIRST, """
                #...#..
                .......
                ..#...#
                .......
                #...#..
                .......
                ..#...#
                """, "2"},
        {FIRST, """
                .##..
                .##.#
                .....
                #.##.
                ..##.
                """, "2"},
        {FIRST, """
                #.#.#
                .....
                #.#.#
                .....
                #.#.#
                """, "5"},
        {FIRST, """
                #####
                #####
                #####
                #####
                #####
                """, "30"},
        {FIRST, getInput( INSTANCE ), "390"},
        {SECOND, """
                #...#
                .....
                .....
                .....
                #...#
                """, "1"},
        {SECOND, """
                .#...
                ....#
                .....
                #....
                ...#.
                """, "1"},
        {SECOND, """
                ..#..
                .....
                #...#
                .....
                ..#..
                """, "1"},
        {SECOND, """
                ....#..
                .......
                #......
                .......
                ......#
                .......
                ..#....
                """, "1"},
        {SECOND, """
                #..#..#
                .......
                .......
                #..#..#
                .......
                .......
                #..#..#
                """, "6"},
        {SECOND, """
                ..#....
                ....#..
                .#....#
                ...#...
                #....#.
                ..#....
                ....#..
                """, "6"},
        {SECOND, """
                #.###
                .##.#
                ##.##
                .#.#.
                .##.#
                """, "5"},
        {SECOND, """
                #######
                #######
                #######
                #######
                #######
                #######
                #######
                """, "196"},
        {SECOND, getInput( INSTANCE ), "2408"}
    } );
  }
}