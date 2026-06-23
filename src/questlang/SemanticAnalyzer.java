package questlang;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * SemanticAnalyzer.java  (PHASE 3: SEMANTIC ANALYSIS)
 * ---------------------------------------------------
 * Walks the AST produced by the Parser and checks the static semantic rules
 * of QuestLang. Unlike the parser (which stops at the first syntax error),
 * the analyzer collects EVERY semantic error it can find so the report can
 * show them together.
 *
 * Rules checked:
 *   1. Every variable must be declared before it is used.
 *   2. A variable name may not be declared twice.
 *   3. STAT variables are numeric and TALE variables are text; the two types
 *      may not be mixed (e.g. a text variable inside a numeric expression).
 *   4. A text assignment may use only string literals and text variables.
 *   6. TRADE needs two declared variables of the SAME type.
 *   7. PERFORM needs a previously defined TRICK.
 *   8. A TRICK may not directly perform itself (no recursion).
 *   9. Each CHOOSE has >= 1 OPTION and OPTION labels are unique.
 *  (Rules 5, 10, 11 are guaranteed by the grammar/parser and are re-checked
 *   here where useful.)
 */
public class SemanticAnalyzer {

    /** Symbol table: variable name -> its declared type. */
    private final Map<String, Ast.VarType> symbols = new HashMap<>();
    /** The set of defined trick names. */
    private final Set<String> trickNames = new HashSet<>();

    private final List<String> errors = new ArrayList<>();

    /** Name of the trick currently being analysed (for self-recursion check). */
    private String currentTrick = null;

    public List<String> getErrors() { return errors; }
    public Map<String, Ast.VarType> getSymbols() { return symbols; }

    public void analyze(Ast.Program p) {
        buildSymbolTable(p);
        collectTrickNames(p);

        // Check the body of every trick, then the main program body.
        for (Ast.TrickDef t : p.tricks) {
            currentTrick = t.name;
            checkStmts(t.body);
        }
        currentTrick = null;
        checkStmts(p.body);
    }

    // ---- Build symbol table and detect duplicate declarations (rules 1,2) --
    private void buildSymbolTable(Ast.Program p) {
        for (Ast.Decl d : p.decls) {
            if (symbols.containsKey(d.name)) {
                error(d.line, "duplicate declaration of variable '" + d.name + "'");
            } else {
                symbols.put(d.name, d.type);
            }
        }
    }

    private void collectTrickNames(Ast.Program p) {
        for (Ast.TrickDef t : p.tricks) {
            if (!trickNames.add(t.name)) {
                error(t.line, "duplicate TRICK definition '" + t.name + "'");
            }
        }
    }

    // ===============================================================
    //  Statements
    // ===============================================================
    private void checkStmts(List<Ast.Stmt> stmts) {
        for (Ast.Stmt s : stmts) checkStmt(s);
    }

    private void checkStmt(Ast.Stmt s) {
        if (s instanceof Ast.AssignNum) {
            Ast.AssignNum a = (Ast.AssignNum) s;
            requireDeclared(a.target, Ast.VarType.NUM, a.line);    // target must be numeric
            checkExpr(a.value);
        } else if (s instanceof Ast.AssignText) {
            Ast.AssignText a = (Ast.AssignText) s;
            requireDeclared(a.target, Ast.VarType.TEXT, a.line);   // target must be text
            checkTextItems(a.parts, /*allowNumericExpr=*/false);
        } else if (s instanceof Ast.GrindTimes) {
            Ast.GrindTimes g = (Ast.GrindTimes) s;
            checkExpr(g.count);
            checkStmts(g.body);
        } else if (s instanceof Ast.GrindUntil) {
            Ast.GrindUntil g = (Ast.GrindUntil) s;
            checkStmts(g.body);
            checkCond(g.until);
        } else if (s instanceof Ast.Journey) {
            Ast.Journey j = (Ast.Journey) s;
            checkExpr(j.from); checkExpr(j.to);
            checkStmts(j.body);
        } else if (s instanceof Ast.Decide) {
            Ast.Decide d = (Ast.Decide) s;
            checkCond(d.cond);
            checkStmts(d.thenBody);
            if (d.elseBody != null) checkStmts(d.elseBody);
        } else if (s instanceof Ast.Choose) {
            checkChoose((Ast.Choose) s);
        } else if (s instanceof Ast.Ask) {
            Ast.Ask a = (Ast.Ask) s;
            requireDeclaredAny(a.target, a.line);                  // numeric or text both fine
        } else if (s instanceof Ast.Say) {
            checkTextItems(((Ast.Say) s).parts, /*allowNumericExpr=*/true);
        } else if (s instanceof Ast.Trade) {
            checkTrade((Ast.Trade) s);
        } else if (s instanceof Ast.Perform) {
            checkPerform((Ast.Perform) s);
        } else if (s instanceof Ast.Draw) {
            checkExpr(((Ast.Draw) s).size);
        }
    }

    private void checkChoose(Ast.Choose c) {
        checkExpr(c.selector);
        if (c.options.isEmpty()) {
            error(c.line, "CHOOSE must contain at least one OPTION");
        }
        Set<Integer> seen = new HashSet<>();
        for (Ast.Option o : c.options) {
            if (!seen.add(o.label)) {
                error(o.line, "duplicate OPTION label " + o.label + " in CHOOSE");
            }
            checkStmts(o.body);
        }
        if (c.defaultBody != null) checkStmts(c.defaultBody);
    }

    private void checkTrade(Ast.Trade t) {
        Ast.VarType ta = requireDeclaredAny(t.a, t.line);
        Ast.VarType tb = requireDeclaredAny(t.b, t.line);
        if (ta != null && tb != null && ta != tb) {
            error(t.line, "TRADE requires two variables of the same type, "
                    + "but '" + t.a + "' and '" + t.b + "' differ");
        }
    }

    private void checkPerform(Ast.Perform p) {
        if (!trickNames.contains(p.name)) {
            error(p.line, "PERFORM refers to undefined trick '" + p.name + "'");
        } else if (p.name.equals(currentTrick)) {
            error(p.line, "trick '" + p.name + "' cannot PERFORM itself (recursion is not allowed)");
        }
    }

    // ===============================================================
    //  Text items
    // ===============================================================
    private void checkTextItems(List<Ast.TextItem> parts, boolean allowNumericExpr) {
        for (Ast.TextItem item : parts) {
            if (item instanceof Ast.TextLiteral) {
                // always valid
            } else if (item instanceof Ast.TextVarRef) {
                Ast.TextVarRef v = (Ast.TextVarRef) item;
                Ast.VarType t = lookup(v.name, v.line);
                if (t == Ast.VarType.NUM) {
                    // a numeric variable appearing in a text position
                    if (!allowNumericExpr) {
                        error(v.line, "type mismatch: numeric variable '" + v.name
                                + "' cannot be used in a text assignment");
                    }
                    // (in SAY a numeric value is allowed)
                }
            } else if (item instanceof Ast.TextExprItem) {
                if (!allowNumericExpr) {
                    error(item.line, "type mismatch: a numeric expression is not allowed "
                            + "in a text assignment (use SAY to print numbers)");
                }
                checkExpr(((Ast.TextExprItem) item).expr);
            }
        }
    }

    // ===============================================================
    //  Numeric expressions  (also enforces the STAT/TALE type rule)
    // ===============================================================
    private void checkExpr(Ast.Expr e) {
        if (e instanceof Ast.NumLit || e instanceof Ast.PiConst) {
            // literals are always numeric
        } else if (e instanceof Ast.VarRef) {
            Ast.VarRef v = (Ast.VarRef) e;
            Ast.VarType t = lookup(v.name, v.line);
            if (t == Ast.VarType.TEXT) {
                error(v.line, "type mismatch: text variable '" + v.name
                        + "' cannot be used in a numeric expression");
            }
        } else if (e instanceof Ast.BinOp) {
            Ast.BinOp b = (Ast.BinOp) e;
            checkExpr(b.left); checkExpr(b.right);
        } else if (e instanceof Ast.BuiltinCall) {
            for (Ast.Expr a : ((Ast.BuiltinCall) e).args) checkExpr(a);
        }
    }

    // ===============================================================
    //  Conditions
    // ===============================================================
    private void checkCond(Ast.Cond c) {
        if (c instanceof Ast.Relation) {
            Ast.Relation r = (Ast.Relation) c;
            checkExpr(r.left); checkExpr(r.right);
        } else if (c instanceof Ast.LogicalBin) {
            Ast.LogicalBin lb = (Ast.LogicalBin) c;
            checkCond(lb.left); checkCond(lb.right);
        } else if (c instanceof Ast.NotCond) {
            checkCond(((Ast.NotCond) c).inner);
        }
    }

    // ===============================================================
    //  Symbol-table helpers
    // ===============================================================
    /** Look up a variable; report if undeclared. Returns its type or null. */
    private Ast.VarType lookup(String name, int line) {
        Ast.VarType t = symbols.get(name);
        if (t == null) {
            error(line, "use of undeclared variable '" + name + "'");
        }
        return t;
    }

    /** Require the variable to be declared with a specific type. */
    private void requireDeclared(String name, Ast.VarType expected, int line) {
        Ast.VarType t = symbols.get(name);
        if (t == null) {
            error(line, "use of undeclared variable '" + name + "'");
        } else if (t != expected) {
            error(line, "type mismatch: variable '" + name + "' is "
                    + (t == Ast.VarType.NUM ? "numeric" : "text")
                    + " but a " + (expected == Ast.VarType.NUM ? "numeric" : "text")
                    + " variable was expected here");
        }
    }

    /** Require the variable to be declared (any type). Returns its type. */
    private Ast.VarType requireDeclaredAny(String name, int line) {
        return lookup(name, line);
    }

    private void error(int line, String msg) {
        errors.add("Semantic error (line " + line + "): " + msg);
    }
}
