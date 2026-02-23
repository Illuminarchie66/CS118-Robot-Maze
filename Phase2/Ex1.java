/**
* The process to complete this exercise came fairly naturally. Building off of the first coursework, it was a process of removing all walls from
* the pool of possible directions the robot could traverse. Following this each function followed a fairly similar logic to them. The controller
* methods were useful in differentiating the functionality of the program, and testing it to find errors. The junction and crossroads method was
* combined as it would have been redundant to repeat the same code for each. Additionally, the backtracking and exploring functions were only made
* for the junction/crossroad case, as it would have otherwise been much repeated and redundant code. The way in which the code was made to be more
* effecient was by using a filter method. This was the logic of reducing the number of possibilities that would have to be checked, which was done
* by reducing an array down to the only possible destinations that can be selected. The RobotData class was designed as an object that the robot
* would access useful information about how it progressed the maze. It was made with the intent of holding an array list of junction objects, storing
* the xy coordinates of each junction encountered, and the heading it was entered in. The class then had several subsidary methods to make accessing
* and manipulating the data easier. This would be more optimized to using an array, where doing anything with that is frustrating, but with a more
* complex data structure of array lists, it allows for the easy manipulation of its details. The explorer method added new junctions when encountered
* and the backtracking method interacted with this class by using its searchJunction method. This performs a linear search comparing the current location
* to the xy coordinates of the junctions; and this works as only one junction with those coordinates will be added in the non loopy maze. The explorer
* and backtracker code only look at the case in which it is a junction/crossroad, and it tests for two conditions for each. If the junction is fully
* explored (this is tested by comparing the number of beenBefore spaces to the size of the list of potential directions), or if it is not.
* For the explorer function: if it first encountering a junction, it will add it to the robot data, then it removes all spaces
* where you have been before, and it randomly chooses. For the backtracking function: if the junction is fully explored then it will make the robot
* reverse back through the junction the way that it came in, else it would go into explorer mode and search down another free path.
* There is a bit of repeated code that could be condensed, and that is combining the beenBeforeExits and beenBeforeClear. This because they each check
* for not of each other's conditions (is the direction ahead a been before or not). The code here can be done by using the size of each array, but
* for an unknown reason it caused complications, and furthermore this way keeps the program more readable. Assuming there are no loops, the robot will
* always find the target, as this performs a depth first search on the maze tree. If we imagine each junction or crossroads as a node with multiple
* children extending off of it, then we know that eventually one path of branches will arrive at the node, as we are exploring each branch. The worst
* case scenario would be for the robot to explore every single path possible when searching, which is a result of randomness and pure chance.
*/

import uk.ac.warwick.dcs.maze.logic.IRobot;
import java.util.*;
import java.awt.Point;

public class Ex1
{
    private int pollRun=0;
    private int explorerMode=1;
    private RobotData robotData;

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

      /**
      * If the robot is in a new maze, it will want new robotData, and to be sure to start
      * off in exploring mode.
      */
      if ((robot.getRuns() == 0) && (pollRun == 0)){
        robotData = new RobotData();
        explorerMode = 1;
      }

      /**
      * Filters out all of the walls from the array, and finds the numbers of walls.
      */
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
    * If it is the first time encountering the junction, it will add the heading
    * and the location to the robotData.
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
        robotData.junctionAdd(robot.getLocation(), robot.getHeading());
      }
      directions = beenBeforeClear(robot, directions);
      return (randomChoose(directions));
    }

    /**
    * This method decides what the robot should do when it is backtracking through the maze.
    * This only occurs at junctions and crossroads.
    * If the robot has fully explored a junction, it will face the way that it came in, by
    * accessing robotData and retrieving the heading by searching the x,y coordinates, and
    * then it will go behind, effectively backtracking through the junction and the robot
    * will stay in backtracking mode.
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
        robot.setHeading(robotData.searchJunction(robot.getLocation()));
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
      int beenBefore = 0;
      for (int i=0; i < directions.size(); i++){
        if (robot.look(directions.get(i)) == IRobot.BEENBEFORE){
          beenBefore++;
        }
      }
      return(beenBefore);
    }


    /**
    * This method is called upon the robot reaching the target, and it resets the robotData.
    */
    public void reset(){
      robotData.empty();
      pollRun = 0;
    }
}

class RobotData
{
    private static ArrayList<Junction> juncCoords = new ArrayList<>();

    public RobotData(){}

    /**
    * This method adds a junction object to the list of junctions in the robotData.
    * @param current This is a Point object where the junction is.
    * @param facing This is the heading the robot is facing when it entered the junction.
    */
    public void junctionAdd(Point current, int facing){
      Junction junc = new Junction(current.x, current.y, facing);
      juncCoords.add(junc);
    }

    /**
    * This method goes through every junction in the list and outputs the xy coordinates
    * and the heading that the robot entered the junction in.
    */
    public void junctionsPrint(){
      for (int i=0; i<juncCoords.size(); i++){
        Junction junc = juncCoords.get(i);
        System.out.print("[x = " + junc.x + ", y = " + junc.y + ", direction = " + junc.arrived + "], ");
      }
      System.out.println("");
    }

    /**
    * This performs a linear search on the list, comparing the current location of the robot is the same as any junction.
    * If it is the same, then it will return the heading stored in the junction object.
    * It has a contingency so it always returns something (-1), however as this function is only called when at a junction, it should never return this.
    * @param current This is a Point object where the junction is.
    * @return The heading that is stored in the junction object, which is how the robot entered the junction.
    */
    public int searchJunction(Point current) {
      for (int i=0; i<juncCoords.size(); i++){
        Junction junc = juncCoords.get(i);
        if ((current.x == junc.x) && (current.y == junc.y)){
          return junc.arrived;
        }
      }
      return -1;
    }

    /**
    * This method empties the list, effectively resetting the robotData.
    */
    public void empty() {
      juncCoords.clear();
    }

}

class Junction
{
    public int x = 0;
    public int y = 0;
    public int arrived = 0;

    /**
    * This method defines a junction object that is used to store the heading that the robot
    * entered the maze in, and the xy coordinates of the junction.
    */
    public Junction(int X, int Y, int A) {
        x = X;
        y = Y;
        arrived = A;
    }
}
