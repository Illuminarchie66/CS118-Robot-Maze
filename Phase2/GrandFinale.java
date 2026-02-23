/**
* My approach was inspired off of route B. The idea presented there followed the idea of a list being created that acts like a path for
* subsequent runs. However, I was to implement it a bit differently to get it to work. The first step was to design a rough idea of the logic.
* Here, I wanted to make a list that took the direction of the robot whenever it left a junction, and store that in the path list. If the robot
* reached a deadend, then the robot would remove the value at the top of the path list, as that path does not lead anywhere. The end goal of this
* is so that when the robot is executed on the second run, it will follow the previous path figured out, curring out unnecessary loops.
*
* To implement the base logic was fairly easy, however there was two cases that needed to be considered:
* 1. What happens at the start, and what should be done at the start space.
* 2. How do we ensure that the robot is facing the correct heading at all times.
* To solve the first issue, we add the global point object of start, which contains the starting coordinates of each maze. Then if it is the first move,
* we simply let it explore like normal, adding the direction to the path. Then if it returns to the start, we will have it be treated as a junction, regardless
* of the number of exits. This way if it backtracks away an entire route, it will not fail from nothing to pop from the path list.
*
* To solve the second problem it requires a bit more trickery. This is an issue due to the way my code removes wall possibilities early in the code. This is
* a problem if we suppose this case. Suppose a robot reaches a junction, explores one direction and then backtracks as it is a deadend. The robot arrives in
* the junction once more with a different heading than it had originally, so we cannot just add the direction on to the path list. However, I also cannot change the heading of the
* robot, as the program would need a rewrite from the beginning due to me removing walls early. So I was faced with two solutions. The first was that I could
* make an array of objects that contained a direction and a heading to enter the junction as, and continuously update. However, this solution uses much more
* space, and it has similar difficulties to before. So, my other solution was to use modular arithmetic to effectively calculate what direction each heading
* relates too. This was quite doable as it only required a (relatively) simple formula, that fixed this solution.
*
* The last bit to implement was what was to happen each run. In the first run it would explore like normal, adding and removing paths until the best one is
* found. In the second run it would first take the heading it started facing, and then proceed to face the direction it would at the start. This then would
* repeat as the robot traverses the maze in the correct order, doing regular corridor code, and popping off a direction at junctions. This route found then
* would repeat for all subsequent runs, until the maze is changed. This works in near all cases, however if the robot is reset before it reaches a target
* then the path list does not have enough items in it to function, but it still counts as a run. The only solution to this is to rework the way it determines
* if a run is complete. This would be done by comparing (x+1,y),(x-1,y),(x,y+1),(x,y-1) against the target location's coordinates. However, there were more
* pressing areas to focus on.
*
* The program currently worked really well for prim maze, however it performed poorly on a loopy maze for a few reasons. The main one being that there is
* multiple routes that the robot could explore, many paths that just are not ventured down, and so even removing rejected loops, the path may stem far away
* from the target, acting more randomly than desired. To find the absolute shortest path, my algorithm would need to be altered so that it performs an
* algorithm similar to Dijkstra's algorithm. This would have the robot explore the full maze in the first route, finding all nodes, and then using the
* algorithm to find the shortest path. This is of a similar vein to route A, and whilst it is optimal for the second run, it isn't great for the first.
* The first run will have to explore the whole maze, and so on large mazes, this will take time, and a lot of storage. Hence, what we want is a compromise
* between the two methods. The best way to do this, is to optimize our currently existing pathing algorithm. This can be done using heuristics. In coursework
* one, we made the robot prioritise certain directions to try to always head to the centre. If this is re-implmented, then we get a straight path toward
* the target in the first run, and it then would remove outlier routes and dead ends on the second path; perhaps not making the fastest route, but
* certainly a path that is relatively quite fast.
*
* Unfortunately, reimplementing the program does show the biggest flaw in the program, and that is that it is quite difficult to read, because of the
* weird modular arithmetic formulas. However, since I am short on time, and I have a method I know that works, not using it would be foolish. Now with the
* heuristic implemented, it will show that it will have a relatively short first run on both prims and loopy, and then the second run will remove any outlier
* routes, overall having a nice balance of a targeted short route, whilst not having an incredibly machine intensive first run.
*
* In conclusion, my robot can manage both loopy and Prims maze, is designed to aim toward the target to minimize time and maximize effeciency, and it
* fairs well against most, edge cases. I am sure there are some that I have not tested, and that may hurt the robot in specific cases, but in my testing
* and in my developmeent, I have been able to find those edge cases. Whilst the path generated by my code is not the shortest, as the size of the map scales
* to infinity, this shorter and less intensive program is more effecient.
*/

import uk.ac.warwick.dcs.maze.logic.IRobot;
import java.util.*;
import java.awt.Point;

public class GrandFinale
{
    private int pollRun=0;
    private int explorerMode=1;
    static private Point start;
    static private int startHeading;
    static private int junction=0;
    static private Deque<Integer> stack = new ArrayDeque<Integer>();
    static private ArrayList<Integer> path = new ArrayList<Integer>();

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
        path.clear();
        start = robot.getLocation();
        startHeading = robot.getHeading();
      }

      ArrayList<Integer> directions = new ArrayList<Integer>();
      for (int i=0; i < 4; i++){
        if (robot.look(IRobot.AHEAD + i) != IRobot.WALL){
          directions.add(IRobot.AHEAD + i);
        } else {
          walls++;
        }
      }

      if (robot.getRuns() == 0){
        direction = exploreController(robot, walls, directions);
      } else {
        direction = pathController(robot, walls, directions);
      }
      pollRun++;
      robot.face(direction);

    }

    /**
    * This method guides the robot on subsequent runs after its initial run; first setting the correct
    * heading on the initial run, and then proceeding to pop all of the subsequent values from
    * the path list, guiding the robot at each junction.
    * @param robot The instance of the robot.
    * @param walls The number of walls surrounding the robot.
    * @param directions The list of possible directions that the robot could travel.
    * @return The direction that the robot should travel.
    */
    private int pathController(IRobot robot, int walls, ArrayList<Integer> directions){
      if (pollRun == 0){
        robot.setHeading(startHeading);
        return(path.get(0));
      }

      switch (walls){
        case 2:
          return corridor(directions);
        default:
          junction++;
          return path.get(junction);
      }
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
        int direction = towardTargetController(robot, directions);
        path.add(direction);
        return (direction);
      }

      if (robot.getLocation().equals(start)){
        stack.push(startHeading);
        return junction(robot, directions);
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
    * If it encounters a junction that is not fully explored, it will add the heading to the stack.
    * Then it will remove all directions it has been before, and decides on and
    * randomly chooses what direction that the robot will go.
    * If the junction is fully explored it will treat the junction as a deadend, and backtrack.
    * @param robot The instance of the robot.
    * @param beenBefore The number of spaces around the robot it has been too before.
    * @param directions The list of possible directions that the robot could travel.
    * @return The direction that the robot should travel, randomly choosing from
    * all avaliable directions it has not been too before.
    */
    private int exploring(IRobot robot, int beenBefore, ArrayList<Integer> directions){
      if (beenBefore == directions.size()){
        return(deadend());
      } else {
        stack.push(robot.getHeading());
        directions = beenBeforeClear(robot, directions);
        int direction = towardTargetController(robot, directions);
        path.add(direction);
        return direction;
      }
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
        path.remove(path.size()-1);
        robot.setHeading(stack.pop());
        return IRobot.BEHIND;
      } else {
        int prevHeading = stack.pop();
        int currHeading = robot.getHeading();
        int temp = prevHeading - currHeading;
        stack.push(prevHeading);
        explorerMode = 1;
        directions = beenBeforeClear(robot, directions);
        int direction = towardTargetController(robot, directions);
        int temp2 = (direction - temp)%4 + IRobot.AHEAD;
        path.add(temp2);
        return (direction);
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
      path.remove(path.size()-1);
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
    * This method is used to have the robot always try and move toward the target location.
    * This only comes into play when in explorer mode and in edge cases such as dealing with the first move.
    * First it goes through the list of directions and converts them into relative headings by using a modular
    * arithmetic formula and a for loop.
    * For example if the robot was facing East, then the direction right would be doing South, so the formula
    * converts it to that.
    * Then it defines isNorth (which explains the relation between the current location and the target location vertically).
    * Then it defines isEast (which explains the relation between the current location and the target location horizontally).
    * Following this it randomly goes through the list of headings, and calculates its priorirty using the priority function.
    * If the priority is greater than the currently greatest priority heading, it is then swapped.
    * At the end, the greatest priority heading is chosen which is converted using a similar formula, which is then returned.
    * @param robot The instance of the robot.
    * @param directions The list of possible directions that the robot could travel.
    * @return The direction that will go toward the target.
    */
    private int towardTargetController(IRobot robot, ArrayList<Integer> directions){
      int heading = robot.getHeading();
      Point current = robot.getLocation();
      Point target = robot.getTargetLocation();
      ArrayList<Integer> headings = new ArrayList<Integer>();

      for (int i=0; i < directions.size(); i++){
        int temp = (directions.get(i)%1000 + heading%1000)%4 + IRobot.NORTH;
        headings.add(temp);
      }

      int isNorth = isTargetNorth(current, target);
      int isEast = isTargetEast(current, target);

      int chosen = randomChoose(headings);
      headings.remove(Integer.valueOf(chosen));
      int priority = priorityFunc(isNorth, isEast, chosen);
      while (headings.size() != 0){
        int temp = randomChoose(headings);
        headings.remove(Integer.valueOf(temp));
        if (priorityFunc(isNorth, isEast, temp) > priority){
          chosen = temp;
          priority = priorityFunc(isNorth, isEast, temp);
        }
      }
      int direction = (((chosen%1000) - (heading%1000) +4)%4) + IRobot.AHEAD;
      return direction;
    }

    /**
    * This method takes in several values and spits out another arbituary value of -1,0 or 1.
    * This uses a hashmap and returns the relative priority of a direction.
    @param isNorth The relation between the current location and the target location vertically.
    @param isEast The relation between the current location and the target location horizontally.
    @param direction The direction entered into the priority function.
    @return Gives an arbituary value of -1,0 or 1 that is the priority of a direction.
    */
    private int priorityFunc(int isNorth, int isEast, int direction){
      Map<Integer, Integer> reference = new HashMap<>();
      reference.put(IRobot.NORTH, isNorth);
      reference.put(IRobot.EAST, isEast);
      reference.put(IRobot.SOUTH, -1*isNorth);
      reference.put(IRobot.WEST, -1*isEast);

      return reference.get(direction);
    }

    /**
    * This method finds the relation between the current location and the target location vertically.
    * 1 -> robot is above the target.
    * 0 -> robot is in line with the target.
    * -1 -> robot is below the target.
    * @param current This is a Point object where the robot is.
    * @param target This is a Point object where the target is.
    * @return Gives a value of -1,0 or 1.
    */
    private byte isTargetNorth(Point current, Point target){
      if (current.y > target.y){
        return 1;
      }
      else if (current.y == target.y){
        return 0;
      }
      else{
        return -1;
      }
    }

    /**
    * This method finds the relation between the current location and the target location horizontally.
    * 1 -> robot is left of the target.
    * 0 -> robot is in line with the target.
    * -1 -> robot is right of the target.
    * @param current This is a Point object where the robot is.
    * @param target This is a Point object where the target is.
    * @return Gives a value of -1,0 or 1.
    */
    private byte isTargetEast(Point current, Point target){
      if (current.x < target.x){
        return 1;
      }
      else if (current.x == target.x){
        return 0;
      }
      else{
        return -1;
      }
    }

    /**
    * This method is called upon the robot reaching the target, and it resets the stack, pollRun and the junction counter.
    */
    public void reset(){
      stack.clear();
      pollRun = 0;
      junction = 0;
    }

}
