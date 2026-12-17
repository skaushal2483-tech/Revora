package revora.ui;

import java.util.Scanner;

public class AboutUs {

        private Scanner scanner;

        public AboutUs(Scanner scanner) {
                this.scanner = scanner;
        }

        public void displayAboutUs() {

                System.out.println();
                System.out.println("============================================================");
                System.out.println("                         ABOUT US");
                System.out.println("============================================================");

                // ABOUT REVORA
                System.out.println("\n   ABOUT REVORA");
                System.out.println("   --------------------------------------------------------");

                System.out.println(
                                "   REVORA is a Smart Vehicle Maintenance and Service");
                System.out.println(
                                "   Management System designed to simplify and organize");
                System.out.println(
                                "   vehicle maintenance activities. It provides a");
                System.out.println(
                                "   centralized platform connecting vehicle owners and");
                System.out.println(
                                "   mechanics while helping users manage service requests,");
                System.out.println(
                                "   vehicle records, mileage and fuel information.");

                // OUR MISSION
                System.out.println("\n\n   OUR MISSION");
                System.out.println("   --------------------------------------------------------");

                System.out.println(
                                "   Our mission is to make vehicle maintenance more");
                System.out.println(
                                "   organized, accessible and efficient by simplifying");
                System.out.println(
                                "   the interaction between vehicle owners and mechanics.");
                System.out.println(
                                "   We aim to provide a convenient way to manage vehicle");
                System.out.println(
                                "   information and keep track of essential maintenance");

                // WHAT WE OFFER
                System.out.println("\n\n   WHAT WE OFFER");
                System.out.println("   --------------------------------------------------------");

                System.out.println("   * Vehicle Management");
                System.out.println("   * Service Request Management");
                System.out.println("   * Mechanic Management");
                System.out.println("   * Service Status Tracking");
                System.out.println("   * Service History");
                System.out.println("   * Mileage and Odometer Tracking");
                System.out.println("   * Fuel Records and Expense Tracking");
                System.out.println("   * Owner and Mechanic Dashboards");

                // WHY REVORA
                System.out.println("\n\n   WHY REVORA?");
                System.out.println("   --------------------------------------------------------");

                System.out.println(
                                "   REVORA brings important vehicle maintenance");
                System.out.println(
                                "   activities together in one place. By organizing");
                System.out.println(
                                "   vehicle records, service requests and maintenance");
                System.out.println(
                                "   history, it helps users keep track of their vehicles");
                System.out.println(
                                "   and manage their service requirements more easily.");

                // MINDS BEHIND REVORA
                System.out.println("\n\n   MINDS BEHIND REVORA");
                System.out.println("   --------------------------------------------------------");

                System.out.println("\n   KAUSHAL SHARMA");
                System.out.println(
                                "   Kaushal Sharma is a CSE AI & ML student at");
                System.out.println(
                                "   Chitkara University, Punjab, with an interest in");
                System.out.println(
                                "   technology, software development and problem-solving.");
                System.out.println(
                                "   He enjoys exploring new technologies and developing");
                System.out.println(
                                "   practical solutions through programming.");

                System.out.println("\n   ARSHDEEP SINGH");
                System.out.println(
                                "   Arshdeep Singh is a CSE AI & ML student at Chitkara");
                System.out.println(
                                "   University, Punjab. He builds practical software using");
                System.out.println(
                                "   Java, C, Python, SQL and web technologies, focusing on");
                System.out.println(
                                "   clean and functional code. Outside academics, he enjoys");
                System.out.println(
                                "   fitness, gaming, movies and music.");

                System.out.println("\n   ANURAG GOEL");
                System.out.println(
                                "   Anurag Goel is a CSE AI & ML student at Chitkara");
                System.out.println(
                                "   University, Punjab. He builds practical software using");
                System.out.println(
                                "   Java, C, Python, SQL and web technologies, focusing on");
                System.out.println(
                                "   clean and functional code. Outside academics, he enjoys");
                System.out.println(
                                "   fitness, gaming, movies and music.");

                System.out.println();
                System.out.println("============================================================");

                System.out.print("\n   Press ENTER to return to the welcome page...");
                scanner.nextLine();
        }
}