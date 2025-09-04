package com.jobquest.Controller;

import com.jobquest.SessionManager;
import com.jobquest.User;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.collections.FXCollections;

public class ChallengesController {

    private User currentUser;

    @FXML
    public void initialize() {
        currentUser = SessionManager.getCurrentUser();

        if (currentUser != null) {
            loadChallenges();
        }
    }

    private void loadChallenges() {
        System.out.println("Challenges loaded for: " + currentUser.getUsername());
    }
}
