package Facade;

public class DVDPlayer {
    public void on() {
        System.out.println("DVD Player is ON.");
    }
    public void play(String movie) {
        System.out.println("DVD Player is playing: \"" + movie + "\".");
    }
    public void stop() {
        System.out.println("DVD Player stopped.");
    }
    public void off() {
        System.out.println("DVD Player is OFF.");
    }
}
