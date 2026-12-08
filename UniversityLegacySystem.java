import java.util.ArrayList;
import java.util.Scanner;

// Base identity & record operations shared by every registered entity
interface UniversityEntity {
    void registerToSystem();
    void displayBasicInformation();
    void issueTranscriptOrRecord();
    void approveClearance();

    default void updateSpecialAttribute(Scanner scanner) {
        System.out.println("[INFO] No special attributes available for this entity.");
    }
}

// Only for credit-earning students (requires units)
interface Enrollable {
    void enrollCourse(String courseCode, int units);
    void dropCourse(String courseCode);
}

// Only for non-credit auditors (no fake 'units' parameter!)
interface Auditable {
    void auditCourse(String courseCode);
    void dropAuditedCourse(String courseCode);
}

// Pure tuition / fee billing & payment (no payroll mixed in)
interface Billable {
    double calculateTuition();
    void processPayment(double amount);
}

// Percentage-based tuition/fee discount (e.g., 0.20 = 20%)
interface Discountable {
    void applyDiscount(double percentage);
}

// Flat PHP currency research grant (for GraduateStudent)
interface ResearchGrantEligible {
    void applyResearchGrant(double flatAmount);
}

// Payroll stipend (for TeachingAssistant — separated from tuition!)
interface Salaried {
    double getMonthlyStipend();
    void adjustStipend(double percentage);
}


//-------------------------------------------------
class RegularUndergrad implements UniversityEntity, Enrollable, Billable, Discountable {
    // Exposed public fields (No encapsulation)
    protected String id;
    protected String fullName;
    protected String program;
    private ArrayList<String> courses = new ArrayList<>();
    private int totalUnits = 0;
    private double balance = 0.0;
    private double discountRate = 0.0;
    private boolean cleared = false;

    public RegularUndergrad(String id, String fullName, String program) {
        this.id = id;
        this.fullName = fullName;
        this.program = program;
    }
 
    @Override
    public void displayBasicInformation() {
        System.out.println("[UNDERGRAD] " + id
        + " - " + fullName + " (" + program + ")");
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] Undergrad " + fullName + " (" + id + ") registered under " + program);
    }

    @Override
    public void enrollCourse(String courseCode, int units) {
        if (totalUnits + units > 24) {
            System.out.println("[ERROR] Max unit load (24) exceeded for " + fullName);
            return;
        }
        courses.add(courseCode + " (" + units + "u)");
        totalUnits += units;
        System.out.println("[ENROLL] Added " + courseCode + " to " + fullName);
    }

    @Override
    public void dropCourse(String courseCode) {
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).startsWith(courseCode)) {
                courses.remove(i);
                totalUnits -= 3; // Hardcoded assumption
                System.out.println("[DROP] Dropped " + courseCode + " for " + fullName);
                return;
            }
        }
        System.out.println("[WARN] Course not found.");
    }

    //--------------------------------------
    @Override
    public double calculateTuition() {
        double ratePerUnit = 1500.0;
        double miscFee = 4500.0;
        double gross = (totalUnits * ratePerUnit) + miscFee;
        balance = gross - (gross * discountRate);
        return balance;
    }

    @Override
    public void processPayment(double amount) {
        if (amount <= 0) {
            System.out.println("[ERROR] Invalid payment amount.");
            return;
        }
        balance -= amount;
        System.out.println("[BILLING] Payment of PHP " + amount + " received. Remaining balance: PHP " + balance);
    }

//-------------------------------------
    @Override
    public void applyDiscount(double percentage) {
        this.discountRate = percentage;
        System.out.println("[GRANT] Applied " + (percentage * 100) + "% discount to " + fullName);
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== OFFICIAL RECORD: " + fullName + " [" + id + "] ===");
        System.out.println("Program: " + program + " | Units: " + totalUnits);
        System.out.println("Courses: " + courses);
        System.out.println("Current Balance: PHP " + balance);
    }

    @Override
    public void approveClearance() {
        if (balance <= 0) {
            cleared = true;
            System.out.println("[CLEARANCE] " + fullName + " is CLEARED for exams.");
        } else {
            cleared = false;
            System.out.println("[CLEARANCE] HOLD: " + fullName + " still owes PHP " + balance);
        }
    }
}

//-----------------------------------------
class GraduateStudent implements UniversityEntity, Enrollable, Billable, ResearchGrantEligible {
    // Exposed public fields duplicated from RegularUndergrad
    protected String id;
    protected String fullName;
    protected String thesisTopic;
    private ArrayList<String> courses = new ArrayList<>();
    private int totalUnits = 0;
    private double balance = 0.0;
    private double researchGrant = 0.0;
    private boolean cleared = false;

    public GraduateStudent(String id, String fullName, String thesisTopic) {
        this.id = id;
        this.fullName = fullName;
        this.thesisTopic = thesisTopic;
    }

    @Override
    public void updateSpecialAttribute(Scanner scanner) {
    System.out.print("New Thesis Topic: ");
    this.thesisTopic = scanner.nextLine();
    System.out.println("Updated successfully.");
    }

    @Override
    public void displayBasicInformation() {
        System.out.println("[GRADUATE] " + id + " - " + fullName + " | Thesis: " + thesisTopic);
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] Grad Student " + fullName + " (" + id + ") | Thesis: " + thesisTopic);
    }

    @Override
    public void enrollCourse(String courseCode, int units) {
        if (totalUnits + units > 12) {
            System.out.println("[ERROR] Grad max unit load (12) exceeded for " + fullName);
            return;
        }
        courses.add(courseCode + " (" + units + "u)");
        totalUnits += units;
        System.out.println("[ENROLL] Added grad course " + courseCode + " to " + fullName);
    }

    @Override
    public void dropCourse(String courseCode) {
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).startsWith(courseCode)) {
                courses.remove(i);
                totalUnits -= 3;
                System.out.println("[DROP] Dropped grad course " + courseCode);
                return;
            }
        }
    }

    //----------------------------------------
    @Override
    public double calculateTuition() {
        double ratePerUnit = 2800.0;
        double labAndLibraryFee = 6000.0;
        double gross = (totalUnits * ratePerUnit) + labAndLibraryFee;
        balance = gross - researchGrant;
        if (balance < 0) balance = 0;
        return balance;
    }

    @Override
    public void processPayment(double amount) {
        if (amount <= 0) {
            System.out.println("[ERROR] Invalid payment amount.");
            return;
        }
        balance -= amount;
        System.out.println("[BILLING] Grad payment of PHP " + amount + " received. Remaining: PHP " + balance);
    }

    //------------------------------------------
    @Override
    public void applyResearchGrant(double flatAmount) {
        this.researchGrant = flatAmount;
        System.out.println("[GRANT] Applied research grant of PHP " + flatAmount + " to " + fullName);
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== GRADUATE RECORD: " + fullName + " [" + id + "] ===");
        System.out.println("Thesis: " + thesisTopic + " | Units: " + totalUnits);
        System.out.println("Courses: " + courses);
        System.out.println("Current Balance: PHP " + balance);
    }

    @Override
    public void approveClearance() {
        if (balance <= 0) {
            cleared = true;
            System.out.println("[CLEARANCE] Grad student " + fullName + " is CLEARED.");
        } else {
            cleared = false;
            System.out.println("[CLEARANCE] HOLD: Balance remaining PHP " + balance);
        }
    }
}

//----------------------------------------
class InternationalExchangeStudent implements UniversityEntity, Enrollable, Billable, Discountable {
    protected String id;
    protected String fullName;
    protected String homeUniversity;
    protected String visaStatus;
    private ArrayList<String> courses = new ArrayList<>();
    private int totalUnits = 0;
    private double balance = 0.0;
    private boolean cleared = false;

    public InternationalExchangeStudent(String id, String fullName, String homeUniversity, String visaStatus) {
        this.id = id;
        this.fullName = fullName;
        this.homeUniversity = homeUniversity;
        this.visaStatus = visaStatus;
    }

    @Override
    public void updateSpecialAttribute(Scanner scanner) {
    System.out.print("New Visa Status: ");
    this.visaStatus = scanner.nextLine();
    System.out.println("Updated successfully.");
    }

    @Override
    public void displayBasicInformation() {
    System.out.println("[EXCHANGE] " + id
        + " - " + fullName + " (" + homeUniversity + ")");
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] Exchange Student " + fullName + " from " + homeUniversity + " (Visa: " + visaStatus + ")");
    }

    @Override
    public void enrollCourse(String courseCode, int units) {
        if (!visaStatus.equalsIgnoreCase("ACTIVE")) {
            System.out.println("[ERROR] Cannot enroll. Visa is not ACTIVE.");
            return;
        }
        courses.add(courseCode + " (" + units + "u)");
        totalUnits += units;
        System.out.println("[ENROLL] Exchange student enrolled in " + courseCode);
    }

    @Override
    public void dropCourse(String courseCode) {
        courses.removeIf(c -> c.startsWith(courseCode));
        System.out.println("[DROP] Removed " + courseCode + " from exchange record.");
    }

    //---------------------------------------
    @Override
    public double calculateTuition() {
        double adminFee = 5000.0;
        double foreignStudentSurcharge = 7500.0;
        balance = adminFee + foreignStudentSurcharge;
        return balance;
    }


    // accepting negative/zero amounts, which can inflate the balance 
    // added validation to prevent negative payments..
    @Override
    public void processPayment(double amount) {
        if (amount <= 0) {
            System.out.println("[ERROR] Invalid payment amount.");
            return;
        }
        balance -= amount;
        System.out.println("[BILLING] Foreign wire/cash payment of PHP " + amount + ". Remaining: PHP " + balance);
    }

    //----------------------------------------
    @Override
    public void applyDiscount(double percentage) {
        balance -= (7500.0 * percentage);
        System.out.println("[GRANT] Applied partner MOU discount to surcharge.");
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== EXCHANGE RECORD: " + fullName + " (" + homeUniversity + ") ===");
        System.out.println("Visa: " + visaStatus + " | Courses: " + courses + " | Due: PHP " + balance);
    }

    @Override
    public void approveClearance() {
        if (balance <= 0 && visaStatus.equalsIgnoreCase("ACTIVE")) {
            cleared = true;
            System.out.println("[CLEARANCE] Exchange student cleared for departure/exams.");
        } else {
            System.out.println("[CLEARANCE] HOLD: Check balance or visa status.");
        }
    }
}

//----------------------------------
class TeachingAssistant implements UniversityEntity, Enrollable, Billable, Salaried {
    protected String id;
    protected String fullName;
    protected String assignedCourse;
    private ArrayList<String> enrolledCourses = new ArrayList<>();
    private int units = 0;
    private double tuitionBalance = 0.0;
    protected double monthlyStipend = 18000.0;
    private boolean cleared = false;

    public TeachingAssistant(String id, String fullName, String assignedCourse) {
        this.id = id;
        this.fullName = fullName;
        this.assignedCourse = assignedCourse;
    }

    @Override
    public void updateSpecialAttribute(Scanner scanner) {
        while (true) {
            System.out.print("New Monthly Stipend: ");
            try {
                this.monthlyStipend = Double.parseDouble(scanner.nextLine().trim());
                System.out.println("Updated successfully.");
                break;
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Please enter a valid number.");
            }
        }
    }

    @Override
    public void displayBasicInformation() {
        System.out.println("[TA] " + id
        + " - " + fullName + " (Assisting: " + assignedCourse + ")");
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] Teaching Assistant " + fullName + " assigned to assist " + assignedCourse);
    }

    @Override
    public void enrollCourse(String courseCode, int u) {
        enrolledCourses.add(courseCode + " (" + u + "u)");
        units += u;
        System.out.println("[ENROLL] TA " + fullName + " enrolled in " + courseCode);
    }

    @Override
    public void dropCourse(String courseCode) {
        enrolledCourses.removeIf(c -> c.startsWith(courseCode));
        System.out.println("[DROP] TA dropped " + courseCode);
    }

    //---------------------------------------
    @Override
    public double calculateTuition() {
        tuitionBalance = (units * 2800.0) + 6000.0;
        return tuitionBalance;
    }


    // accepting negative/zero amounts, which can inflate the balance 
    // added validation to prevent negative payments..
    @Override
    public void processPayment(double amount) {
        if (amount <= 0) {
            System.out.println("[ERROR] Invalid payment amount.");
            return;
        }
        tuitionBalance -= amount;
        System.out.println("[BILLING] TA Ledger adjusted by PHP " + amount + ". Net Balance: PHP " + tuitionBalance);
    }

    //-------------------------------------
    @Override
    public double getMonthlyStipend() {
        return monthlyStipend;
    }
    //-----------------------------------------
    @Override
    public void adjustStipend(double percentage) {
        monthlyStipend += (monthlyStipend * percentage);
        System.out.println("[PAYROLL] Increased TA stipend to PHP " + monthlyStipend);
    }

    // -----------------------------------------------
    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== TA RECORD: " + fullName + " (Assisting: " + assignedCourse + ") ===");
        System.out.println("Enrolled: " + enrolledCourses + " | Tuition Due: PHP " + tuitionBalance + " | Monthly Stipend: PHP " + monthlyStipend);
    }

    @Override
    public void approveClearance() {
        if (tuitionBalance <= 0) {
            cleared = true;
            System.out.println("[CLEARANCE] TA " + fullName + " cleared.");
        } else {
            System.out.println("[CLEARANCE] HOLD: TA owes PHP " + tuitionBalance);
        }
    }
}

//-------------------------------------------
class ExternalAuditor implements UniversityEntity, Auditable, Billable, Discountable {
    protected String id;
    protected String fullName;
    protected String organization;
    private ArrayList<String> auditedCourses = new ArrayList<>();
    private double flatFeeBalance = 0.0;

    public ExternalAuditor(String id, String fullName, String organization) {
        this.id = id;
        this.fullName = fullName;
        this.organization = organization;
    }

    @Override
    public void displayBasicInformation() {
    System.out.println("[AUDITOR] " + id
        + " - " + fullName + " (" + organization + ")");
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] External Auditor " + fullName + " from " + organization);
    }

    //------------------------------------------
    @Override
    public void auditCourse(String courseCode) {
        auditedCourses.add(courseCode + " [AUDIT]");
        System.out.println("[AUDIT] Added " + courseCode + " to audit list.");
    }

    //---------------------------------------------------
    @Override
    public void dropAuditedCourse(String courseCode) {
        auditedCourses.removeIf(c -> c.startsWith(courseCode));
        System.out.println("[AUDIT] Removed " + courseCode);
    }

    //------------------------------------------
    @Override
    public double calculateTuition() {
        flatFeeBalance = auditedCourses.size() * 2000.0;
        return flatFeeBalance;
    }

    // accepting negative/zero amounts, which can inflate the balance 
    // added validation to prevent negative payments..
    @Override
    public void processPayment(double amount) {
        if (amount <= 0) {
            System.out.println("[ERROR] Invalid payment amount.");
            return;
        }
        flatFeeBalance -= amount;
        System.out.println("[BILLING] Audit fee paid: PHP " + amount + ". Remaining: PHP " + flatFeeBalance);
    }

    //---------------------------------------
    @Override
    public void applyDiscount(double percentage) {
        flatFeeBalance -= (flatFeeBalance * percentage);
        System.out.println("[BILLING] Corporate partner discount applied.");
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== CERTIFICATE OF ATTENDANCE (NO CREDIT): " + fullName + " ===");
        System.out.println("Audited Courses: " + auditedCourses);
    }

    @Override
    public void approveClearance() {
        System.out.println("[CLEARANCE] Library/Campus pass " + (flatFeeBalance <= 0 ? "ACTIVE" : "SUSPENDED"));
    }
}

public class UniversityLegacySystem {

    //------------------------------------------------
    public static ArrayList<UniversityEntity> database = new ArrayList<>();
    public static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        
        database.add(new RegularUndergrad("2026-001", "Maria Santos", "BS Information Technology"));
        database.add(new GraduateStudent("2026-002", "Juan Dela Cruz", "AI in Distributed Systems"));
        database.add(new InternationalExchangeStudent("2026-003", "Kenji Takahashi", "Tokyo Tech", "ACTIVE"));
        database.add(new TeachingAssistant("2026-004", "Elena Reyes", "CS101 - Intro to Programming"));
        database.add(new ExternalAuditor("2026-005", "Carlos Mendoza", "Department of Science and Tech"));

        boolean running = true;

        while (running) {
            System.out.println("\n=======================================================");
            System.out.println("   UNIVERSITY ENROLLMENT & BILLING SYSTEM (LEGACY v1)  ");
            System.out.println("=======================================================");
            System.out.println("1. List All Registered Records");
            System.out.println("2. Register New Person");
            System.out.println("3. Enroll Course");
            System.out.println("4. Assess Tuition / Billing & Apply Grant");
            System.out.println("5. Process Payment");
            System.out.println("6. View Official Record & Check Clearance");
            System.out.println("7. Special Administrative Update");
            System.out.println("0. Exit System");
            System.out.print("Select option: ");

            String choice = scanner.nextLine();

            // MASSIVE IF-ELSE BLOCKS & NAIVE DOWNCASTING EVERYWHERE
            switch(choice) {
                case "1":
                for (int i = 0; i < database.size(); i++) {
                   //------------------------------------
                    UniversityEntity entity = database.get(i);
                    // Naive downcasting without instanceof checks in unsafe paths or repetitive type checks 
                         System.out.print(i + ": ");
                         entity.displayBasicInformation();
                }
                break;
                
                case "2":
                    System.out.print("Type (1=Undergrad, 2=Grad, 3=Exchange, 4=TA, 5=Auditor): ");
                    String type = scanner.nextLine();
                    System.out.print("Enter ID: ");
                    String id = scanner.nextLine();
                    System.out.print("Enter Full Name: ");
                    String name = scanner.nextLine();
    
                    switch (type) {
                        case "1":
                            System.out.print("Enter Degree Program: ");
                            String prog = scanner.nextLine();
                            RegularUndergrad u = new RegularUndergrad(id, name, prog);
                            u.registerToSystem();
                            database.add(u);
                            break;
                        
                        case "2":
                            System.out.print("Enter Thesis Topic: ");
                            String topic = scanner.nextLine();
                            GraduateStudent g = new GraduateStudent(id, name, topic);
                            g.registerToSystem();
                            database.add(g);
                            break;
                        
                        case "3":
                            System.out.print("Enter Home University: ");
                            String uni = scanner.nextLine();
                            System.out.print("Enter Visa Status (ACTIVE/EXPIRED): ");
                            String visa = scanner.nextLine();
                            InternationalExchangeStudent ex = new InternationalExchangeStudent(id, name, uni, visa);
                            ex.registerToSystem();
                            database.add(ex);
                            break;
                        
                        case "4":
                            System.out.print("Enter Assigned Course to Assist: ");
                            String course = scanner.nextLine();
                            TeachingAssistant ta = new TeachingAssistant(id, name, course);
                            ta.registerToSystem();
                            database.add(ta);
                            break;
                        
                        case "5":
                            System.out.print("Enter External Organization: ");
                            String org = scanner.nextLine();
                            ExternalAuditor au = new ExternalAuditor(id, name, org);
                            au.registerToSystem();
                            database.add(au);
                            break;
                        
                        default:
                            System.out.println("[ERROR] Unknown type.");
                    }
                    break;
                    
                    //----------------------------------
                case "3":
                    UniversityEntity entity = selectEntity();
                    if (entity instanceof Enrollable enrollable) {
                        System.out.print("Course Code (e.g., IT202): ");
                        String code = scanner.nextLine();
                        System.out.print("Units: ");
                        int units = Integer.parseInt(scanner.nextLine());
                        enrollable.enrollCourse(code, units);
                    } else if (entity instanceof Auditable auditable) {
                        System.out.print("Course Code to Audit (e.g., IT202): ");
                        String code = scanner.nextLine();
                        auditable.auditCourse(code);
                    }
                    break;
                   
                //---------------------------------------------------
                case "4":
                    entity = selectEntity();
                    if (entity != null) {
                        if (entity instanceof Billable billable) {
                            System.out.println("[ASSESSMENT] Initial Tuition/Fee: PHP " + billable.calculateTuition());
                        }
                        if (entity instanceof Salaried salaried) {
                            System.out.println("[PAYROLL] Current Monthly Stipend: PHP " + salaried.getMonthlyStipend());
                        }
                        System.out.print("Apply Grant / Discount / Stipend Raise? (y/n): ");
                        if (scanner.nextLine().equalsIgnoreCase("y")) {
                            if (entity instanceof ResearchGrantEligible grantRecipient) {
                                System.out.print("Enter flat research grant in PHP: ");
                                double val = Double.parseDouble(scanner.nextLine());
                                grantRecipient.applyResearchGrant(val);
                            } else if (entity instanceof Discountable discountable) {
                                System.out.print("Enter discount rate (e.g., 0.20 for 20%): ");
                                double val = Double.parseDouble(scanner.nextLine());
                                discountable.applyDiscount(val);
                            } else if (entity instanceof Salaried salaried) {
                                System.out.print("Enter stipend raise rate (e.g., 0.10 for 10%): ");
                                double val = Double.parseDouble(scanner.nextLine());
                                salaried.adjustStipend(val);
                            }
                            if (entity instanceof Billable billable) {
                                System.out.println("[ASSESSMENT] Updated Tuition/Fee: PHP " + billable.calculateTuition());
                            }
                        }
                    }
                    break;
                
                //-------------------------------------------
                case "5":
                    entity = selectEntity();
                    if (entity instanceof Billable billable) {
                        System.out.print("Enter Payment Amount (PHP): ");
                        double amt = Double.parseDouble(scanner.nextLine());
                        billable.processPayment(amt);
                    }
                    break;
                    
                case "6":
                    entity = selectEntity(); // removed data type
                    if (entity != null) {
                        entity.issueTranscriptOrRecord();
                        entity.approveClearance();
                    }
                    break;

                    

                //-------------------------------------------------
                case "7":
                    UniversityEntity target = selectEntity();
                    if (target != null) {
                        target.updateSpecialAttribute(scanner);
                    }
                    break;
                    
                case "0":
                    running = false;
                    System.out.println("Shutting down University Legacy System...");
                    break;
                    
                default:
                    System.out.println("Invalid option.");
                } // switch case
                
        } // while running
        scanner.close();
    }

    //--------------------------------------------
    public static UniversityEntity selectEntity() {
        System.out.print("Enter Record Index (0 to " + (database.size() - 1) + "): ");
        int idx = Integer.parseInt(scanner.nextLine());
        if (idx < 0 || idx >= database.size()) {
            System.out.println("[ERROR] Invalid index.");
            return null;
        }
        return database.get(idx);
    }
}