package com.habitbuilder.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "user_profiles")
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Display name is required")
    @Size(max = 60)
    @Column(nullable = false, length = 60)
    private String displayName;

    @NotBlank(message = "Focus goal is required")
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String focusGoal;

    @Column(nullable = false, length = 20)
    private String avatarColor = "#6366f1";

    public UserProfile() {}

    public UserProfile(String displayName, String focusGoal, String avatarColor) {
        this.displayName = displayName;
        this.focusGoal = focusGoal;
        this.avatarColor = avatarColor;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getFocusGoal() { return focusGoal; }
    public void setFocusGoal(String focusGoal) { this.focusGoal = focusGoal; }

    public String getAvatarColor() { return avatarColor; }
    public void setAvatarColor(String avatarColor) { this.avatarColor = avatarColor; }
}
