import java.util.Scanner;

/* Auto-generated from a QuestLang program by the QuestLang compiler.
   Hero: Sulaiman  Badge: 7 */
public class HeroAdventure {
    static Scanner __in = new Scanner(System.in);
    
    // Variables declared in the QuestLang program
    static double aa1 = 0;
    static double bb1 = 0;
    static double cc1 = 0;
    static double hp1 = 0;
    static String nm$ = "";
    
    // TRICK banner
    static void trick_banner() {
        drawStar((int)(12.0));
        System.out.println("===  QUEST  STATS  ===");
        drawStar((int)(12.0));
    }
    
    public static void main(String[] args) {
        nm$ = "Aragorn";
        trick_banner();
        System.out.println("Name: " + nm$);
        aa1 = 16.0;
        bb1 = 9.0;
        cc1 = Math.sqrt(aa1);
        System.out.println("Square root of " + fmt(aa1) + " = " + fmt(cc1));
        System.out.println("Bigger of " + fmt(aa1) + " and " + fmt(bb1) + " = " + fmt(Math.max(aa1, bb1)));
        hp1 = (double) luck(1.0, 6.0);
        System.out.println("You rolled a dice: " + fmt(hp1));
        aa1 = 3.0;
        bb1 = 8.0;
        System.out.println("Before trade: aa1=" + fmt(aa1) + " bb1=" + fmt(bb1));
        { double __tmp0 = aa1; aa1 = bb1; bb1 = __tmp0; }
        System.out.println("After  trade: aa1=" + fmt(aa1) + " bb1=" + fmt(bb1));
        cc1 = 3.0;
        do {
            System.out.println("Countdown: " + fmt(cc1));
            cc1 = (cc1 - 1.0);
        } while (!((cc1 < 1.0)));
        int __s1 = (int)(hp1);
        if (__s1 == 1) {
            System.out.println("Dice says: a lonely one.");
        } else if (__s1 == 6) {
            System.out.println("Dice says: lucky six!");
        } else {
            System.out.println("Dice says: a fine roll.");
        }
        drawTriangle((int)(4.0));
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
