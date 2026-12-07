package ui;

import domain.User;
import domain.UserCriteria;
import service.FriendshipService;
import service.UserService;
import util.Page;

import java.util.Comparator;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;
import java.util.function.IntFunction;
import java.util.function.Predicate;

/**
 * Console-based User Interface for the Social Network application.
 * Handles user input, interacts with the underlying services, and displays output.
 */
public class ConsoleUI {
    private final UserService userService;
    private final FriendshipService friendshipService;
    private final Scanner scanner;

    /**
     * Constructs a new ConsoleUI with the required services.
     *
     * @param userService       the service for managing User entities
     * @param friendshipService the service for managing Friendship entities
     */
    public ConsoleUI(UserService userService, FriendshipService friendshipService) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Starts the main UI loop, displaying the menu and processing user commands.
     * Keeps running until the user chooses to exit.
     */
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
                    case 11 -> uiFilterFirstname();
                    case 12 -> uiPrintUsersPaginated();
                    case 13 -> uiPrintUserFriendsPaginated();
                    case 0 -> {
                        System.out.println("Exit...");
                        running = false;
                    }
                    default -> System.out.println("Invalid option!");
                }
            } catch (InputMismatchException e) {
                System.out.println("Error: Type an integer!");
                scanner.nextLine();
            } catch (service.ServiceException se) {
                System.out.println("Error:  " + se.getMessage());
            } catch (IllegalArgumentException iae) {
                System.out.println("Internal Error (Invalid Argument): " + iae.getMessage());
            }
        }
    }

    /**
     * Displays the available menu options to the console.
     */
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
        System.out.println("11. Users filtered by last name");
        System.out.println("12. Print users (paginated)");
        System.out.println("13. Print user's friends (paginated)");
        System.out.println("0. Exit");
    }

    /**
     * Prompts the user for details and adds a new user to the network.
     */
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

    /**
     * Prompts the user for a username and removes the corresponding user from the network.
     */
    private void uiRemoveUser() {
        System.out.print("Username: ");
        String username = scanner.nextLine();

        User deletedUser = userService.removeUser(username);
        System.out.println("User " + deletedUser.getFirstname() + " deleted successfully!");
    }

    /**
     * Retrieves and prints all users currently registered in the network.
     */
    private void uiPrintUsers() {
        System.out.println("\n--- Users ---");
        userService.getAllUsers().forEach(System.out::println);
    }

    /**
     * Prompts for two usernames and creates a friendship between them.
     */
    private void uiAddFriendship() {
        System.out.print("First username: ");
        String username1 = scanner.nextLine().trim();
        System.out.print("Second username: ");
        String username2 = scanner.nextLine().trim();

        friendshipService.addFriendship(username1, username2);
        System.out.println("Friendship added successfully!");
    }

    /**
     * Prompts for two usernames and removes their existing friendship.
     */
    private void uiRemoveFriendship() {
        System.out.print("First username: ");
        String username1 = scanner.nextLine();
        System.out.print("Second username: ");
        String username2 = scanner.nextLine();

        friendshipService.removeFriendship(username1, username2);
        System.out.println("Friendship removed successfully!");
    }

    /**
     * Retrieves and prints all existing friendships in the network.
     */
    private void uiPrintFriendships() {
        System.out.println("\n--- Friendships ---");
        friendshipService.getAllFriendships().forEach(System.out::println);
    }

    /**
     * Calculates and prints the total number of connected communities (components).
     */
    private void uiPrintNumberOfCommunities() {
        int nr = userService.getNumberOfGroups();
        System.out.println("Number of communities: " + nr);
    }

    /**
     * Identifies and prints the members of the most active community.
     */
    private void uiPrintMostActiveCommunity() {
        System.out.println("Users from the most active community: ");
        System.out.println(userService.getMostActiveGroup());
    }

    /**
     * Retrieves and prints all users sorted primarily by username, then by first name.
     */
    private void uiPrintSortedUsers() {
        System.out.println("Users sorted by username: ");
        userService.getAllUsersSorted(Comparator.comparing(User::getUsername)
                .thenComparing(User::getFirstname))
                .forEach(System.out::println);
    }

    /**
     * Retrieves and prints a list of users who currently have no friends.
     */
    private void uiLonelyUsers() {
        System.out.println("Lonely users: ");
        userService.getLonelyUsers().forEach(System.out::println);
    }

    /**
     * Prompts for a name and prints all users matching that filtering criteria.
     */
    private void uiFilterFirstname() {
        System.out.print("First name: ");
        String lastname = scanner.nextLine();
        Predicate<User> Name = UserCriteria.byFirstName(lastname);
        List<User> matchingUsers = userService.filterUser(Name);
        matchingUsers.forEach(System.out::println);
        System.out.println();
    }

    /**
     * Displays all registered users using pagination with forward/backward navigation.
     */
    private void uiPrintUsersPaginated() {
        navigatePages("Users", userService.getPageSize(), userService::getUsersOnPage);
    }

    /**
     * Prompts for a username and displays that user's friends using pagination.
     */
    private void uiPrintUserFriendsPaginated() {
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        navigatePages("Friends of " + username, friendshipService.getPageSize(),
                pageNumber -> friendshipService.getFriendsOnPage(username, pageNumber));
    }

    /**
     * Generic interactive pagination loop supporting next, previous, and exit commands.
     * Displays "Page x of y" and handles empty result sets gracefully.
     *
     * @param title       the header title to display above each page
     * @param pageSize    the number of elements per page (used to compute total page count)
     * @param pageFetcher a function that retrieves a {@link Page} for a given zero-based page number
     * @param <T>         the type of elements displayed on the page
     */
    private <T> void navigatePages(String title, int pageSize, IntFunction<Page<T>> pageFetcher) {
        int currentPage = 0;

        while (true) {
            Page<T> page = pageFetcher.apply(currentPage);
            int totalElements = page.getTotalNumberOfElements();
            int totalPages = (int) Math.ceil((double) totalElements / pageSize);

            System.out.println("\n--- " + title + " ---");
            if (totalElements == 0) {
                System.out.println("No elements found.");
                return;
            }

            System.out.println("Page " + (currentPage + 1) + " of " + totalPages + " (Total: " + totalElements + ")");
            page.getElementsOnPage().forEach(System.out::println);

            System.out.println("\n[n] Next | [p] Previous | [x] Exit pagination");
            System.out.print("Command: ");
            String nav = scanner.nextLine().trim().toLowerCase();

            switch (nav) {
                case "n" -> {
                    if (currentPage + 1 < totalPages) {
                        currentPage++;
                    } else {
                        System.out.println("You are already on the last page!");
                    }
                }
                case "p" -> {
                    if (currentPage > 0) {
                        currentPage--;
                    } else {
                        System.out.println("You are already on the first page!");
                    }
                }
                case "x" -> {
                    return;
                }
                default -> System.out.println("Invalid command! Use 'n', 'p', or 'x'.");
            }
        }
    }
}
