package main;

import java.nio.file.Path;

import ui.ConsoleUI;

public class Main {
    public static void main(String args[]){
        try {
            new ConsoleUI(Path.of("games")).start();
        } catch (RuntimeException e) {
            System.out.println("Ocorreu um erro inesperado. O programa será encerrado.");
        }
    }
}