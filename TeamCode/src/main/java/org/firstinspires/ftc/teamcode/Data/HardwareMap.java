package org.firstinspires.ftc.teamcode.Data;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.hardware.camera.Camera;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.teamcode.SLS_Classes.DcMotorSLS;

public class HardwareMap {

    private HardwareMap() {
        /* This utility class should not be instantiated */
    }

    // FTC hardware map reference
    private static com.qualcomm.robotcore.hardware.HardwareMap hardwareMap;

    //Voltage Sensor
    public static VoltageSensor battery;

    // Drivetrain
    public static DcMotor leftFront;
    public static DcMotor rightFront;
    public static DcMotor leftBack;
    public static DcMotor rightBack;

    // Shooter
    public static DcMotorSLS shooterMotor;
    public static Servo fireServo;

    // Intake
    public static DcMotor intakeMotor;
    public static NormalizedColorSensor ballDetector;
    public static Servo flouwerScouper;

    //Vision
    public static WebcamName cam;

    /**
     * Initializes all robot hardware.
     */
    public static void Init(
            com.qualcomm.robotcore.hardware.HardwareMap map) {

        hardwareMap = map;

        // =========================
        // Voltage sensor
        // =========================

        battery =
                hardwareMap.voltageSensor.iterator().next();

        // =========================
        // DRIVETRAIN
        // =========================

        leftFront = hardwareMap.get(DcMotor.class, "left_front");
        rightFront = hardwareMap.get(DcMotor.class, "right_front");
        leftBack = hardwareMap.get(DcMotor.class, "left_back");
        rightBack = hardwareMap.get(DcMotor.class, "right_back");

        rightFront.setDirection(DcMotorSimple.Direction.REVERSE);
        rightBack.setDirection(DcMotorSimple.Direction.REVERSE);
        leftBack.setDirection(DcMotorSimple.Direction.REVERSE);

        // =========================
        // SHOOTER
        // =========================


        shooterMotor = new DcMotorSLS(
                hardwareMap.get(DcMotorEx.class, "Shooter")
        );

        fireServo = hardwareMap.get(Servo.class,"fire_Shooter");



        // =========================
        // INTAKE
        // =========================
        intakeMotor = hardwareMap.get(DcMotor.class, "IntakeMotor");
        ballDetector = hardwareMap.get(NormalizedColorSensor.class, "ballDetector");
        flouwerScouper = hardwareMap.get(Servo.class, "flouwerServo");

        // =========================
        // VISION
        // =========================

        cam = hardwareMap.get(WebcamName.class, "Webcam 1");
    }
}