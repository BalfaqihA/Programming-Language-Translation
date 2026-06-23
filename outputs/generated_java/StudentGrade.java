import java.util.Scanner;

/* Auto-generated from a QuestLang program by the QuestLang compiler.
   Hero: Khaled */
public class StudentGrade {
    static Scanner __in = new Scanner(System.in);
    
    // Variables declared in the QuestLang program
    static double mk1 = 0;
    static String gr$ = "";
    
    public static void main(String[] args) {
        System.out.print("Enter the student mark (0-100): ");
        mk1 = Double.parseDouble(__in.nextLine().trim());
        if ((mk1 >= 90.0)) {
            gr$ = "A";
        } else {
            if ((mk1 >= 80.0)) {
                gr$ = "B";
            } else {
                if ((mk1 >= 70.0)) {
                    gr$ = "C";
                } else {
                    if ((mk1 >= 50.0)) {
                        gr$ = "D";
                    } else {
                        gr$ = "F";
                    }
                }
            }
        }
        System.out.println("Grade  = " + gr$);
        if (((mk1 >= 50.0) && (mk1 <= 100.0))) {
            System.out.println("Status = PASS");
        } else {
            System.out.println("Status = FAIL");
        }
    }
    
    // ---- runtime helpers used by the generated program ----
    /** Print whole numbers without a trailing .0 */
    static String fmt(double v) {
        if (v == Math.floor(v) && !Double.isInfinite(v)) return String.valueOf((long) v);
        return String.valueOf(v);
    }
    
    /** LUCK(a,b): a random integer between a and b (inclusive). */
    static int luck(double a, double b) {
        int lo = (int) Math.min(a, b);
        int hi = (int) Math.max(a, b);
        return lo + (int)(Math.random() * (hi - lo + 1));
    }
    
    static void drawStar(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append("*");
        System.out.println(sb.toString());
    }
    
    static void drawBox(int n) {
        for (int r = 0; r < n; r++) {
            StringBuilder sb = new StringBuilder();
            for (int col = 0; col < n; col++) sb.append("*");
            System.out.println(sb.toString());
        }
    }
    
    static void drawTriangle(int n) {
        for (int r = 1; r <= n; r++) {
            StringBuilder sb = new StringBuilder();
            for (int col = 0; col < r; col++) sb.append("*");
            System.out.println(sb.toString());
        }
    }
}
