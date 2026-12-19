
package org.firstinspires.ftc.teamcode.SLS_Classes;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;

import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;

import java.util.ArrayList;
import java.util.List;

public class AprilTagVisionSLS {

    private final AprilTagProcessor aprilTag;
    private final VisionPortal visionPortal;

    /**
     * Initialize AprilTag vision.
     *
     * @param cam The WebcamName object the vision should use.
     */
    public AprilTagVisionSLS(WebcamName cam) {

        // Initialize AprilTag processor
        aprilTag = new AprilTagProcessor.Builder()
                .build();

        // Initialize camera and VisionPortal
        visionPortal = new VisionPortal.Builder()
                .setCamera(cam)
                .addProcessor(aprilTag)
                .build();
    }

    // Get all currently detected AprilTags and clusters
    public List<AprilTagDetection> getDetections() {
        return aprilTag.getDetections();
    }

    // Get only individual AprilTag detections
    public List<AprilTagSingleDetection> getSingleTagDetections() {

        List<AprilTagSingleDetection> singleDetections =
                new ArrayList<>();

        for (AprilTagDetection detection : getDetections()) {

            if (detection instanceof AprilTagSingleDetection) {

                singleDetections.add(
                        (AprilTagSingleDetection) detection
                );
            }
        }

        return singleDetections;
    }

    // Get a specific AprilTag by ID
    public AprilTagSingleDetection getTag(int id) {

        for (AprilTagSingleDetection detection : getSingleTagDetections()) {

            if (detection.id == id) {
                return detection;
            }
        }

        return null;
    }

    // Check whether a specific tag is visible
    public boolean isTagVisible(int id) {
        return getTag(id) != null;
    }

    // Check whether any AprilTags or clusters are visible
    public boolean hasDetections() {
        return !getDetections().isEmpty();
    }

    // Get the total number of detections, including clusters
    public int getDetectionCount() {
        return getDetections().size();
    }

    // Get the number of individually detected AprilTags
    public int getSingleTagCount() {
        return getSingleTagDetections().size();
    }

    // Check whether any clusters are detected
    public boolean hasClusters() {

        for (AprilTagDetection detection : getDetections()) {

            if (detection instanceof AprilTagClusterDetection) {
                return true;
            }
        }

        return false;
    }

    // Stop camera and release resources
    public void close() {
        visionPortal.close();
    }

    // Access underlying vision components if needed
    public AprilTagProcessor getProcessor() {
        return aprilTag;
    }

    public VisionPortal getVisionPortal() {
        return visionPortal;
    }
}
