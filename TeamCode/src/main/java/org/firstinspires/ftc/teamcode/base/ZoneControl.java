package org.firstinspires.ftc.teamcode.base;

import static org.firstinspires.ftc.teamcode.commands.TurretDynamicVelocityCommand.cellPoseAudienceLeft;
import static org.firstinspires.ftc.teamcode.commands.TurretDynamicVelocityCommand.cellPoseAudienceRight;
import static org.firstinspires.ftc.teamcode.commands.TurretDynamicVelocityCommand.cellPoseScoringLeft;
import static org.firstinspires.ftc.teamcode.commands.TurretDynamicVelocityCommand.cellPoseScoringRight;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.skeletonarmy.marrow.zones.Point;
import com.skeletonarmy.marrow.zones.PolygonZone;

public class ZoneControl {

    public enum Cell{
        REDAUDIENCELEFT,
        REDAUDIENCERIGHT,
        REDSCORINGLEFT,
        REDSCORINGRIGHT,
        NOZONE
    }

    public enum CellPosition{
        REDAUDIENCE(new Pose(64, 60)),
        REDSCORING(new Pose(64, 85)),
        BLUEAUDIENCE(new Pose(83.5, 60)),
        BLUESCORING(new Pose(83.5, 85)),
        SCORINGLEFT(new Pose(60, 70)),
        SCORINGRIGHT(new Pose(60, 70)),
        AUDIENCELEFT(new Pose(60, 72)),
        AUDIENCERIGHT(new Pose(60, 72));

        public final Pose pose;
        CellPosition(Pose m_pose) {
            this.pose = m_pose;
        }
    }

    PolygonZone scoringSideLeft = new PolygonZone(
            new Point(0, 150),
            new Point(48, 150),
            new Point(48, 72),
            new Point(0, 72)
    );

    PolygonZone scoringSideRight = new PolygonZone(
            new Point(48, 150),
            new Point(72, 150),
            new Point(72, 72),
            new Point(48, 72)
    );

    PolygonZone audienceSideLeft = new PolygonZone(
            new Point(0, 0),
            new Point(0, 72),
            new Point(48, 72),
            new Point(48, 0)
    );

    PolygonZone audienceSideRight = new PolygonZone(
            new Point(48, 0),
            new Point(48, 72),
            new Point(72, 72),
            new Point(72, 0)
    );

    PolygonZone robotZone;
    Follower follower;

    public ZoneControl(PolygonZone m_robotZone, Follower m_follower){
        robotZone = m_robotZone;
        follower = m_follower;
    }

    public Cell getCell(){
        if(robotZone.isFullyInside(audienceSideLeft)){
            return Cell.REDAUDIENCELEFT;
        }
        else if(robotZone.isFullyInside(audienceSideRight)){
            return Cell.REDAUDIENCERIGHT;
        }
        else if(robotZone.isFullyInside(scoringSideLeft)){
            return Cell.REDSCORINGLEFT;
        }
        else if(robotZone.isFullyInside(scoringSideRight)){
            return Cell.REDSCORINGRIGHT;
        }
        return Cell.NOZONE;
    }

    public Pose getCellPose(){
        if(getCell() == ZoneControl.Cell.REDAUDIENCELEFT){
            return cellPoseAudienceLeft;
        }
        else if(getCell() == ZoneControl.Cell.REDAUDIENCERIGHT){
            return cellPoseAudienceRight;
        }
        else if(getCell() == ZoneControl.Cell.REDSCORINGLEFT){
            return cellPoseScoringLeft;
        }
        else{
            return cellPoseScoringRight;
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