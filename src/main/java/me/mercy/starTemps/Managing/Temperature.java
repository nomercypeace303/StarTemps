package me.mercy.starTemps.Managing;

public class Temperature {

    private int degrees;

    public Temperature() {
        this.degrees = 15;
    }

    public Temperature(int temp){
        this.degrees = temp;
    }

    public int get() {
        return degrees;
    }

    public void increase(int amount) {
        degrees += amount;
    }

    public void decrease(int amount) {
        degrees -= amount;
    }

    public void clamp(int min, int max) {
        if (degrees < min) degrees = min;
        if (degrees > max) degrees = max;
    }
}

