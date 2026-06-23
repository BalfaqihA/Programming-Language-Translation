import java.util.Scanner;


public class SimpleCalculator {
    static Scanner __in = new Scanner(System.in);
    
    // Variables declared in the QuestLang program
    static double aa1 = 0;
    static double bb1 = 0;
    static double cc1 = 0;
    
    public static void main(String[] args) {
        System.out.print("Enter the first number: ");
        aa1 = Double.parseDouble(__in.nextLine().trim());
        System.out.print("Enter the second number: ");
        bb1 = Double.parseDouble(__in.nextLine().trim());
        cc1 = (aa1 + bb1);
        System.out.println("Sum        = " + fmt(cc1));
        cc1 = (aa1 - bb1);
        System.out.println("Difference = " + fmt(cc1));
        cc1 = (aa1 * bb1);
        System.out.println("Product    = " + fmt(cc1));
        if ((bb1 != 0.0)) {
            cc1 = (aa1 / bb1);
            System.out.println("Quotient   = " + fmt(cc1));
        } else {
            System.out.println("Quotient   = cannot divide by zero");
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
