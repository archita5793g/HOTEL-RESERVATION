import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Connection;
import java.util.Scanner;
import java.sql.Statement;
import java.sql.ResultSet;


public class HotelReservationsSystem {
    private static final String url = "jdbc:mysql://localhost:3306/hotel_db";
    private static final String username = "root";
    private static final String password = "1234";

    public static void main(String[] args) throws ClassNotFoundException, SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }
        try {
            Connection connection = DriverManager.getConnection(url, username, password);
            while (true) {
                System.out.println();
                System.out.println("HOTEL MANAGEMENT SYSTEM");
                Scanner scanner = new Scanner(System.in);
                System.out.println("1. Reserve a room");
                System.out.println("2. View Reservations");
                System.out.println("3. Get Room Number");
                System.out.println("4. Update Reservations");
                System.out.println("5. Delete Reservations");
                System.out.println("0. Exit");
                System.out.println("Choose an Option: ");
                int choice = scanner.nextInt();
                switch (choice) {
                    case 1:
                        reserveRoom(connection, scanner);
                        break;
                    case 2:
                        viewReservations(connection);
                        break;
                    case 3:
                        getRoomNumber(connection, scanner);
                        break;
                    case 4:
                        updateReservation(connection, scanner);
                        break;
                    case 5:
                        deleteReservations(connection, scanner);
                        break;
                    case 0:
                        exit();
                        scanner.close();
                        return;
                    default:
                        System.out.println("Invalid choice.Try again.");
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private static void reserveRoom(Connection connection, Scanner scanner) {
        try {
            System.out.println("Enter Guest Name: ");
            String guestName = scanner.next();
            scanner.nextLine();
            System.out.println("Enter Room Number: ");
            int RoomNumber = scanner.nextInt();
            System.out.println("Enter Contact Number: ");
            String ContactNumber = scanner.next();
            String sql = "INSERT INTO reservations(guest_name, room_number, contact_number) " +
                    "VALUES ('" + guestName + "', " + RoomNumber + ", '" + ContactNumber + "')";
            try (Statement statement = connection.createStatement()) {
                int affectedRows = statement.executeUpdate(sql);

                if (affectedRows > 0) {
                    System.out.println("Reservation Successfull!");
                } else {
                    System.out.println("Reservation Failed!");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void viewReservations(Connection connection) throws SQLException {
        String sql = "SELECT reservation_id,guest_name,room_number,contact_number,reservation_date from reservations";
        try (Statement statement = connection.createStatement();
             ResultSet resultset = statement.executeQuery(sql)) {
            System.out.println("Current Reservations: ");
            System.out.println("+---------------+---------------+--------------+--------------------+------------------------+");
            System.out.println("|RESERVATION Id |     GUEST NAME|   ROOM NUMBER|    CONTACT NUMBER  |      RESERVATION DATE   |");
            System.out.println("+---------------+---------------+--------------+--------------------+-------------------------+");
            while (resultset.next()) {//it run when data is there
                int ReservationId = resultset.getInt("reservation_id");
                String guestname = resultset.getString("guest_name");
                int roomnumber = resultset.getInt("room_number");
                String contactnumber = resultset.getString("contact_number");
                String reservationDate = resultset.getTimestamp("reservation_date").toString();

                System.out.printf("| %-14d | %-15s | %-13d | %-20s | %-19s |\n",
                        ReservationId, guestname, roomnumber, contactnumber, reservationDate);
            }
            System.out.println("--------------------------------------------------------------------------------------------");
        }
    }

    public static void getRoomNumber(Connection connection, Scanner scanner) {
        try {
            System.out.println("Enter reservation Id: ");
            int reservationId = scanner.nextInt();
            System.out.println("Enter Guest Name: ");
            String GuestName = scanner.next();

            String sql = "SELECT room_number FROM reservations " +
                    "WHERE reservation_id = " + reservationId +
                    " AND guest_name = '" + GuestName + "'";

            try (Statement statement = connection.createStatement();
                 ResultSet resultset = statement.executeQuery(sql)) {
                if (resultset.next()) {
                    int roomNumber = resultset.getInt("room_number");
                    System.out.println("Room number for Reservation ID " + reservationId +
                            " and Guest '" + GuestName + "' is: " + roomNumber);
                } else {
                    System.out.println("Reservation not found for the given ID and guest name.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void updateReservation(Connection connection, Scanner scanner) {
        try {
            System.out.print("Enter Reservation ID to update: ");
            int reservationId = scanner.nextInt();
            scanner.nextLine(); // consume leftover newline

            // Check if reservation exists
            if (!reservationExists(connection, reservationId)) {
                System.out.println("Reservation not found for the given Id.");
                return;
            }

            System.out.print("Enter new Guest Name: ");
            String newGuestName = scanner.nextLine(); // read full line

            System.out.print("Enter new Room Number: ");
            int newRoomNumber = scanner.nextInt();
            scanner.nextLine(); // consume leftover newline

            System.out.print("Enter new Contact Number: ");
            String newContactNumber = scanner.nextLine(); // read full line

            String sql = "UPDATE reservations SET " +
                    "guest_name = '" + newGuestName + "', " +
                    "room_number = " + newRoomNumber + ", " +
                    "contact_number = '" + newContactNumber + "' " +
                    "WHERE reservation_id = " + reservationId;

            try (Statement statement = connection.createStatement()) {
                int affectedRows = statement.executeUpdate(sql);
                if (affectedRows > 0) {
                    System.out.println("Reservation updated successfully.");
                } else {
                    System.out.println("No reservation found with the given ID.");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static void deleteReservations(Connection connection,Scanner scanner){
        try{
            System.out.println("Enter reservation ID to delete: ");
            int reservationId=scanner.nextInt();
            if (!reservationExists(connection, reservationId)) {
                System.out.println("Reservation not found for the given Id.");
                return;
            }
            String sql="DELETE FROM reservations WHERE reservation_id= " + reservationId;
            try(Statement statement=connection.createStatement()){
                int affectedRows=statement.executeUpdate(sql);
                if(affectedRows>0) {
                    System.out.println("Reservations deleted successfully");
                }
                else{
                    System.out.println("Reservations deleted successfully");
                }
            }
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
    private static boolean reservationExists(Connection connection,int reservationId) {
        try {
            String sql = "SELECT reservation_id from reservations WHERE reservation_id= " + reservationId;
            try (Statement statement = connection.createStatement()) {
                ResultSet resultset = statement.executeQuery(sql);
                return resultset.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public static void exit() throws InterruptedException{
        System.out.println("Exit System");
        int i=5;
        while(i!=0){
            System.out.print(".");
            Thread.sleep(450);
            i--;
        }
        System.out.println();
        System.out.println("Thankyou for using Hotel Reservation System!!!");
    }
}

