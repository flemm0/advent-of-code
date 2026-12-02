import aoc2025.*

/** Usage: Main [question [part]]
  * No arguments runs every question; a question alone runs both of its parts.
  */
object Main:

  /** Each question's parts, in order. A part prints its own answer when run. */
  val solutions: Map[Int, List[() => Unit]] = Map(
    1 -> List(
      () =>
        val q1p1Result = Q1.crackSafe(Q1.parseInput("2025_Q1.txt"))
        println(s"The password to open the door is ${q1p1Result}."),
      () =>
        val q1p2Result = Q1.crackSafeForReal(50, Q1.parseInput("2025_Q1.txt"))
        println(s"The password to open the door using the click method is ${q1p2Result}.")
    ),
    2 -> List(
      () =>
        val q2p1Result = Q2.findInvalidIds(Q2.parseInput("2025_Q2.txt"))(Q2.isInvalidId)
        println(s"The sum of all invalid IDs is ${q2p1Result}."),
      () =>
        val q2p2Result = Q2.findInvalidIds(Q2.parseInput("2025_Q2.txt"))(Q2.isInvalidIdFull)
        println(s"The sum of all invalid IDs using the new rule is ${q2p2Result}.")
    ),
    3 -> List(
      () =>
        val q3p1Result = Q3.totalOutputJoltage(2)(Q3.parseInput("2025_Q3.txt"))
        println(s"The total output joltage with 2 digits is ${q3p1Result}."),
      () =>
        val q3p2Result = Q3.totalOutputJoltage(12)(Q3.parseInput("2025_Q3.txt"))
        println(s"The total output joltage with 12 digits is ${q3p2Result}.")
    ),
    4 -> List(
      () =>
        val q4p1Result = Q4.totalAccessiblePositions(Q4.parseInput("2025_Q4.txt"))
        println(s"The total number of accessible positions is ${q4p1Result}."),
      () =>
        val q4p2Result = Q4.totalAccessiblePositionsWithRemoval(Q4.parseInput("2025_Q4.txt"))
        println(s"The total number of accessible positions with removal is ${q4p2Result}.")
    ),
    5 -> List(
      () =>
        val q5p1Result = Q5.countFreshIngredients(
          Q5.parseInput("2025_Q5.txt")._1,
          Q5.parseInput("2025_Q5.txt")._2
        )
        println(s"The total number of fresh ingredients is ${q5p1Result}."),
      () =>
        val q5p2Result = Q5.countTotalFreshIngredients(Q5.parseInput("2025_Q5.txt")._1)
        println(s"The total number of all fresh ingredients reanges is ${q5p2Result}.")
    ),
    6 -> List(
      () =>
        val q6p1Result = Q6.solveCephlapodMathProblem(
          Q6.parseColumnExpressionsByRows(Q6.parseInput("2025_Q6.txt"))
        )
        println(s"The answer to the cephlapod math problem is ${q6p1Result}."),
      () =>
        val q6p2Result = Q6.solveCephlapodMathProblem(
          Q6.parseColumnExpressionsByChars(Q6.parseInput("2025_Q6.txt"))
        )
        println(s"The answer to the cephlapod math problem using char parsing is ${q6p2Result}.")
    ),
    7 -> List(
      () =>
        val q7p1Result = Q7.totalBeamSplits(Q7.parseInput("2025_Q7.txt"))
        println(s"The total number of beam splits is ${q7p1Result}."),
      () =>
        val q7p2Result = Q7.totalBeamTimelines(Q7.parseInput("2025_Q7.txt"))
        println(s"The total number of beam timelines is ${q7p2Result}.")
    ),
    8 -> List(
      () =>
        val q8p1Result = Q8.threeLargestJunctionsProduct(
          Q8.formJunctions(
            Q8.shortestConnections(
              Q8.parseInput("2025_Q8.txt"), 1000
            )
          )
        )
        println(s"The product of the sizes of the three largest junctions is ${q8p1Result}."),
      () =>
        val q8p2Result = Q8.formJunctionsUntilAllConnected(
          Q8.shortestConnections(
            Q8.parseInput("2025_Q8.txt"),
            Q8.parseInput("2025_Q8.txt").size * Q8.parseInput("2025_Q8.txt").size
          ).map(_._1),
          Q8.parseInput("2025_Q8.txt").map(List(_))
        )
        println(s"The product of the x coordinates of the final junction is ${q8p2Result}.")
    ),
    9 -> List(
      () =>
        val q9p1Result = Q9.largestRectangleArea(
          Q9.makeRectangles(
            Q9.parseInput("2025_Q9.txt")
          )
        )
        println(s"The area of the largest rectangle is ${q9p1Result}."),
      () =>
        val q9p2Result = Q9.largestNonOverlappingRectangleArea(
          Q9.makeRectangles(Q9.parseInput("2025_Q9.txt")),
          Q9.makeBoundaries(Q9.parseInput("2025_Q9.txt"))
        )
        println(s"The area of the largest rectangle within boundaries is ${q9p2Result}.")
    ),
    10 -> List(
      () =>
        val q10p1Result = Q10.configureAllMachines(
          Q10.parseInput("2025_Q10.txt").map {
            case (diagram, wirings, joltageReqs) =>
              (diagram, wirings)
          }
        )
        println(s"The total number of button presses to configure all machines is ${q10p1Result}."),
      () =>
        val q10p2Result = Q10.configureAllMachinesWithJoltageRequirements(
          Q10.parseInput("2025_Q10.txt")
        )
        println(s"The total number of button presses to configure all machines with joltage requirements is ${q10p2Result}.")
    ),
    11 -> List(
      () =>
        val q11p1Result = Q11.countAllPaths(Q11.parseInput("2025_Q11.txt"))
        println(s"The total number of distinct paths through the devices is ${q11p1Result}."),
      () =>
        val q11p2Result = Q11.countAllProblematicPaths(Q11.parseInput("2025_Q11.txt"))
        println(s"The total number of distinct problematic paths through the devices is ${q11p2Result}.")
    ),
    12 -> List(
      () =>
        val (presents, regions) = Q12.parseInput("2025_Q12.txt")
        val q12p1Result = Q12.regionsThatCanFitPresents(presents, regions)
        println(s"The number of regions that can fit the presents is ${q12p1Result}.")
    )
  )

  def main(args: Array[String]): Unit =
    val onlyQuestion = args.lift(0).map(_.toInt)
    val onlyPart = args.lift(1).map(_.toInt)

    val divider = "\n" + "=" * 80 + "\n"

    println("2025 Main")

    val questions = onlyQuestion match
      case Some(q) if !solutions.contains(q) =>
        sys.error(s"There is no question $q. Questions are ${solutions.keys.min} to ${solutions.keys.max}.")
      case Some(q) => List(q)
      case None    => solutions.keys.toList.sorted

    for q <- questions do
      println(divider)
      val parts = solutions(q)
      onlyPart match
        case Some(p) if p < 1 || p > parts.size =>
          sys.error(s"Question $q has no part $p. It has ${parts.size} part(s).")
        case Some(p) => parts(p - 1)()
        case None    => parts.foreach(_())
