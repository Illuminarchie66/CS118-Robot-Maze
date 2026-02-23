// To ensure fair probabilities the round function had to be changed to the floor function. The round function has a larger range of values that would be rounded upwards as round down (0,0.499999...) and to round up its between [0.5, 0.9999...) which is a larger range.
// Hence to solve this the floor function is used, as this has an equal range to round down for each interval of numbers, therefore equal probabilities.
// This method was similarly used for the 1 to 8 section, where there was a random variable of chance, and if it was equal to 0, then the operation to change direction would proceed.
// This wasn't disruptive as the operation to change direction was already self contained within its own effective function, and hence it had no impact on the program other than giving the robot more oppertunities to change direction.
// Additionally it was designed to work with the other issue of changing direction upon reaching a wall, as the if statement used an OR operator so that either of them could be in effect, or both.
// It could potentially have been implemented a better way with a more effecient random function from an already existing java API, however I can not see a better method than containing the direction changing function within an if statement.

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

    // Generates a value to be used as a probability
    int chance = (int) Math.floor(Math.random()*8);

    if ((robot.look(direction) == IRobot.WALL) || (chance == 0))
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
    	randno = (int) Math.floor(Math.random()*(Directions.size()));

    	// Convert this to a direction
      System.out.println(Directions);

    	direction = Directions.get(randno);

      Directions.clear();
    }

		robot.face(direction); /* Face the robot in this direction */

    System.out.println("I'm going " + stringDirections.get(direction) + " " + currentSituation.get(walls));
	}

}
