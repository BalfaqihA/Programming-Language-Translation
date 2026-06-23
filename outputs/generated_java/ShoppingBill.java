import java.util.Scanner;

/* Auto-generated from a QuestLang program by the QuestLang compiler.
   Hero: Ahmed */
public class ShoppingBill {
    static Scanner __in = new Scanner(System.in);
    
    // Variables declared in the QuestLang program
    static double nn1 = 0;
    static double ii1 = 0;
    static double pr1 = 0;
    static double tt1 = 0;
    static double dd1 = 0;
    static String ms$ = "";
    
    public static void main(String[] args) {
        ms$ = "Thank you for shopping with QuestMart!";
        tt1 = 0.0;
        ii1 = 0.0;
        System.out.print("How many items are you buying? ");
        nn1 = Double.parseDouble(__in.nextLine().trim());
        int __t0 = (int)(nn1);
        for (int __i1 = 0; __i1 < __t0; __i1++) {
            ii1 = (ii1 + 1.0);
            System.out.print("Enter the price of the item: ");
            pr1 = Double.parseDouble(__in.nextLine().trim());
            tt1 = (tt1 + pr1);
        }
        System.out.println("Subtotal     = " + fmt(tt1));
        if ((tt1 >= 100.0)) {
            dd1 = (tt1 * 0.1);
            System.out.println("Discount 10% = " + fmt(dd1));
            tt1 = (tt1 - dd1);
        } else {
            System.out.println("Discount 10% = 0 (spend 100 or more to qualify)");
        }
        System.out.println("Total to pay = " + fmt(tt1));
        System.out.println(ms$);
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
