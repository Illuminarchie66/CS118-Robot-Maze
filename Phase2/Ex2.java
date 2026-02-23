/**
* To save space, less items of information needs to be stored, and less objects need to be made.
* This can be done by first changing the array list of junction objects to be a stack of just headings.
* This is because instead of searching for the junction that needs to be accessed, it will actually always be
* the latest junction in the list, assuming we remove directions from junctions that do not go anywhere.
* Hence implementing a stack will mean no junction objects are produced, and the xy value does not need to be stored.
* Additionally, we can remove the robotData class, as even in Ex1 it was an extra space of an object, as resetting
* it is an inbuilt function of clear, any number of values can be added (so it isn't limited by maze size), and finally
* it means junctionCounter does not need to be stored.
* Furthermore, this not only removes the class and object of RobotData, and Junction, saving space and reducing complexity,
* but it also increases the speed of the operations as a linear search does not need to be performed.  
*/

import uk.ac.warwick.dcs.maze.logic.IRobot;
import java.util.*;
import java.awt.Point;

public class Ex2
{
    private int pollRun=0;
    private int explorerMode=1;
    static private Deque<Integer> stack = new ArrayDeque<Integer>();

    /**
    * This method is the start of controlling the robot, using the information that
    * the robot has stored, and the information surrounding the robot.
    * It takes the current instance of the robot, and decides what relative direction
    * it should face and move forward too.
    * @param robot This parameter is the current of the instance of the robot, and all
    * of its currently heald information, like location, heading etc.
    */
    public void controlRobot(IRobot robot) {
      int direction;
      int walls=0;

      if ((robot.getRuns() == 0) && (pollRun == 0)){
        explorerMode = 1;
      }

      // Filters out all of the walls, and finds the numbers of walls
      ArrayList<Integer> directions = new ArrayList<Integer>();
      for (int i=0; i < 4; i++){
        if (robot.look(IRobot.AHEAD + i) != IRobot.WALL){
          directions.add(IRobot.AHEAD + i);
        } else {
          walls++;
        }
      }

      direction = exploreController(robot, walls, directions);

      pollRun++;
      robot.face(direction);

    }

    /**
    * This method controls how the robot explores the maze, accounting for four scenarios:
    * - If it is the first turn the robot is moving, it will move in a random directions.
    * - If it is in a deadend.
    * - If it is in a corridor.
    * - If it is at a junction or a crossroads.
    * These conditions are determined by the number of walls surrounding the robot.
    * @param robot The instance of the robot.
    * @param walls The number of walls surrounding the robot.
    * @param directions The list of possible directions that the robot could travel.
    * @return The direction that the robot should travel.
    */
    private int exploreController(IRobot robot, int walls, ArrayList<Integer> directions){

      if (pollRun == 0){
        explorerMode = 1;
        return (randomChoose(directions));
      }

      switch (walls){
        case 3:
          return deadend();
        case 2:
          return corridor(directions);
        default:
          return junction(robot, directions);
      }
    }

    /**
    * This method decides what the robot should do when it is exploring the maze.
    * This only occurs at junctions and crossroads.
    * If it is the first time encountering the junction, it will add the heading to the stack.
    * Then it will remove all directions it has been before, and decides on and
    * randomly chooses what direction that the robot will go.
    * @param robot The instance of the robot.
    * @param beenBefore The number of spaces around the robot it has been too before.
    * @param directions The list of possible directions that the robot could travel.
    * @return The direction that the robot should travel, randomly choosing from
    * all avaliable directions it has not been too before.
    */
    private int exploring(IRobot robot, int beenBefore, ArrayList<Integer> directions){
      if (beenBefore == directions.size()){
        return(deadend());
      } else if (beenBefore == 1){
        stack.push(robot.getHeading());
      }
      directions = beenBeforeClear(robot, directions);
      return (randomChoose(directions));
    }

    /**
    * This method decides what the robot should do when it is backtracking through the maze.
    * This only occurs at junctions and crossroads.
    * If the robot has fully explored a junction, it will face the way that it came in, by
    * popping off the stack, and then it will go behind, effectively backtracking through
    * the junction and the robot will stay in backtracking mode.
    * If there are other directions for the robot to traverse, it will randomly choose from
    * from those directions and the robot will go into explore mode.
    * @param robot The instance of the robot.
    * @param beenBefore The number of spaces around the robot it has been too before.
    * @param directions The list of possible directions that the robot could travel.
    * @return The direction that the robot should travel, randomly choosing from
    * all avaliable directions it has not been too before, or traversing back the way it
    * entered the junction.
    */
    private int backtracking(IRobot robot, int beenBefore, ArrayList<Integer> directions){
      if (beenBefore == directions.size()){
        robot.setHeading(stack.pop());
        return IRobot.BEHIND;
      } else {
        explorerMode = 1;
        directions = beenBeforeClear(robot,directions);
        return (randomChoose(directions));
      }
    }

    /**
    * This method is how the robot should act upon reaching a deadend.
    * It puts the robot into backtrack mode, and then it makes it turn around
    * and go the way that it came.
    * @return The relative direction BEHIND.
    */
    private int deadend(){
      explorerMode = 0;
      return IRobot.BEHIND;
    }

    /**
    * This method is how the robot should act upon reaching a corridor.
    * The method removes the possibility of the robot going backwards,
    * and then randomly chooses the one other direction that it can go.
    * @param directions The list of possible directions that the robot could travel.
    * @return The relative direction of anything but behind (that it can go down).
    */
    private int corridor(ArrayList<Integer> directions){
      directions.remove(Integer.valueOf(IRobot.BEHIND));
      return (randomChoose(directions));
    }

    /**
    * This method is how the robot should act upon reaching a junction.
    * It finds out how many spaces the robot has been before around it.
    * Then it returns the exploring function if it is in explore mode, or
    * the backtracking function if it is backtracking mode.
    * @param robot The instance of the robot.
    * @param directions The list of possible directions that the robot could travel.
    * @return The direction intended depending on if it is exploring or backtracking.
    */
    private int junction(IRobot robot, ArrayList<Integer> directions){
      int beenBefore = beenBeforeExits(robot, directions);
      if (explorerMode == 1){
        return exploring(robot, beenBefore, directions);
      } else {
        return backtracking(robot, beenBefore, directions);
      }
    }

    /**
    * This method takes a list, and produces a random value from the list.
    * @param directions The list of possible directions that the robot could travel.
    * @return A random direction from the list the robot can travel.
    */
    private int randomChoose(ArrayList<Integer> directions){
      int randno = (int) Math.floor(Math.random()*(directions.size()));
      int temp = directions.get(randno);
      return temp;
    }

    /**
    * This method goes through a list of directions, and removes any that lead to
    * a space the robot has been before.
    * @param robot The instance of the robot.
    * @param directions The list of possible directions that the robot could travel.
    * @return A list of directions that the robot has not beeen down before.
    */
    private ArrayList<Integer> beenBeforeClear(IRobot robot, ArrayList<Integer> directions){
      int i=0;
      while (i != directions.size()){
        if (robot.look(directions.get(i)) == IRobot.BEENBEFORE){
          directions.remove(i);
        } else {
          i = i+1;
        }
      }
      return directions;
    }

    /**
    * This method goes through a list of directions and finds the number of directions that
    * would lead the robot to a space they have been before.
    * @param robot The instance of the robot.
    * @param directions The list of possible directions that the robot could travel.
    * @return The number of directions that the robot has been before.
    */
    private int beenBeforeExits(IRobot robot, ArrayList<Integer> directions){
      // Iterates through list of possible directions, and finds how many beenBefore values there are
      int beenBefore = 0;
      for (int i=0; i < directions.size(); i++){
        if (robot.look(directions.get(i)) == IRobot.BEENBEFORE){
          beenBefore++;
        }
      }
      return(beenBefore);
    }

    /**
    * This method is called upon the robot reaching the target, and it resets the stack.
    */
    public void reset(){
      stack.clear();
      pollRun = 0;
    }

}
