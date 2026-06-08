package org.firstinspires.ftc.teamcode.pedroPathing;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierCurve;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.CommandBuilder;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.PathChain;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import static com.pedropathing.ivy.Scheduler.*;
import static com.pedropathing.ivy.pedro.PedroCommands.*;
import static com.pedropathing.ivy.groups.Groups.*;

import android.util.SparseArray;

@Autonomous(name = "YoYoAuto", group = "Examples")
public class YoYoAuto extends LinearOpMode{

    private DcMotor Intake = null;

    private Follower follower;
   private final Pose startPosition = new Pose(70,10,Math.toRadians(90));
    private final Pose secondPoint = new Pose(71,27,Math.toRadians(180));

    private final Pose thirdPoint = new Pose (22,35,Math.toRadians(-90));

    private final Pose fourthPoint = new Pose (59,81);


    private PathChain yoyofirst,yoyosecond,yoyothird;

 //   public CommandBuilder runIntake() {
 //       return Commands.instant(() ->{
 //           if(Intake.getPower() != 0)
  //              Intake.setPower(1.0);
 //           else
 //               Intake.setPower(0);
 //       });
 //   }

    public CommandBuilder reverseDirection() {
        return Commands.instant(() -> Intake.setPower(-1.0));
    }

    public CommandBuilder runIntake() {
        return Commands.instant(() -> Intake.setPower(1.0));
    }
    public void buildPaths(){
        yoyofirst = follower.pathBuilder().addPath(new BezierLine(startPosition,secondPoint))
                .setLinearHeadingInterpolation(startPosition.getHeading(),secondPoint.getHeading())
                .build()
        ;
        yoyosecond = follower.pathBuilder().addPath(new BezierLine(secondPoint,thirdPoint))
                .setLinearHeadingInterpolation(secondPoint.getHeading(),thirdPoint.getHeading())
                .build()
        ;
        yoyothird = follower.pathBuilder().addPath(new BezierCurve(thirdPoint,new Pose(21,85),fourthPoint))
                .setConstantHeadingInterpolation(Math.toRadians(0))
                .build()
        ;



    }


    public Command autoRoutine(){

        return sequential(
                parallel(
                    follow(follower, yoyofirst),
                        runIntake()
                ),
                parallel(
                        follow(follower, yoyosecond,true),
                        runIntake()
                 ),
                parallel(
                        follow(follower, yoyothird,true),
                        reverseDirection()

                )



        );

    }

    public Command secondRpoutine(){

        return sequential(





        );

    }

    @Override
    public void runOpMode() {


        //These will run when the OpMode is initiated
        Scheduler.reset();

        Intake = hardwareMap.get(DcMotor.class, "Intake");
        Intake.setDirection(DcMotorSimple.Direction.REVERSE);

        follower = Constants.createFollower(hardwareMap);
        buildPaths();
        follower.setStartingPose(startPosition);
        waitForStart();
        //We schedule all our commands when we start the OpMode


        schedule(autoRoutine());


       // schedule(autoRoutine());
        while (opModeIsActive()) {
            //Update the follower and execute the scheduler every loop
            follower.update();
            Scheduler.execute();
            // Feedback to Driver Hub for debugging
            telemetry.addData("x", follower.getPose().getX());
            telemetry.addData("y", follower.getPose().getY());
            telemetry.addData("heading", follower.getPose().getHeading());
            telemetry.update();
        }


    }

}
