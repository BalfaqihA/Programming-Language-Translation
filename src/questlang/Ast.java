package questlang;

import java.util.List;

/**
 * Ast.java
 * --------
 * Abstract Syntax Tree (AST) node definitions for QuestLang.
 *
 * The Parser builds a tree of these nodes from the token stream.
 * The SemanticAnalyzer then walks the tree to check meaning,
 * and finally the CodeGenerator walks the same tree to emit Java.
 *
 * Keeping every node small and public makes the three later phases
 * very easy to read and to explain in the report.
 */
public final class Ast {

    private Ast() { }

    // ===============================================================
    //  Top-level program
    // ===============================================================
    public static class Program {
        public String heroName;
        public String badge;             // may be null (BADGE is optional)
        public List<Decl> decls;
        public List<TrickDef> tricks;
        public List<Stmt> body;
    }

    /** One variable declaration (its kind tells numeric vs text). */
    public static class Decl {
        public String name;              // e.g. aa1 or ms$
        public VarType type;             // NUM or TEXT
        public int line;
        public Decl(String name, VarType type, int line) {
            this.name = name; this.type = type; this.line = line;
        }
    }

    public enum VarType { NUM, TEXT }

    /** A reusable named block: DEFINE TRICK name ... ENDTRICK. */
    public static class TrickDef {
        public String name;
        public List<Stmt> body;
        public int line;
    }

    // ===============================================================
    //  Statements
    // ===============================================================
    public abstract static class Stmt { public int line; }

    /** Numeric assignment:  num-id = expr */
    public static class AssignNum extends Stmt {
        public String target; public Expr value;
    }

    /** Text assignment:  text-id = text-item { & text-item } */
    public static class AssignText extends Stmt {
        public String target; public List<TextItem> parts;
    }

    /** GRIND expr TIMES ... ENDGRIND */
    public static class GrindTimes extends Stmt {
        public Expr count; public List<Stmt> body;
    }

    /** GRIND ... UNTIL condition */
    public static class GrindUntil extends Stmt {
        public List<Stmt> body; public Cond until;
    }

    /** JOURNEY FROM expr TO expr ... ENDJOURNEY */
    public static class Journey extends Stmt {
        public Expr from; public Expr to; public List<Stmt> body;
    }

    /** DECIDE condition ... [ OTHERWISE ... ] ENDDECIDE */
    public static class Decide extends Stmt {
        public Cond cond; public List<Stmt> thenBody; public List<Stmt> elseBody; // else may be null
    }

    /** CHOOSE expr OPTION n: ... [ OTHERWISE ... ] ENDCHOOSE */
    public static class Choose extends Stmt {
        public Expr selector; public List<Option> options; public List<Stmt> defaultBody; // may be null
    }
    public static class Option {
        public int label; public List<Stmt> body; public int line;
    }

    /** ASK "prompt", id */
    public static class Ask extends Stmt {
        public String prompt; public String target;
    }

    /** SAY text-expr */
    public static class Say extends Stmt {
        public List<TextItem> parts;
    }

    /** TRADE id, id */
    public static class Trade extends Stmt {
        public String a; public String b;
    }

    /** PERFORM trickName */
    public static class Perform extends Stmt {
        public String name;
    }

    /** DRAW shape expr */
    public static class Draw extends Stmt {
        public String shape;             // STAR / BOX / TRIANGLE
        public Expr size;
    }

    // ===============================================================
    //  Text items (used by SAY and by text assignment)
    // ===============================================================
    public abstract static class TextItem { public int line; }

    /** A quoted string literal. */
    public static class TextLiteral extends TextItem { public String value; }

    /** A text variable reference (aa$). */
    public static class TextVarRef extends TextItem { public String name; }

    /** A numeric expression printed as text (only allowed in SAY). */
    public static class TextExprItem extends TextItem { public Expr expr; }

    // ===============================================================
    //  Numeric expressions
    // ===============================================================
    public abstract static class Expr { public int line; }

    public static class NumLit extends Expr { public String text; }    // raw literal, e.g. "12" or "3.14"

    public static class PiConst extends Expr { }

    /** A variable used inside a numeric expression. The lexical kind is kept
     *  so the semantic analyzer can flag a text variable used where a number
     *  is expected (a STAT/TALE type mismatch). */
    public static class VarRef extends Expr {
        public String name; public boolean lexicalText;  // true if it was a text-id (aa$)
    }

    public static class BinOp extends Expr {
        public String op;                // + - * /
        public Expr left, right;
    }

    public static class BuiltinCall extends Expr {
        public String name;              // LUCK ROOT ROUND ABS BIGGER SMALLER
        public List<Expr> args;
    }

    // ===============================================================
    //  Conditions
    // ===============================================================
    public abstract static class Cond { public int line; }

    public static class Relation extends Cond {
        public Expr left, right; public String op;   // == <> < > <= >=
    }

    public static class LogicalBin extends Cond {
        public String op;                // AND / OR
        public Cond left, right;
    }

    public static class NotCond extends Cond { public Cond inner; }
}
