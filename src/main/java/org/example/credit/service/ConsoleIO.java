
package org.example.credit.service;

import java.util.Scanner;

public class ConsoleIO {
    private final Scanner sc = new Scanner(System.in);
    public String readLine() { return sc.nextLine(); }
    public int readInt() {
        while (!sc.hasNextInt()) sc.next();
        return sc.nextInt();
    }
}
