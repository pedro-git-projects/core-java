package dev.nilptr.ch01.sec01;


import java.util.Scanner;

public class Exercises {


    // Write a program that reads an integer and prints it
    // in binary, octal, and hexadecimal.
    // Print the reciprocal as a hexadecimal floating-point number.
    private static void exercise1(String input) {
        try {
            final var dec = Integer.parseInt(input, 10);

            final var binary = Integer.toBinaryString(dec);
            System.out.printf("binary: %s\n", binary);

            final var octal = Integer.toOctalString(dec);
            System.out.printf("octal: %s\n", octal);

            final var hex = Integer.toHexString(dec);
            System.out.printf("hex: %s\n", hex);

            printRecAsHex(dec);

        } catch (NumberFormatException | ArithmeticException err) {
            System.out.printf("Error reading int: %s\n", err.getMessage());
        }
    }

    private static void printRecAsHex(int input) {
        if (input == 0) {
            throw new ArithmeticException("division by zero");
        }

        final double rec = (double) 1 / input;
        System.out.printf(Double.toHexString(rec));
    }

    // Write a program that reads an integer angle (which may be positive or negative)
    // and normalizes it to a value between 0 and 359 degrees.
    // Try it first with the % operator, then with floorMod.
    private static void exercise2(String input) {
        try {
            final int intInput = Integer.parseInt(input);
            final var normalized = normalizeAngle(intInput);
            System.out.printf("normalized angle: %d\n", normalized);
        } catch (NumberFormatException err) {
            System.out.printf("Error reading int: %s\n", err.getMessage());
        }
    }

    static final int FULL_CIRCLE_DEGREES = 360;

    private static int normalizeAngle(int theta) {
        return Math.floorMod(((theta % FULL_CIRCLE_DEGREES) + FULL_CIRCLE_DEGREES),
                FULL_CIRCLE_DEGREES);
    }

    //  Using only the conditional operator, write a program that reads
    //  three integers and prints the largest.
    //  Repeat with Math.max.
    private static void exercise3(String a, String b, String c) {
        try {
            int x = Integer.parseInt(a);
            int y = Integer.parseInt(b);
            int z = Integer.parseInt(c);

            int largest = 0;
            largest = x > y ? x : y;
            largest = Math.max(z, largest);
            System.out.println(largest);

        } catch (NumberFormatException err) {
            System.out.printf("Can't parse to int %s\n", err.getMessage());
        }
    }

    public static void main(String[] args) {
        System.out.println("Please insert an exercise number...");
        System.out.print("-> ");

        try (var scanner = new Scanner(System.in)) {
            String input = scanner.next();
            switch (input) {
                case "1" -> {
                    System.out.println("Please insert an integer");
                    input = scanner.next();
                    Exercises.exercise1(input);
                }
                case "2" -> {
                    System.out.println("Please insert an integer angle to be normalized");
                    input = scanner.next();
                    Exercises.exercise2(input);

                }
                case "3" -> {
                    System.out.println("Please the first int");
                    String a = scanner.next();
                    System.out.println("Please the second int");
                    String b = scanner.next();
                    System.out.println("Please the third int");
                    String c = scanner.next();
                    Exercises.exercise3(a, b, c);
                }
                default -> {
                    System.out.println("Unknown exercise");
                    System.exit(1);
                }
            }
        } catch (Exception e) {
            System.out.printf("Failed with %s\n", e.getMessage());
            System.exit(1);
        }
    }
}
