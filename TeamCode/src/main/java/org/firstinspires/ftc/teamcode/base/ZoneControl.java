package org.firstinspires.ftc.teamcode.base;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.skeletonarmy.marrow.zones.Point;
import com.skeletonarmy.marrow.zones.PolygonZone;

public class ZoneControl {

    public enum Cell{
        AUDIENCE,
        SCORING,
        NOZONE
    }
    public enum CellPosition{
        SCORING(new Pose(56.5, 84.5)),
      //  SCORINGRIGHT(new Pose(60, 70)),
        AUDIENCE(new Pose(56.5, 55));;;
     //   AUDIENCERIGHT(new Pose(60, 72));
//
        public final Pose pose;
        CellPosition(Pose m_pose) {
            this.pose = m_pose;
        }
    }

    PolygonZone scoringSide = new PolygonZone(
            new Point(-20, 164),
            new Point(164, 164),
            new Point(164, 71),
            new Point(-20, 71)
    );

   /* PolygonZone scoringSideRight = new PolygonZone(
            new Point(48, 150),
            new Point(72, 150),
            new Point(72, 72),
            new Point(48, 72)
    ); */

    PolygonZone audienceSide = new PolygonZone(
            new Point(-20, -20),
            new Point(-20, 71),
            new Point(164, 71),
            new Point(164, -20)
    );

    /*PolygonZone audienceSideRight = new PolygonZone(
            new Point(48, 0),
            new Point(48, 72),
            new Point(72, 72),
            new Point(72, 0)
    );
*/
    PolygonZone robotZone;
    Follower follower;

    public ZoneControl(PolygonZone m_robotZone, Follower m_follower){
        robotZone = m_robotZone;
        follower = m_follower;
    }

    public Cell getCell(){
        if(robotZone.isFullyInside(audienceSide)){
            return Cell.AUDIENCE;
        }
        else if(robotZone.isFullyInside(scoringSide)){
            return Cell.SCORING;
        }
        return Cell.NOZONE;
    }

    public Pose getCellPose(){
        if(getCell() == ZoneControl.Cell.AUDIENCE){
            return CellPosition.AUDIENCE.pose;
        }
        else {
            return CellPosition.SCORING.pose;
        }
    }
    public void updateRobotZone(){
        robotZone.setPosition(follower.pose().x(), follower.pose().y());
        robotZone.setRotation(follower.pose().heading());
    }

    public Pose getPosePosition(){
        return new Pose(0, 0, 0);
    }
}