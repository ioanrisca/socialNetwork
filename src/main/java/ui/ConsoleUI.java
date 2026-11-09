package ui;

import domain.User;
import service.FriendshipService;
import service.UserService;

import java.util.Comparator;
import java.util.InputMismatchException;
import java.util.Scanner;

public class ConsoleUI {
    private final UserService userService;
    private final FriendshipService friendshipService;
    private final Scanner scanner;

    public ConsoleUI(UserService userService, FriendshipService friendshipService) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.scanner = new Scanner(System.in);;
    }


    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Options: ");
            try {
                int cmd = scanner.nextInt();
                scanner.nextLine();

                switch (cmd) {
                    case 1 -> uiAddUser();
                    case 2 -> uiRemoveUser();
                    case 3 -> uiPrintUsers();
                    case 4 -> uiAddFriendship();
                    case 5 -> uiRemoveFriendship();
                    case 6 -> uiPrintFriendships();
                    case 7 -> uiPrintNumberOfCommunities();
                    case 8 -> uiPrintMostActiveCommunity();
                    case 9 -> uiPrintSortedUsers();
                    case 10 -> uiLonelyUsers();
                    case 0 -> {
                        System.out.println("Exit...");
                        running = false;
                    }
                    default -> System.out.println("Invalid option!");
                }
            } catch (InputMismatchException e) {
                System.out.println("Error: Type an integer!");
                scanner.nextLine();
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("\n--- Social Network Menu ---");
        System.out.println("1. Add user");
        System.out.println("2. Delete user");
        System.out.println("3. Print users");
        System.out.println("4. Add friendship");
        System.out.println("5. Delete friendship");
        System.out.println("6. Print friendships");
        System.out.println("7. Number of communities");
        System.out.println("8. Most active community");
        System.out.println("9. Sorted users(by username)");
        System.out.println("10. Users with no friends");
        System.out.println("0. Exit");
    }

    private void uiAddUser() {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("First Name: ");
        String firstName = scanner.nextLine();
        System.out.print("Last Name: ");
        String lastName = scanner.nextLine();

        userService.addUser(username, firstName, lastName);
        System.out.println("User added successfully!");
    }

    private void uiRemoveUser() {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        scanner.nextLine();

        User deletedUser = userService.removeUser(username);
        System.out.println("User " + deletedUser.getFirstname() + " deleted successfully!");
    }

    private void uiPrintUsers() {
        System.out.println("\n--- Users ---");
        userService.getAllUsers().forEach(System.out::println);
    }

    private void uiAddFriendship() {
        System.out.print("First username: ");
        String username1 = scanner.nextLine().trim();
        System.out.print("Second username: ");
        String username2 = scanner.nextLine().trim();

        friendshipService.addFriendship(username1, username2);
        System.out.println("Friendship added successfully!");
    }

    private void uiRemoveFriendship() {
        System.out.print("First username: ");
        String username1 = scanner.nextLine();
        System.out.print("Second username: ");
        String username2 = scanner.nextLine();

        friendshipService.removeFriendship(username1, username2);
        System.out.println("Friendship removed successfully!");
    }

    private void uiPrintFriendships() {
        System.out.println("\n--- Friendships ---");
        friendshipService.getAllFriendships().forEach(System.out::println);
    }

    private void uiPrintNumberOfCommunities() {
        int nr = userService.getNumberOfGroups();
        System.out.println("Number of communities: " + nr);
    }

    private void uiPrintMostActiveCommunity() {
        System.out.println("Users from the most active community: ");
        System.out.println(userService.getMostActiveGroup());
    }

    private void uiPrintSortedUsers() {
        System.out.println("Users sorted by username: ");
        userService.getAllUsersSorted(Comparator.comparing(User::getUsername)
                .thenComparing(User::getFirstname))
                .forEach(System.out::println);
    }

    private void uiLonelyUsers() {
        System.out.println("Lonely users: ");
        userService.getLonelyUsers().forEach(System.out::println);
    }
}
