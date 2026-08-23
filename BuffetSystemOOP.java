import java.util.Scanner;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;


// INTERFACE (ABSTRACTION)
interface Reportable {
    void generateDailyRevenueReport();
}
// ABSTRACT CLASS (ABSTRACTION + ENCAPSULATION)
abstract class Person {
    private String firstName;
    private String lastName;
    private String contactNo;

    public Person(String firstName, String lastName, String contactNo) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.contactNo = contactNo;
    }

    public String getFirstName()  { return firstName; }
    public String getLastName()   { return lastName; }
    public String getContactNo()  { return contactNo; }

    public abstract String getDetails();
}

// CUSTOMER (INHERITANCE + POLYMORPHISM)
class Customer extends Person {
    private String middleName;
    private String suffix;
    private String email;

    public Customer(String firstName, String lastName, String contactNo,
                     String middleName, String suffix, String email) {
        super(firstName, lastName, contactNo);
        this.middleName = middleName;
        this.suffix     = suffix;
        this.email      = email;
    }

    public String getMiddleName() { return middleName; }
    public String getSuffix()     { return suffix; }
    public String getEmail()      { return email; }

    @Override
    public String getDetails() {
        return getFirstName() + " " + getLastName() + " (" + getContactNo() + ")";
    }
}

// RESERVATION (ENCAPSULATION)
class Reservation {
    private int bookingRefNo;
    private Customer customer;
    private int pax;
    private String status;
    private LocalDate date;
    private LocalTime time;
    private String customerNote;
    private int branchId;
    private String packageId;
    private Integer discountId; // nullable
    private String promoId;     // nullable

    public Reservation(int bookingRefNo, Customer customer, int pax, String status,
                        LocalDate date, LocalTime time, String customerNote,
                        int branchId, String packageId, Integer discountId, String promoId) {
        this.bookingRefNo = bookingRefNo;
        this.customer     = customer;
        this.pax          = pax;
        this.status       = status;
        this.date         = date;
        this.time         = time;
        this.customerNote = customerNote;
        this.branchId     = branchId;
        this.packageId    = packageId;
        this.discountId   = discountId;
        this.promoId      = promoId;
    }

    public int getBookingRefNo()      { return bookingRefNo; }
    public Customer getCustomer()     { return customer; }
    public int getPax()               { return pax; }
    public void setPax(int pax)       { this.pax = pax; }
    public String getStatus()         { return status; }
    public void setStatus(String s)   { this.status = s; }
    public LocalDate getDate()        { return date; }
    public LocalTime getTime()        { return time; }
    public String getCustomerNote()   { return customerNote; }
    public int getBranchId()          { return branchId; }
    public String getPackageId()      { return packageId; }
    public Integer getDiscountId()    { return discountId; }
    public String getPromoId()        { return promoId; }

    @Override
    public String toString() {
        return String.format("| %-14s | %-60s | %-4d | %-10s | %-10s | %-8s |",
                bookingRefNo, customer.getDetails(), pax, status, date, time);
    }
}

// DATABASE MANAGER (JDBC LOGIC)
class DatabaseManager implements Reportable {

    // ---- SQL CONNECTION CONFIG ----
    // Update dbUser / dbPass to match your local MySQL setup.
    private static final String URL    = "jdbc:mysql://127.0.0.1:3306/buffetdatabase";
    private static final String DBUSER = "antxnio";
    private static final String DBPASS = "BLST_3690@13";

    private Connection conn;

public DatabaseManager() {
        try {
            // 1. Force the modern MySQL 9.x driver to load
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // 2. Connect to your database instance
            conn = DriverManager.getConnection(URL, DBUSER, DBPASS);
            
        } catch (ClassNotFoundException e) {
            // THIS CATCH BLOCK FIXES THE COMPILER ERROR!
            System.out.println("  [!] MySQL Driver missing from Classpath: " + e.getMessage());
            System.exit(1);
            
        } catch (SQLException e) {
            System.out.println("  [!] Could not connect to database: " + e.getMessage());
            System.out.println("  [!] Check that MySQL is running and the URL/user/password are correct.");
            System.exit(1);
        }
    }

    public boolean loginAdmin(String username, String password) {
        String sql = "SELECT * FROM system_user WHERE Username = ? AND Password = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // true if a matching row was found
            }
        } catch (SQLException e) {
            System.out.println("  [!] Login error: " + e.getMessage());
            return false;
        }
    }

    // Looks up the highest existing Booking_Reference_No and returns the next one.
    // Returns 1 if the table is empty.
    public int generateNextRefNo() {
        String sql = "SELECT MAX(Booking_Reference_No) AS max_ref FROM reservation";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int maxRef = rs.getInt("max_ref"); // returns 0 if table is empty / all NULL
                return maxRef + 1;
            }
            return 1;
        } catch (SQLException e) {
            System.out.println("  [!] Could not generate reference number: " + e.getMessage());
            return -1;
        }
    }

    public void addReservation(Reservation res) {
        String sql = "INSERT INTO reservation "
            + "(Booking_Reference_No, Date, Time, Pax, Customer_Note, Status, "
            + "Last_Name, First_Name, Middle_Name, Suffix, Email, Contact_No, "
            + "Branch_ID, Package_ID, Discount_ID, Promo_ID) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, res.getBookingRefNo());
            ps.setObject(2, res.getDate());
            ps.setObject(3, res.getTime());
            ps.setInt(4, res.getPax());
            ps.setString(5, res.getCustomerNote());
            ps.setString(6, res.getStatus());
            ps.setString(7, res.getCustomer().getLastName());
            ps.setString(8, res.getCustomer().getFirstName());
            ps.setString(9, res.getCustomer().getMiddleName());
            ps.setString(10, res.getCustomer().getSuffix());
            ps.setString(11, res.getCustomer().getEmail());
            ps.setString(12, res.getCustomer().getContactNo());
            ps.setInt(13, res.getBranchId());
            ps.setString(14, res.getPackageId());
            if (res.getDiscountId() != null) {
                ps.setInt(15, res.getDiscountId());
            } else {
                ps.setNull(15, Types.INTEGER);
            }
            ps.setString(16, res.getPromoId());
            ps.executeUpdate();
            System.out.println("\n  [Success] Reservation " + res.getBookingRefNo() + " saved to database.");
        } catch (SQLException e) {
            System.out.println("\n  [!] Failed to save reservation: " + e.getMessage());
        }
    }

    public ArrayList<Reservation> viewAllReservations() {
        ArrayList<Reservation> list = new ArrayList<>();
        String sql = "SELECT Booking_Reference_No, Date, Time, Pax, Customer_Note, Status, "
            + "Last_Name, First_Name, Middle_Name, Suffix, Email, Contact_No, "
            + "Branch_ID, Package_ID, Discount_ID, Promo_ID "
            + "FROM reservation ORDER BY Booking_Reference_No";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(buildReservationFromRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("  [!] Failed to load reservations: " + e.getMessage());
        }
        return list;
    }

    public void searchReservation(int refNo) {
        String sql = "SELECT Booking_Reference_No, Date, Time, Pax, Customer_Note, Status, "
            + "Last_Name, First_Name, Middle_Name, Suffix, Email, Contact_No, "
            + "Branch_ID, Package_ID, Discount_ID, Promo_ID "
            + "FROM reservation WHERE Booking_Reference_No = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, refNo);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("  [System] Searching for: " + refNo);
                System.out.println("+---------------------------------------------------------------------------------------------------------------------------+");
                if (rs.next()) {
                    Reservation res = buildReservationFromRow(rs);
                    System.out.println(res.toString());
                } else {
                    System.out.println("  Result : No reservation found with that reference number.");
                }
            }
        } catch (SQLException e) {
            System.out.println("  [!] Search error: " + e.getMessage());
        }
    }

    // Fetches a single reservation by reference number, or null if not found.
    public Reservation getReservation(int refNo) {
        String sql = "SELECT Booking_Reference_No, Date, Time, Pax, Customer_Note, Status, "
            + "Last_Name, First_Name, Middle_Name, Suffix, Email, Contact_No, "
            + "Branch_ID, Package_ID, Discount_ID, Promo_ID "
            + "FROM reservation WHERE Booking_Reference_No = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, refNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return buildReservationFromRow(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            System.out.println("  [!] Lookup error: " + e.getMessage());
            return null;
        }
    }

    // Shared helper: builds a Reservation (and its Customer) from the current ResultSet row.
    private Reservation buildReservationFromRow(ResultSet rs) throws SQLException {
        Customer cust = new Customer(
            rs.getString("First_Name"),
            rs.getString("Last_Name"),
            rs.getString("Contact_No"),
            rs.getString("Middle_Name"),
            rs.getString("Suffix"),
            rs.getString("Email")
        );

        Integer discountId = rs.getObject("Discount_ID") != null ? rs.getInt("Discount_ID") : null;
        String  promoId    = rs.getString("Promo_ID");

        return new Reservation(
            rs.getInt("Booking_Reference_No"),
            cust,
            rs.getInt("Pax"),
            rs.getString("Status"),
            rs.getDate("Date").toLocalDate(),
            rs.getTime("Time").toLocalTime(),
            rs.getString("Customer_Note"),
            rs.getInt("Branch_ID"),
            rs.getString("Package_ID"),
            discountId,
            promoId
        );
    }

    public boolean reservationExists(int refNo) {
        String sql = "SELECT 1 FROM reservation WHERE Booking_Reference_No = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, refNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("  [!] Lookup error: " + e.getMessage());
            return false;
        }
    }

    // Updates every field of a reservation except Booking_Reference_No and Date_Added.
    public void updateReservation(Reservation res) {
        if (!reservationExists(res.getBookingRefNo())) {
            System.out.println("  [!] Reservation " + res.getBookingRefNo() + " was not found. Nothing was updated.");
            return;
        }
        String sql = "UPDATE reservation SET "
            + "Date = ?, Time = ?, Pax = ?, Customer_Note = ?, Status = ?, "
            + "Last_Name = ?, First_Name = ?, Middle_Name = ?, Suffix = ?, Email = ?, Contact_No = ?, "
            + "Branch_ID = ?, Package_ID = ?, Discount_ID = ?, Promo_ID = ? "
            + "WHERE Booking_Reference_No = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, res.getDate());
            ps.setObject(2, res.getTime());
            ps.setInt(3, res.getPax());
            ps.setString(4, res.getCustomerNote());
            ps.setString(5, res.getStatus());
            ps.setString(6, res.getCustomer().getLastName());
            ps.setString(7, res.getCustomer().getFirstName());
            ps.setString(8, res.getCustomer().getMiddleName());
            ps.setString(9, res.getCustomer().getSuffix());
            ps.setString(10, res.getCustomer().getEmail());
            ps.setString(11, res.getCustomer().getContactNo());
            ps.setInt(12, res.getBranchId());
            ps.setString(13, res.getPackageId());
            if (res.getDiscountId() != null) {
                ps.setInt(14, res.getDiscountId());
            } else {
                ps.setNull(14, Types.INTEGER);
            }
            ps.setString(15, res.getPromoId());
            ps.setInt(16, res.getBookingRefNo());
            ps.executeUpdate();
            System.out.println("  [Success] Reservation " + res.getBookingRefNo() + " updated.");
        } catch (SQLException e) {
            System.out.println("  [!] Update error: " + e.getMessage());
        }
    }

    public void deleteReservation(int refNo) {
        if (!reservationExists(refNo)) {
            System.out.println("  [!] Reservation " + refNo + " was not found. Nothing was deleted.");
            return;
        }
        String sql = "DELETE FROM reservation WHERE Booking_Reference_No = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, refNo);
            ps.executeUpdate();
            System.out.println("  [Success] Reservation " + refNo + " removed from database.");
        } catch (SQLException e) {
            System.out.println("  [!] Delete error: " + e.getMessage());
        }
    }

    // Looks up package price, promo percentage, and discount percentage,
    // then computes the final amount owed for a reservation.
    // - Promo discounts only ONE person's share of the bill.
    // - Discount (PWD/Senior) applies to the whole remaining bill.
    public double calculateTotalAmount(String packageId, int pax, String promoId, Integer discountId) {
        double pricePerPerson = 0;
        double promoPercentage = 0;
        double discountPercentage = 0;

        String packageSql = "SELECT Package_Price FROM package WHERE Package_ID = ?";
        try (PreparedStatement ps = conn.prepareStatement(packageSql)) {
            ps.setString(1, packageId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    pricePerPerson = rs.getDouble("Package_Price");
                }
            }
        } catch (SQLException e) {
            System.out.println("  [!] Could not look up package price: " + e.getMessage());
        }

        if (promoId != null && !promoId.isEmpty()) {
            String promoSql = "SELECT Percentage FROM promo WHERE Promo_ID = ?";
            try (PreparedStatement ps = conn.prepareStatement(promoSql)) {
                ps.setString(1, promoId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        promoPercentage = rs.getDouble("Percentage");
                    }
                }
            } catch (SQLException e) {
                System.out.println("  [!] Could not look up promo percentage: " + e.getMessage());
            }
        }

        if (discountId != null) {
            String discountSql = "SELECT Percentage FROM discount WHERE Discount_ID = ?";
            try (PreparedStatement ps = conn.prepareStatement(discountSql)) {
                ps.setInt(1, discountId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        discountPercentage = rs.getDouble("Percentage");
                    }
                }
            } catch (SQLException e) {
                System.out.println("  [!] Could not look up discount percentage: " + e.getMessage());
            }
        }

        double subtotal = pricePerPerson * pax;
        double promoDiscountAmount = pricePerPerson * promoPercentage;
        double subtotalAfterPromo = subtotal - promoDiscountAmount;
        double finalTotal = subtotalAfterPromo * (1 - discountPercentage);

        return finalTotal;
    }

    // Inserts a payment row if one doesn't exist yet for this reservation,
    // or updates Total_Amount, Method, and Status if it does.
    public void upsertPayment(int refNo, double totalAmount, String method, String paymentStatus) {
        String checkSql = "SELECT 1 FROM payment WHERE Booking_Reference_No = ?";
        boolean exists = false;
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setInt(1, refNo);
            try (ResultSet rs = ps.executeQuery()) {
                exists = rs.next();
            }
        } catch (SQLException e) {
            System.out.println("  [!] Payment lookup error: " + e.getMessage());
            return;
        }

        if (exists) {
            String updateSql = "UPDATE payment SET Total_Amount = ?, Method = ?, Status = ? WHERE Booking_Reference_No = ?";
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setDouble(1, totalAmount);
                ps.setString(2, method);
                ps.setString(3, paymentStatus);
                ps.setInt(4, refNo);
                ps.executeUpdate();
            } catch (SQLException e) {
                System.out.println("  [!] Payment update error: " + e.getMessage());
            }
        } else {
            String insertSql = "INSERT INTO payment (Booking_Reference_No, Status, Method, Total_Amount) "
                + "VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, refNo);
                ps.setString(2, paymentStatus);
                ps.setString(3, method);
                ps.setDouble(4, totalAmount);
                ps.executeUpdate();
            } catch (SQLException e) {
                System.out.println("  [!] Payment insert error: " + e.getMessage());
            }
        }
    }

    // Fetches the current Method for a reservation's payment row, or null if none exists.
    public String getPaymentMethod(int refNo) {
        String sql = "SELECT Method FROM payment WHERE Booking_Reference_No = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, refNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("Method");
                }
                return null;
            }
        } catch (SQLException e) {
            System.out.println("  [!] Could not look up payment method: " + e.getMessage());
            return null;
        }
    }

    // Fetches the current payment Status, or "Unpaid" as a default if no payment row exists yet.
    public String getPaymentStatus(int refNo) {
        String sql = "SELECT Status FROM payment WHERE Booking_Reference_No = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, refNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("Status");
                }
                return "Unpaid";
            }
        } catch (SQLException e) {
            System.out.println("  [!] Could not look up payment status: " + e.getMessage());
            return "Unpaid";
        }
    }

    @Override
    public void generateDailyRevenueReport() {
        BuffetSystemOOP.clearScreen();
        BuffetSystemOOP.printBoxHeader("DAILY REVENUE REPORT");

        String sql = "SELECT COUNT(*) AS total_bookings FROM reservation WHERE Date = CURDATE()";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                System.out.println("  Total Bookings Today : " + rs.getInt("total_bookings"));
            }
        } catch (SQLException e) {
            System.out.println("  [!] Report error: " + e.getMessage());
        }

        String revenueSql = "SELECT COALESCE(SUM(p.Total_Amount), 0) AS total_revenue "
            + "FROM payment p JOIN reservation r ON p.Booking_Reference_No = r.Booking_Reference_No "
            + "WHERE r.Date = CURDATE()";
        try (PreparedStatement ps = conn.prepareStatement(revenueSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                System.out.printf("  Total Revenue        : P %,.2f%n", rs.getDouble("total_revenue"));
            }
        } catch (SQLException e) {
            System.out.println("  [!] Report error: " + e.getMessage());
        }

        BuffetSystemOOP.printBoxFooter();
        System.out.println("Press ENTER to return back to the main menu");
        BuffetSystemOOP.scanner.nextLine();

        // BuffetSystemOOP.pressAnyKeyToContinue();
    }
}

// MAIN SYSTEM
public class BuffetSystemOOP {

    static Scanner       scanner = new Scanner(System.in);
    static DatabaseManager db    = new DatabaseManager();

    // ---- BOX DRAWING HELPERS ----

    static final String BORDER = "+------------------------------------------------------------------+";
    static final String BORDERPlus = "+---------------------------------------------------------------------------------------------------------------------------+";

    static void printBoxHeader(String title) {
        System.out.println("\n" + BORDER);
        System.out.printf( "|  %-64s|\n", title);
        System.out.println(BORDER);
    }

    static void printBoxHeaderExtended(String title) {
        System.out.println("\n" + BORDERPlus);
        System.out.printf( "|  %-121s|\n", title);
        System.out.println(BORDERPlus);
    }

    static void printBoxFooter() {
        System.out.println(BORDER);
    }

        static void printBoxFooterExtended() {
        System.out.println(BORDERPlus);
    }

    // Clears the terminal screen (works on Windows and Unix/Linux/Mac)
    static void clearScreen() {
        try {
            String os = System.getProperty("os.name").toLowerCase();
            if (os.contains("win")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                new ProcessBuilder("clear").inheritIO().start().waitFor();
            }
        } catch (Exception e) {
            // Fallback: print blank lines if clear command fails
            for (int i = 0; i < 50; i++) System.out.println();
        }
    }

    // ---- INPUT VALIDATORS ----

    // Accepts only positive whole numbers
    static int readInt(String prompt) {
        while (true) {
            System.out.print("  " + prompt);
            String raw = scanner.nextLine().trim();
            if (raw.isEmpty()) {
                System.out.println("  [!] Input cannot be empty. Please enter a number.");
                continue;
            }
            boolean allDigits = true;
            for (char c : raw.toCharArray()) {
                if (!Character.isDigit(c)) { allDigits = false; break; }
            }
            if (!allDigits || raw.equals("0")) {
                System.out.println("  [!] Invalid input. Please enter a positive whole number.");
                continue;
            }
            return Integer.parseInt(raw);
        }
    }

    // Accepts only letters and spaces (for names)
    static String readName(String prompt) {
        while (true) {
            System.out.print("  " + prompt);
            String raw = scanner.nextLine().trim();
            if (raw.isEmpty()) {
                System.out.println("  [!] Name cannot be empty.");
                continue;
            }
            boolean valid = true;
            for (char c : raw.toCharArray()) {
                if (!Character.isLetter(c) && c != ' ') { valid = false; break; }
            }
            if (!valid) {
                System.out.println("  [!] Name must contain letters only (no numbers or symbols).");
                continue;
            }
            return raw;
        }
    }

    // Accepts only digits, exactly 11 characters (PH mobile format)
    static String readContactNo(String prompt) {
        while (true) {
            System.out.print("  " + prompt);
            String raw = scanner.nextLine().trim();
            if (raw.isEmpty()) {
                System.out.println("  [!] Contact number cannot be empty.");
                continue;
            }
            boolean allDigits = true;
            for (char c : raw.toCharArray()) {
                if (!Character.isDigit(c)) { allDigits = false; break; }
            }
            if (!allDigits || raw.length() != 11) {
                System.out.println("  [!] Contact number must be exactly 11 digits (e.g., 09123456789).");
                continue;
            }
            return raw;
        }
    }

    // Accepts only Y or N
    static String readYesNo(String prompt) {
        while (true) {
            System.out.print("  " + prompt);
            String raw = scanner.nextLine().trim().toUpperCase();
            if (raw.equals("Y") || raw.equals("N")) return raw;
            System.out.println("  [!] Please enter Y or N only.");
        }
    }

    // Accepts only a whole number between 1 and max (inclusive)
    static int readMenuOption(int max) {
        while (true) {
            System.out.print("  Select an option [1-" + max + "]: ");
            String raw = scanner.nextLine().trim();

            if (raw.isEmpty()) {
                System.out.println("  [!] Input cannot be empty. Please enter a number between 1 and " + max + ".");
                continue;
            }
            boolean allDigits = true;
            for (char c : raw.toCharArray()) {
                if (!Character.isDigit(c)) { allDigits = false; break; }
            }
            if (!allDigits) {
                System.out.println("  [!] Invalid input. Please enter a number between 1 and " + max + ".");
                continue;
            }
            int value = Integer.parseInt(raw);
            if (value < 1 || value > max) {
                System.out.println("  [!] Please choose a number from 1 to " + max + " only.");
                continue;
            }
            return value;
        }
    }

    // Accepts non-empty text (for username/password, free-form)
    static String readText(String prompt) {
        while (true) {
            System.out.print("  " + prompt);
            String raw = scanner.nextLine().trim();
            if (!raw.isEmpty()) return raw;
            System.out.println("  [!] This field cannot be empty.");
        }
    }

    // Accepts an optional text field; blank input returns null
    static String readOptionalText(String prompt) {
        System.out.print("  " + prompt);
        String raw = scanner.nextLine().trim();
        return raw.isEmpty() ? null : raw;
    }

    // Accepts an optional integer field; blank input returns null
    static Integer readOptionalInt(String prompt) {
        System.out.print("  " + prompt);
        String raw = scanner.nextLine().trim();
        if (raw.isEmpty()) return null;
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            System.out.println("  [!] Not a valid number — leaving this blank.");
            return null;
        }
    }

    // Accepts a date in YYYY-MM-DD format
    static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print("  " + prompt);
            String raw = scanner.nextLine().trim();
            try {
                return LocalDate.parse(raw);
            } catch (Exception e) {
                System.out.println("  [!] Invalid date. Use format YYYY-MM-DD (e.g., 2026-07-15).");
            }
        }
    }

    // Accepts a time in HH:MM (24-hour) format
    static LocalTime readTime(String prompt) {
        while (true) {
            System.out.print("  " + prompt);
            String raw = scanner.nextLine().trim();
            try {
                return LocalTime.parse(raw);
            } catch (Exception e) {
                System.out.println("  [!] Invalid time. Use 24-hour format HH:MM (e.g., 18:30).");
            }
        }
    }

    // Accepts a non-empty code, such as a Branch ID or Package ID
    static String readCode(String prompt) {
        return readText(prompt);
    }

    // ---- "UPDATE" VALIDATORS (show current value, blank = keep, "clear" = blank it out) ----

    static String readUpdatedText(String label, String currentValue) {
        System.out.print("  " + label + " [" + (currentValue == null ? "(none)" : currentValue) + "] : ");
        String raw = scanner.nextLine().trim();
        if (raw.isEmpty()) return currentValue;
        if (raw.equalsIgnoreCase("clear")) return null;
        return raw;
    }

    static Integer readUpdatedInt(String label, Integer currentValue) {
        while (true) {
            System.out.print("  " + label + " [" + (currentValue == null ? "(none)" : currentValue) + "] : ");
            String raw = scanner.nextLine().trim();
            if (raw.isEmpty()) return currentValue;
            if (raw.equalsIgnoreCase("clear")) return null;
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                System.out.println("  [!] Not a valid number. Try again, or press Enter to keep current value.");
            }
        }
    }

    static LocalDate readUpdatedDate(String label, LocalDate currentValue) {
        while (true) {
            System.out.print("  " + label + " [" + currentValue + "] : ");
            String raw = scanner.nextLine().trim();
            if (raw.isEmpty()) return currentValue;
            try {
                return LocalDate.parse(raw);
            } catch (Exception e) {
                System.out.println("  [!] Invalid date. Use YYYY-MM-DD, or press Enter to keep current value.");
            }
        }
    }

    static LocalTime readUpdatedTime(String label, LocalTime currentValue) {
        while (true) {
            System.out.print("  " + label + " [" + currentValue + "] : ");
            String raw = scanner.nextLine().trim();
            if (raw.isEmpty()) return currentValue;
            try {
                return LocalTime.parse(raw);
            } catch (Exception e) {
                System.out.println("  [!] Invalid time. Use HH:MM, or press Enter to keep current value.");
            }
        }
    }

    // ---- MAIN ----

    public static void main(String[] args) {

        printBoxHeader("OVERBOOKED: BUFFET RESERVATION MONITORING SYSTEM");
        System.out.println("|  " + " ".repeat(64) + "|");
        System.out.println("|  Welcome! Please log in to continue.                             |");
        printBoxFooter();

        // LOGIN
        boolean loggedIn = false;
        while (!loggedIn) {
            System.out.println();
            String user = readText("Username : ");
            String pass = readText("Password : ");

            if (db.loginAdmin(user, pass)) {
                loggedIn = true;
                printBoxHeader("LOGIN SUCCESSFUL");
                System.out.println("|  Welcome back, Admin!                                            |");
                printBoxFooter();
                // pressAnyKeyToContinue();
            } else {
                System.out.println("\n  [!] Invalid credentials. Please try again.");
            }
        }

        // MAIN MENU
        boolean running = true;
        while (running) {
            clearScreen();
            printBoxHeader("MAIN DASHBOARD");
            System.out.println("|  [1] Add Reservation                                             |");
            System.out.println("|  [2] View All Reservations                                       |");
            System.out.println("|  [3] Search Reservation                                          |");
            System.out.println("|  [4] Update Reservation                                          |");
            System.out.println("|  [5] Delete Reservation                                          |");
            System.out.println("|  [6] Generate Daily Revenue Report                               |");
            System.out.println("|  [7] Logout / Exit                                               |");
            printBoxFooter();

            int choice = readMenuOption(7);

            switch (choice) {
                case 1: addRecordMenu();    break;
                case 2: viewRecordsMenu();  break;
                case 3: searchRecordMenu(); break;
                case 4: updateRecordMenu(); break;
                case 5: deleteRecordMenu(); break;
                case 6: db.generateDailyRevenueReport(); break;
                case 7:
                    clearScreen();
                    printBoxHeader("LOGOUT");
                    System.out.println("|  Are you sure you want to logout?                                |");
                    printBoxFooter();
                    String logoutConfirm = readYesNo("Confirm Logout (Y/N) : ");
                    if (logoutConfirm.equals("Y")) {
                        running = false;
                        clearScreen();
                        printBoxHeader("LOGGED OUT");
                        System.out.println("|  Goodbye! Thank you for using OverBooked.                        |");
                        printBoxFooter();
                        // pressAnyKeyToContinue();
                    }
                    break;
            }
        }

        scanner.close();
    }

    // ---- CRUD MENUS ----

    private static void addRecordMenu() {
        boolean stayInModule = true;
        while (stayInModule) {
            clearScreen();
            printBoxHeader("ADD RESERVATION");

            System.out.println("\nCUSTOMER INFORMATION\n");
            int    pax         = readInt         ("Number of Pax                              : ");
            String fname       = readName        ("Customer First Name                        : ");
            String lname       = readName        ("Customer Last Name                         : ");
            String mname       = readOptionalText("Customer Middle Name (press enter to skip) : ");
            String suffix      = readOptionalText("Suffix, e.g. Jr/Sr (press enter to skip)   : ");
            String email       = readOptionalText("Customer Email (press enter to skip)       : ");
            String contact     = readContactNo   ("Customer Contact No (11 digits)            : ");

            System.out.println("\n\nRESERVATION DETAILS\n");
            LocalDate date     = readDate        ("Reservation Date (YYYY-MM-DD)                        : ");
            LocalTime time     = readTime        ("Reservation Time (HH:MM, 24hr)                       : ");
            int    branchId    = readInt         ("Branch ID (1-SM MOA, 2-SM Megamall, 3-SM North Edsa) : ");
            String packageId   = readCode        ("Package ID (WKY067-Weekday, WKD068-Weekend)          : ");
            Integer discountId = readOptionalInt ("Discount ID (1-Senior, 2-PWD, or press enter to skip): ");
            String promoId     = readOptionalText("Promo ID (P001-Birthday, P002-Anniversary, P003-Graduation, or press enter to skip) : ");
            String note        = readOptionalText("Customer Note (press enter to skip) : ");
            String paymentMethod = readText      ("Payment Method (e.g. Cash)          : ");
            String paymentStatus = readText      ("Payment Status (Paid/Unpaid)        : ");

            int ref = db.generateNextRefNo();

            Customer    cust = new Customer(fname, lname, contact, mname, suffix, email);
            Reservation res  = new Reservation(ref, cust, pax, "Pending", date, time, note,
                                                branchId, packageId, discountId, promoId);

            db.addReservation(res);

            double totalAmount = db.calculateTotalAmount(packageId, pax, promoId, discountId);
            db.upsertPayment(ref, totalAmount, paymentMethod, paymentStatus);

            System.out.println("\n  --- New Reservation Summary ---");
            System.out.println(String.format("  %-15s : %d", "Reference No", res.getBookingRefNo()));
            System.out.println(String.format("  %-15s : %s", "Customer",      res.getCustomer().getDetails()));
            System.out.println(String.format("  %-15s : %d", "Pax",           res.getPax()));
            System.out.println(String.format("  %-15s : %s", "Date",          res.getDate()));
            System.out.println(String.format("  %-15s : %s", "Time",          res.getTime()));
            System.out.println(String.format("  %-15s : %s", "Branch ID",     res.getBranchId()));
            System.out.println(String.format("  %-15s : %s", "Package ID",    res.getPackageId()));
            System.out.println(String.format("  %-15s : %s", "Status",        res.getStatus()));
            System.out.printf( "  %-15s : P %,.2f%n", "Total Amount", totalAmount);
            System.out.println(String.format("  %-15s : %s", "Payment Method", paymentMethod));
            System.out.println(String.format("  %-15s : %s", "Payment Status", paymentStatus));
            printBoxFooter();

            System.out.println("\n  [1] Add Another Reservation");
            System.out.println("  [2] Back to Main Menu");
            int next = readMenuOption(2);
            if (next == 2) stayInModule = false;
        }
    }

    private static void viewRecordsMenu() {
        clearScreen();
        printBoxHeaderExtended("ALL RESERVATIONS");

        ArrayList<Reservation> records = db.viewAllReservations();

        System.out.println(String.format("| %-14s | %-60s | %-4s | %-10s | %-10s | %-8s |",
            "Reference No", "Customer Details", "Pax", "Status", "Date", "Time"));
        System.out.println("|----------------|--------------------------------------------------------------|------|------------|------------|----------|");


        for (Reservation r : records) {
            System.out.println(r.toString());
        }

        printBoxFooterExtended();
        System.out.println("Press ENTER to return back to the main menu");
        scanner.nextLine();
        // pressAnyKeyToContinue();
    }

    private static void searchRecordMenu() {
        boolean stayInModule = true;
        while (stayInModule) {
            clearScreen();
            printBoxHeader("SEARCH RESERVATION");
            int ref = readInt("Booking Ref No to Search : ");
            System.out.println();
            db.searchReservation(ref);
            printBoxFooterExtended();

            System.out.println("\n  [1] Search Another Reservation");
            System.out.println("  [2] Back to Main Menu");
            int next = readMenuOption(2);
            if (next == 2) stayInModule = false;
        }
    }

    private static void updateRecordMenu() {
        boolean stayInModule = true;
        while (stayInModule) {
            clearScreen();
            printBoxHeader("UPDATE RESERVATION");
            int ref = readInt("Booking Ref No to Update : ");

            Reservation existing = db.getReservation(ref);

            if (existing == null) {
                System.out.println("  [!] Reservation " + ref + " was not found.");
                printBoxFooter();
            } else {
                System.out.println("\n  --- Current Reservation ---");
                System.out.println(existing.toString());
                System.out.println("\n  Press Enter to keep a value, or type 'clear' to blank an optional field.\n");

                LocalDate date        = readUpdatedDate("Date", existing.getDate());
                LocalTime time        = readUpdatedTime("Time", existing.getTime());
                Integer   pax         = readUpdatedInt("Pax", existing.getPax());
                String note           = readUpdatedText("Customer Note", existing.getCustomerNote());
                String fname          = readUpdatedText("First Name", existing.getCustomer().getFirstName());
                String lname          = readUpdatedText("Last Name", existing.getCustomer().getLastName());
                String mname          = readUpdatedText("Middle Name", existing.getCustomer().getMiddleName());
                String suffix         = readUpdatedText("Suffix", existing.getCustomer().getSuffix());
                String email          = readUpdatedText("Email", existing.getCustomer().getEmail());
                String contact        = readUpdatedText("Contact No", existing.getCustomer().getContactNo());
                Integer branchId      = readUpdatedInt("Branch ID", existing.getBranchId());
                String packageId      = readUpdatedText("Package ID", existing.getPackageId());
                Integer discountId    = readUpdatedInt("Discount ID", existing.getDiscountId());
                String promoId        = readUpdatedText("Promo ID", existing.getPromoId());
                String status         = readUpdatedText("Status", existing.getStatus());
                String existingMethod = db.getPaymentMethod(ref);
                String paymentMethod  = readUpdatedText("Payment Method", existingMethod);
                String existingPayStatus = db.getPaymentStatus(ref);
                String paymentStatus  = readUpdatedText("Payment Status (Paid/Unpaid)", existingPayStatus);

                Customer    cust = new Customer(fname, lname, contact, mname, suffix, email);
                Reservation updated = new Reservation(ref, cust, pax, status, date, time, note,
                                                       branchId, packageId, discountId, promoId);
                db.updateReservation(updated);

                double totalAmount = db.calculateTotalAmount(packageId, pax, promoId, discountId);
                db.upsertPayment(ref, totalAmount, paymentMethod, paymentStatus);

                System.out.println("\n  --- Updated Reservation ---");
                System.out.println(updated.toString());
                System.out.printf( "  %-15s : P %,.2f%n", "Total Amount", totalAmount);
                System.out.println(String.format("  %-15s : %s", "Payment Method", paymentMethod));
                System.out.println(String.format("  %-15s : %s", "Payment Status", paymentStatus));
                printBoxFooterExtended();
            }

            System.out.println("\n  [1] Update Another Reservation");
            System.out.println("  [2] Back to Main Menu");
            int next = readMenuOption(2);
            if (next == 2) stayInModule = false;
        }
    }

    private static void deleteRecordMenu() {
        boolean stayInModule = true;
        while (stayInModule) {
            clearScreen();
            printBoxHeader("DELETE RESERVATION");

            // Show all existing reservations so admin can pick the right one
            System.out.println("  --- Current Reservations ---");
            System.out.println(String.format("| %-14s | %-60s | %-4s | %-10s | %-10s | %-8s |",
                "Reference No", "Customer Details", "Pax", "Status", "Date", "Time"));
            System.out.println("|----------------|--------------------------------------------------------------|------|------------|------------|----------|");
            
            
            ArrayList<Reservation> records = db.viewAllReservations();
            for (Reservation r : records) {
                System.out.println(r.toString());
            }
            printBoxFooterExtended();

            int    ref     = readInt("Booking Ref No to Delete : ");
            String confirm = readYesNo("Are you sure? (Y/N)      : ");

            System.out.println();
            if (confirm.equals("Y")) {
                db.deleteReservation(ref);
            } else {
                System.out.println("  [Cancelled] No reservation was deleted.");
            }
            printBoxFooterExtended();

            System.out.println("\n  [1] Delete Another Reservation");
            System.out.println("  [2] Back to Main Menu");
            int next = readMenuOption(2);
            if (next == 2) stayInModule = false;
        }
    }
}