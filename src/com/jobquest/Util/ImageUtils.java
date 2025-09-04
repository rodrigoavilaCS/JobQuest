package com.jobquest.Util;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;

public class ImageUtils {

    public static void setupCircularProfileImage(ImageView imageView, String imagePath, double size) {
        // Load image safely
        if (imagePath != null && !imagePath.isEmpty()) {
            imageView.setImage(new Image(imagePath, false));
        }

        imageView.setFitWidth(size);
        imageView.setFitHeight(size);
        imageView.setPreserveRatio(false);
        imageView.setSmooth(true);
        imageView.setCache(true);

        // Clip to circle
        Circle clip = new Circle(size / 2, size / 2, size / 2);
        imageView.setClip(clip);
    }
}
