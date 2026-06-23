import java.util.Scanner;

/* Auto-generated from a QuestLang program by the QuestLang compiler.
   Hero: Ahmed  Badge: 1221304386 */
public class MultiplicationTable {
    static Scanner __in = new Scanner(System.in);
    
    // Variables declared in the QuestLang program
    static double nn1 = 0;
    static double ii1 = 0;
    static double rr1 = 0;
    
    public static void main(String[] args) {
        System.out.print("Enter a number for its times table: ");
        nn1 = Double.parseDouble(__in.nextLine().trim());
        ii1 = 0.0;
        double __e1 = 10.0;
        for (double __j0 = 1.0; __j0 <= __e1; __j0++) {
            ii1 = (ii1 + 1.0);
            rr1 = (nn1 * ii1);
            System.out.println(fmt(nn1) + " x " + fmt(ii1) + " = " + fmt(rr1));
        }
        System.out.println("End of table.");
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
