package com.adventofcode.aoc2026;

import static java.lang.Double.NEGATIVE_INFINITY;
import static java.lang.Double.POSITIVE_INFINITY;

import com.adventofcode.Solution;
import com.adventofcode.utils.Utils;
import com.google.ortools.Loader;
import com.google.ortools.linearsolver.MPConstraint;
import com.google.ortools.linearsolver.MPSolver;
import com.google.ortools.linearsolver.MPVariable;
import java.util.HashMap;
import java.util.List;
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
    // import native libraries needed for using ortools
    Loader.loadNativeLibraries();
    // create the linear solver
    MPSolver solver = MPSolver.createSolver( "GLOP" );
    if ( solver == null ) {
      throw new IllegalArgumentException( "Could not create solver using ortools" );
    }

    final HashMap<String, MPVariable> variables = new HashMap<>();
    input.forEach( line -> addInstruction( line, variables, solver ) );

    // solve the problem
    final MPSolver.ResultStatus resultStatus = solver.solve();
    final String goal = first ? "SHOVEL" : "X";
    final long coordI = (long) variables.get( goal + "i" ).solutionValue();
    final long coordJ = (long) variables.get( goal + "j" ).solutionValue();
    return coordI + "," + coordJ;
  }

  private static void addInstruction(final String line, final HashMap<String, MPVariable> variables,
      final MPSolver solver) {
    final List<Long> numbers = Utils.toLongList( line );
    final List<String> words = Utils.splitOnTabOrSpace( line );
    final String location = words.get( 0 );
    // constraints represent a location instruction
    if ( words.get( 2 ).equals( "at" ) ) {
      addConstraintAt( location, numbers.get( 0 ), numbers.get( 1 ), variables, solver );
    } else if ( words.get( 3 ).equals( "from" ) ) {
      final String offset = words.get( 4 );
      addConstraintFrom( location, offset, numbers.get( 0 ), numbers.get( 1 ), variables, solver );
    } else {
      final String lowerBound = words.get( 3 );
      final String upperBound = words.get( 5 );
      addConstraintBetween( location, lowerBound, upperBound, variables, solver );
    }
  }

  private static void addConstraintAt(final String location, final long i, final long j,
      final HashMap<String, MPVariable> variables, final MPSolver solver) {
    addVariables( location, variables, solver );

    MPConstraint constrI = solver.makeConstraint( i, i );
    constrI.setCoefficient( variables.get( location + "i" ), 1.0 );

    MPConstraint constrJ = solver.makeConstraint( j, j );
    constrJ.setCoefficient( variables.get( location + "j" ), 1.0 );
  }

  private static void addConstraintFrom(final String location, final String offset, final long i,
      final long j, final HashMap<String, MPVariable> variables, final MPSolver solver) {
    addVariables( location, variables, solver );
    addVariables( offset, variables, solver );

    MPConstraint constrI = solver.makeConstraint( i, i );
    constrI.setCoefficient( variables.get( location + "i" ), 1.0 );
    constrI.setCoefficient( variables.get( offset + "i" ), -1.0 );

    MPConstraint constrJ = solver.makeConstraint( j, j );
    constrJ.setCoefficient( variables.get( location + "j" ), 1.0 );
    constrJ.setCoefficient( variables.get( offset + "j" ), -1.0 );
  }

  private static void addConstraintBetween(final String location, final String lowerBound,
      final String upperBound, final HashMap<String, MPVariable> variables, final MPSolver solver) {
    addVariables( location, variables, solver );
    addVariables( lowerBound, variables, solver );
    addVariables( upperBound, variables, solver );

    MPConstraint constrI = solver.makeConstraint( 0.0, 0.0 );
    constrI.setCoefficient( variables.get( location + "i" ), 2.0 );
    constrI.setCoefficient( variables.get( lowerBound + "i" ), -1.0 );
    constrI.setCoefficient( variables.get( upperBound + "i" ), -1.0 );

    MPConstraint constrJ = solver.makeConstraint( 0.0, 0.0 );
    constrJ.setCoefficient( variables.get( location + "j" ), 2.0 );
    constrJ.setCoefficient( variables.get( lowerBound + "j" ), -1.0 );
    constrJ.setCoefficient( variables.get( upperBound + "j" ), -1.0 );
  }

  private static void addVariables(final String name, final HashMap<String, MPVariable> variables,
      final MPSolver solver) {
    // each variable represents a location's i or j
    variables.computeIfAbsent( name + "i",
        k -> solver.makeNumVar( NEGATIVE_INFINITY, POSITIVE_INFINITY, name + "i" ) );
    variables.computeIfAbsent( name + "j",
        k -> solver.makeNumVar( NEGATIVE_INFINITY, POSITIVE_INFINITY, name + "j" ) );
  }
}
