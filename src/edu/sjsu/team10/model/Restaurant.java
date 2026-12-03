package edu.sjsu.team10.model;

public class Restaurant {

    private int restaurantId;
    private String restaurantName;
    // only filled in for the admin's restaurant list
    private String joinCode;
    private int chefCount;

    public Restaurant(int restaurantId, String restaurantName) {
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
    }

    public Restaurant(int restaurantId, String restaurantName, String joinCode, int chefCount) {
        this(restaurantId, restaurantName);
        this.joinCode = joinCode;
        this.chefCount = chefCount;
    }

    public int getRestaurantId() {
        return restaurantId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public String getJoinCode() {
        return joinCode;
    }

    public int getChefCount() {
        return chefCount;
    }
}
