package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tracks whether the relevant hive AprilTag is currently visible.
 * With no IDs configured, any detected tag is accepted.  Team code can
 * restrict this to alliance-specific tag IDs with setRelevantTagIds().
 */
public class HiveAprilTagDetector {
    private final AprilTagProcessor processor;
    private final VisionPortal visionPortal;
    private final Set<Integer> relevantTagIds = new HashSet<>();
    private boolean hiveReady;

    public HiveAprilTagDetector(HardwareMap hardwareMap) {
        processor = new AprilTagProcessor.Builder().build();

        VisionPortal portal = null;
        try {
            if (hardwareMap.has(WebcamName.class, "Webcam 1")) {
                portal = new VisionPortal.Builder()
                        .setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"))
                        .addProcessor(processor)
                        .build();
            }
        } catch (RuntimeException ignored) {
            // A missing or unavailable camera must fail closed, not leave stale readiness.
        }
        visionPortal = portal;
    }

    public void setRelevantTagIds(int... ids) {
        relevantTagIds.clear();
        for (int id : ids) {
            relevantTagIds.add(id);
        }
        update();
    }

    public void update() {
        if (visionPortal == null) {
            hiveReady = false;
            return;
        }

        hiveReady = false;
        List<AprilTagDetection> detections = processor.getDetections();
        if (detections == null) {
            return;
        }

        for (AprilTagDetection detection : detections) {
            if (detection == null) {
                continue;
            }
            if (relevantTagIds.isEmpty() || relevantTagIds.contains(detection.id)) {
                hiveReady = true;
                return;
            }
        }
    }

    public boolean isHiveReady() {
        update();
        return hiveReady;
    }

    public void close() {
        if (visionPortal != null) {
            visionPortal.close();
        }
    }
}
