// The design to this problem is heavily focused around the idea of priority. Priority in many ways can be described as a way of ordering some set.
// After the list of directions is filtered as to remove directions that lead to a wall, my program maps the values of isTargetXXXX to priority, which was found by expressing the inputs and outputs as a truthtable.
// Once priorities can be mapped, the list can be traversed, comparing priority, until the greatest priority is found. As the list is traversed randomly, that means that the condition of randomly choosing is satisfied.
// This method was chosen as it reduces the number of if statements, and reduces the number of unnecessary comparisons and checks.
// Whilst the robot will always home in on the target, it will not always reach it, as if a pathway goes to a deadend, it will get itself trapped in an endless loop of going back and forth between two squares, in its attempts to home in.
// The robot could be improved by implementing a system that prevents it from getting trapped in cycles, so it will always reach its target.

import uk.ac.warwick.dcs.maze.logic.IRobot;
import java.awt.Point;
import java.util.*;

public class HomingController
{

  static Map<Integer, String> stringDirections = new HashMap<>();
  static Map<Integer, String> currentSituation = new HashMap<>();

  static {
    // These dictionaries are created in a static outside of the function, so they only have to be made once
    stringDirections.put(IRobot.NORTH, "forward");
    stringDirections.put(IRobot.NORTH +1, "right");
    stringDirections.put(IRobot.NORTH +2, "backward");
    stringDirections.put(IRobot.NORTH +3, "left");

    // The number used here is in reference to the number of walls
    currentSituation.put(0, "at a crossroad");
    currentSituation.put(1, "at a junction");
    currentSituation.put(2, "down a corridor");
    currentSituation.put(3, "at a deadend");
  }

  public void controlRobot(IRobot robot) {
    // defines current location and target location before isTargetXXXX functions, to reduce number of unnecessary procedures
    Point current = robot.getLocation();
    Point target = robot.getTargetLocation();

    int walls = 0;

    // this filters out all directions that have walls in front of them
    ArrayList<Integer> Directions = new ArrayList<>();
    for (int i=0; i < 4; i++){
      if (lookHeading(robot, IRobot.NORTH + i) != IRobot.WALL){
        Directions.add(IRobot.NORTH + i);
      } else {
        walls++;
      }
    }

    int isNorth = isTargetNorth(current, target);
    int isEast = isTargetEast(current, target);

    // Directions is a list with all walls filtered out
    int heading = headingController(robot, isNorth, isEast, Directions);
    ControlTest.test(heading, robot);
    robot.setHeading(heading);

    System.out.println("I'm going " + stringDirections.get(heading) + " " + currentSituation.get(walls));

  }

  private byte isTargetNorth(Point current, Point target){
    // takes the current location of the robot, and its target location; and compares the two:
    if (current.y > target.y){
      return 1; // target is north of the robot
    }
    else if (current.y == target.y){
      return 0; // target is same latitude of the robot
    }
    else{
      return -1; // target is south of the robot
    }
  }

  private byte isTargetEast(Point current, Point target){
    // Takes the current location of the robot, and its target location; and compares the two:
    if (current.x < target.x){
      return 1; // target is east of the robot
    }
    else if (current.x == target.x){
      return 0; // target is same longitude of the robot
    }
    else{
      return -1; // target is west of the robot
    }
  }

  private int lookHeading(IRobot robot, int direction){
    robot.setHeading(direction); // makes robot face the intended direction
    return robot.look(IRobot.AHEAD); // looks forward in that direction
  }

  private int randomDir(ArrayList<Integer> directions){
    // returns a random element from the list, and deletes said element from list
    int randno = (int) Math.floor(Math.random()*(directions.size()));
    int temp = directions.get(randno);
    directions.remove(randno);
    return temp;
  }

  private int priorityFunc(int isNorth, int isEast, int direction){
    // this function maps the inputs of isNorth and isEast to outputs that determine the priority of a direction
    // for example if the target is North and West of the robot, Priority(North) = 1, P(E) = -1, P(S) = -1, P(W) = 1
    // if target is directly in line with the robot, then the perpendicular direction is the greatest priority
    Map<Integer, Integer> reference = new HashMap<>();
    reference.put(IRobot.NORTH, isNorth);
    reference.put(IRobot.EAST, isEast);
    reference.put(IRobot.SOUTH, -1*isNorth);
    reference.put(IRobot.WEST, -1*isEast);

    return reference.get(direction);
  }

  private int headingController(IRobot robot, int isNorth, int isEast, ArrayList<Integer> directions){
    // first takes a random direction, and assumes it is greatest priority
    // then it traverses the list of remaining directions (randomly) and compares the priority of the chosen direction, and the current directions
    // if current direction has a greater priority, then current direction has new greatets priority, and is 'chosen'
    // priority is also updated
    int chosen = randomDir(directions);
    int priority = priorityFunc(isNorth, isEast, chosen);
    while (directions.size() != 0){
      int temp = randomDir(directions);
      if (priorityFunc(isNorth, isEast, temp) > priority){
        chosen = temp;
        priority = priorityFunc(isNorth, isEast, temp);
      }
    }
    return chosen; // this will always be the direction with the greatest priority
  }

  public void reset() {
    ControlTest.printResults();
  }
} 
