// I designed my program so that the robot wouldn't go to collide with a wall. While originally I was going to implement a while loop that would check constantly if it hit a wall, I thought that would be very ineffecient.
// Instead I designed it so that the robot would look all around itself first, find the directions it could go without bumping into a wall, and then choose randomly, rreducing the number of unnecessary operations.
// This was done using a simple for loop that would iterate around the directions the robot could look in.

import uk.ac.warwick.dcs.maze.logic.IRobot;
import java.util.*;

public class DumboController1
{

  int direction = IRobot.AHEAD;

  // Creates a dictionary for fast retrieval

  static Map<Integer, String> stringDirections = new HashMap<>();
  static Map<Integer, String> currentSituation = new HashMap<>();

  static {

    // These dictionaries are created in a static outside of the function, so they only have to be made once
    stringDirections.put(IRobot.AHEAD, "forward");
    stringDirections.put(IRobot.AHEAD +1, "right");
    stringDirections.put(IRobot.AHEAD +2, "backward");
    stringDirections.put(IRobot.AHEAD +3, "left");

    // The number used here is in reference to the number of walls
    currentSituation.put(0, "at a crossroad");
    currentSituation.put(1, "at a junction");
    currentSituation.put(2, "down a corridor");
    currentSituation.put(3, "at a deadend");
  }

	public void controlRobot(IRobot robot) {

    robot.setHeading(IRobot.NORTH);

		int randno;
    int walls=0;
    ArrayList<Integer> Directions = new ArrayList<>();

    if (robot.look(direction) == IRobot.WALL)
    {
      System.out.println("There is a wall in front");
      // Creates a list of directions that do not have walls in front of them
      for (int i=0; i < 4; i++){
        if (robot.look(IRobot.AHEAD + i) != IRobot.WALL){
          Directions.add(IRobot.AHEAD + i);
        } else {
          // Incremenets the wall value as this direction, has a wall
          walls++;
        }
      }

    	// Select a random number
    	randno = (int) Math.round(Math.random()*(Directions.size()-1));

    	// Convert this to a direction
    	direction = Directions.get(randno);

      Directions.clear();
    }

		robot.face(direction); /* Face the robot in this direction */

    System.out.println("I'm going " + stringDirections.get(direction) + " " + currentSituation.get(walls));
	}

}
