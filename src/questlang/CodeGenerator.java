package questlang;

import java.util.Map;

/**
 * CodeGenerator.java  (PHASE 4: CODE GENERATION)
 * ----------------------------------------------
 * Walks the (already validated) AST and emits an equivalent, ready-to-compile
 * Java program as a String. The generated program:
 *
 *   - declares every QuestLang variable as a static field
 *       STAT numeric  -> double      (QuestLang ids such as aa1 are legal Java)
 *       TALE text      -> String     ('$' is also a legal Java identifier char)
 *   - turns each TRICK into a static method  trick_<name>()
 *   - emits the main program body inside main()
 *   - provides small helper methods (fmt, luck, draw*) used by the program
 *
 * Numbers print cleanly: the fmt() helper drops the ".0" from whole numbers,
 * so SAY 5 prints "5" rather than "5.0".
 */
public class CodeGenerator {

    private final StringBuilder out = new StringBuilder();
    private int indent = 0;
    private int tempCounter = 0;                 // makes loop variables unique
    private Map<String, Ast.VarType> symbols;    // variable -> type (for TRADE)

    /** Generate a full Java source file for the given program and class name. */
    public String generate(Ast.Program program, String className,
                           Map<String, Ast.VarType> symbols) {
        this.symbols = symbols;

        line("import java.util.Scanner;");
        line("");
        line("/* Auto-generated from a QuestLang program by the QuestLang compiler.");
        line("   Hero: " + program.heroName + (program.badge != null ? "  Badge: " + program.badge : "") + " */");
        line("public class " + className + " {");
        indent++;

        line("static Scanner __in = new Scanner(System.in);");
        line("");

        // --- variable declarations ---
        line("// Variables declared in the QuestLang program");
        for (Ast.Decl d : program.decls) {
            if (d.type == Ast.VarType.NUM) {
                line("static double " + d.name + " = 0;");
            } else {
                line("static String " + d.name + " = \"\";");
            }
        }
        line("");

        // --- tricks become static methods ---
        for (Ast.TrickDef t : program.tricks) {
            line("// TRICK " + t.name);
            line("static void trick_" + t.name + "() {");
            indent++;
            genStmts(t.body);
            indent--;
            line("}");
            line("");
        }

        // --- main method ---
        line("public static void main(String[] args) {");
        indent++;
        genStmts(program.body);
        indent--;
        line("}");
        line("");

        // --- helper methods ---
        emitHelpers();

        indent--;
        line("}");
        return out.toString();
    }

    // ===============================================================
    //  Statements
    // ===============================================================
    private void genStmts(java.util.List<Ast.Stmt> stmts) {
        for (Ast.Stmt s : stmts) genStmt(s);
    }

    private void genStmt(Ast.Stmt s) {
        if (s instanceof Ast.AssignNum) {
            Ast.AssignNum a = (Ast.AssignNum) s;
            line(a.target + " = " + genExpr(a.value) + ";");

        } else if (s instanceof Ast.AssignText) {
            Ast.AssignText a = (Ast.AssignText) s;
            line(a.target + " = " + genTextConcat(a.parts) + ";");

        } else if (s instanceof Ast.GrindTimes) {
            Ast.GrindTimes g = (Ast.GrindTimes) s;
            String t = "__t" + (tempCounter++);
            String i = "__i" + (tempCounter++);
            line("int " + t + " = (int)(" + genExpr(g.count) + ");");
            line("for (int " + i + " = 0; " + i + " < " + t + "; " + i + "++) {");
            indent++; genStmts(g.body); indent--;
            line("}");

        } else if (s instanceof Ast.GrindUntil) {
            Ast.GrindUntil g = (Ast.GrindUntil) s;
            // Repeat the body, then stop once the UNTIL condition becomes true.
            line("do {");
            indent++; genStmts(g.body); indent--;
            line("} while (!(" + genCond(g.until) + "));");

        } else if (s instanceof Ast.Journey) {
            Ast.Journey j = (Ast.Journey) s;
            String c = "__j" + (tempCounter++);
            String e = "__e" + (tempCounter++);
            line("double " + e + " = " + genExpr(j.to) + ";");
            line("for (double " + c + " = " + genExpr(j.from) + "; " + c + " <= " + e + "; " + c + "++) {");
            indent++; genStmts(j.body); indent--;
            line("}");

        } else if (s instanceof Ast.Decide) {
            Ast.Decide d = (Ast.Decide) s;
            line("if (" + genCond(d.cond) + ") {");
            indent++; genStmts(d.thenBody); indent--;
            if (d.elseBody != null) {
                line("} else {");
                indent++; genStmts(d.elseBody); indent--;
            }
            line("}");

        } else if (s instanceof Ast.Choose) {
            genChoose((Ast.Choose) s);

        } else if (s instanceof Ast.Ask) {
            Ast.Ask a = (Ast.Ask) s;
            line("System.out.print(" + javaString(a.prompt) + ");");
            if (isNumeric(a.target)) {
                line(a.target + " = Double.parseDouble(__in.nextLine().trim());");
            } else {
                line(a.target + " = __in.nextLine();");
            }

        } else if (s instanceof Ast.Say) {
            line("System.out.println(" + genSay(((Ast.Say) s).parts) + ");");

        } else if (s instanceof Ast.Trade) {
            genTrade((Ast.Trade) s);

        } else if (s instanceof Ast.Perform) {
            line("trick_" + ((Ast.Perform) s).name + "();");

        } else if (s instanceof Ast.Draw) {
            Ast.Draw d = (Ast.Draw) s;
            String fn = d.shape.equals("STAR") ? "drawStar"
                      : d.shape.equals("BOX")  ? "drawBox" : "drawTriangle";
            line(fn + "((int)(" + genExpr(d.size) + "));");
        }
    }

    private void genChoose(Ast.Choose c) {
        String sel = "__s" + (tempCounter++);
        line("int " + sel + " = (int)(" + genExpr(c.selector) + ");");
        boolean first = true;
        for (Ast.Option o : c.options) {
            String head = (first ? "if" : "} else if") + " (" + sel + " == " + o.label + ") {";
            line(head);
            indent++; genStmts(o.body); indent--;
            first = false;
        }
        if (c.defaultBody != null) {
            line("} else {");
            indent++; genStmts(c.defaultBody); indent--;
        }
        line("}");
    }

    private void genTrade(Ast.Trade t) {
        String tmp = "__tmp" + (tempCounter++);
        String type = (symbols.get(t.a) == Ast.VarType.TEXT) ? "String" : "double";
        line("{ " + type + " " + tmp + " = " + t.a + "; " + t.a + " = " + t.b + "; " + t.b + " = " + tmp + "; }");
    }

    // ===============================================================
    //  SAY / text concatenation
    // ===============================================================
    /** SAY may mix literals, text variables and numeric expressions. */
    private String genSay(java.util.List<Ast.TextItem> parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) sb.append(" + ");
            Ast.TextItem item = parts.get(i);
            if (item instanceof Ast.TextLiteral) {
                sb.append(javaString(((Ast.TextLiteral) item).value));
            } else if (item instanceof Ast.TextVarRef) {
                Ast.TextVarRef v = (Ast.TextVarRef) item;
                // A numeric variable used in SAY is printed via fmt().
                sb.append(isNumeric(v.name) ? "fmt(" + v.name + ")" : v.name);
            } else {
                sb.append("fmt(" + genExpr(((Ast.TextExprItem) item).expr) + ")");
            }
        }
        return sb.toString();
    }

    /** Text assignment uses only literals and text variables. */
    private String genTextConcat(java.util.List<Ast.TextItem> parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) sb.append(" + ");
            Ast.TextItem item = parts.get(i);
            if (item instanceof Ast.TextLiteral) {
                sb.append(javaString(((Ast.TextLiteral) item).value));
            } else if (item instanceof Ast.TextVarRef) {
                sb.append(((Ast.TextVarRef) item).name);
            }
        }
        return sb.toString();
    }

    // ===============================================================
    //  Numeric expressions
    // ===============================================================
    private String genExpr(Ast.Expr e) {
        if (e instanceof Ast.NumLit) {
            String t = ((Ast.NumLit) e).text;
            // Emit integer literals as doubles so "/" is real division.
            return t.contains(".") ? t : t + ".0";
        }
        if (e instanceof Ast.PiConst) {
            return "Math.PI";
        }
        if (e instanceof Ast.VarRef) {
            return ((Ast.VarRef) e).name;
        }
        if (e instanceof Ast.BinOp) {
            Ast.BinOp b = (Ast.BinOp) e;
            return "(" + genExpr(b.left) + " " + b.op + " " + genExpr(b.right) + ")";
        }
        if (e instanceof Ast.BuiltinCall) {
            Ast.BuiltinCall c = (Ast.BuiltinCall) e;
            switch (c.name) {
                case "ROOT":    return "Math.sqrt(" + genExpr(c.args.get(0)) + ")";
                case "ROUND":   return "(double) Math.round(" + genExpr(c.args.get(0)) + ")";
                case "ABS":     return "Math.abs(" + genExpr(c.args.get(0)) + ")";
                case "BIGGER":  return "Math.max(" + genExpr(c.args.get(0)) + ", " + genExpr(c.args.get(1)) + ")";
                case "SMALLER": return "Math.min(" + genExpr(c.args.get(0)) + ", " + genExpr(c.args.get(1)) + ")";
                case "LUCK":    return "(double) luck(" + genExpr(c.args.get(0)) + ", " + genExpr(c.args.get(1)) + ")";
            }
        }
        return "0"; // unreachable for a validated AST
    }

    // ===============================================================
    //  Conditions
    // ===============================================================
    private String genCond(Ast.Cond c) {
        if (c instanceof Ast.Relation) {
            Ast.Relation r = (Ast.Relation) c;
            String op = r.op.equals("==") ? "==" : r.op.equals("<>") ? "!=" : r.op;
            return "(" + genExpr(r.left) + " " + op + " " + genExpr(r.right) + ")";
        }
        if (c instanceof Ast.LogicalBin) {
            Ast.LogicalBin lb = (Ast.LogicalBin) c;
            String op = lb.op.equals("AND") ? "&&" : "||";
            return "(" + genCond(lb.left) + " " + op + " " + genCond(lb.right) + ")";
        }
        if (c instanceof Ast.NotCond) {
            return "(!" + genCond(((Ast.NotCond) c).inner) + ")";
        }
        return "true";
    }

    // ===============================================================
    //  Helper methods emitted into every generated program
    // ===============================================================
    private void emitHelpers() {
        line("// ---- runtime helpers used by the generated program ----");
        line("/** Print whole numbers without a trailing .0 */");
        line("static String fmt(double v) {");
        indent++;
        line("if (v == Math.floor(v) && !Double.isInfinite(v)) return String.valueOf((long) v);");
        line("return String.valueOf(v);");
        indent--; line("}");
        line("");
        line("/** LUCK(a,b): a random integer between a and b (inclusive). */");
        line("static int luck(double a, double b) {");
        indent++;
        line("int lo = (int) Math.min(a, b);");
        line("int hi = (int) Math.max(a, b);");
        line("return lo + (int)(Math.random() * (hi - lo + 1));");
        indent--; line("}");
        line("");
        line("static void drawStar(int n) {");
        indent++;
        line("StringBuilder sb = new StringBuilder();");
        line("for (int i = 0; i < n; i++) sb.append(\"*\");");
        line("System.out.println(sb.toString());");
        indent--; line("}");
        line("");
        line("static void drawBox(int n) {");
        indent++;
        line("for (int r = 0; r < n; r++) {");
        indent++;
        line("StringBuilder sb = new StringBuilder();");
        line("for (int col = 0; col < n; col++) sb.append(\"*\");");
        line("System.out.println(sb.toString());");
        indent--; line("}");
        indent--; line("}");
        line("");
        line("static void drawTriangle(int n) {");
        indent++;
        line("for (int r = 1; r <= n; r++) {");
        indent++;
        line("StringBuilder sb = new StringBuilder();");
        line("for (int col = 0; col < r; col++) sb.append(\"*\");");
        line("System.out.println(sb.toString());");
        indent--; line("}");
        indent--; line("}");
    }

    // ===============================================================
    //  Small utilities
    // ===============================================================
    private boolean isNumeric(String name) {
        return symbols.get(name) == Ast.VarType.NUM;
    }

    /** Turn a QuestLang text literal into a safe Java string literal. */
    private String javaString(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '\\': sb.append("\\\\"); break;
                case '"':  sb.append("\\\""); break;
                case '\t': sb.append("\\t");  break;
                default:   sb.append(c);
            }
        }
        sb.append("\"");
        return sb.toString();
    }

    /** Append one line of generated code at the current indentation. */
    private void line(String text) {
        for (int i = 0; i < indent; i++) out.append("    ");
        out.append(text).append("\n");
    }
}
