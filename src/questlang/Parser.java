package questlang;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Parser.java  (PHASE 2: SYNTAX ANALYSIS)
 * ---------------------------------------
 * A hand-written recursive-descent parser that follows the QuestLang EBNF
 * grammar exactly. It consumes the token list from the Lexer and builds an
 * Abstract Syntax Tree (Ast.Program).
 *
 * Error handling:
 *   When the tokens do not match the grammar a ParseException is thrown that
 *   carries a clear message AND the line number, e.g.
 *       Syntax error (line 7): expected 'THEEND' but found 'SAY'
 *
 * A couple of grammar points need one token of "look-ahead with backtracking":
 *   - GRIND has two forms (TIMES vs UNTIL)
 *   - a '(' may begin either a grouped condition or a grouped expression
 * Because the whole token list is available, backtracking is just resetting
 * the current position, which keeps the code simple and reliable.
 */
public class Parser {

    /** Thrown for any syntax error; the message already contains the line. */
    public static class ParseException extends RuntimeException {
        public ParseException(String message) { super(message); }
    }

    private final List<Token> tokens;
    private int pos = 0;

    // Keywords that can start a statement.
    private static final List<String> STMT_STARTERS = Arrays.asList(
        "GRIND", "JOURNEY", "DECIDE", "CHOOSE", "ASK", "SAY", "TRADE", "PERFORM", "DRAW");

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    // ===============================================================
    //  <program> ::= <id-section> <decl-section> { <trick-def> }
    //                <stmt-list> "THEEND"
    // ===============================================================
    public Ast.Program parseProgram() {
        Ast.Program p = new Ast.Program();

        parseIdSection(p);
        p.decls  = parseDeclSection();
        p.tricks = parseTricks();
        p.body   = parseStmtList("THEEND");

        expectKeyword("THEEND");
        if (peek().type != Token.Type.EOF) {
            throw err("unexpected token '" + peek().lexeme + "' after THEEND");
        }
        return p;
    }

    // <id-section> ::= "HERO" <name> [ "BADGE" <integer> ]
    private void parseIdSection(Ast.Program p) {
        expectKeyword("HERO");
        if (peek().type != Token.Type.NAME) {
            throw err("expected a hero name (letters only) after HERO");
        }
        p.heroName = advance().lexeme;

        if (peekIsKeyword("BADGE")) {
            advance();
            if (peek().type != Token.Type.NUMBER || peek().lexeme.contains(".")) {
                throw err("expected an integer badge number after BADGE");
            }
            p.badge = advance().lexeme;
        }
    }

    // <decl-section> ::= <decl> { <decl> }            (at least one declaration)
    private List<Ast.Decl> parseDeclSection() {
        List<Ast.Decl> decls = new ArrayList<>();
        if (!peekIsKeyword("STAT") && !peekIsKeyword("TALE")) {
            throw err("expected at least one declaration (STAT or TALE)");
        }
        while (peekIsKeyword("STAT") || peekIsKeyword("TALE")) {
            parseDecl(decls);
        }
        return decls;
    }

    // <decl> ::= "STAT" <num-id-list> | "TALE" <text-id-list>
    private void parseDecl(List<Ast.Decl> decls) {
        if (peekIsKeyword("STAT")) {
            advance();
            decls.add(numIdDecl());
            while (peekIsPunct(",")) { advance(); decls.add(numIdDecl()); }
        } else {
            advance(); // TALE
            decls.add(textIdDecl());
            while (peekIsPunct(",")) { advance(); decls.add(textIdDecl()); }
        }
    }

    private Ast.Decl numIdDecl() {
        Token t = peek();
        if (t.type != Token.Type.NUM_ID) {
            throw err("expected a numeric identifier (2 letters + 1 digit, e.g. aa1)");
        }
        advance();
        return new Ast.Decl(t.lexeme, Ast.VarType.NUM, t.line);
    }

    private Ast.Decl textIdDecl() {
        Token t = peek();
        if (t.type != Token.Type.TEXT_ID) {
            throw err("expected a text identifier (2 letters + '$', e.g. aa$)");
        }
        advance();
        return new Ast.Decl(t.lexeme, Ast.VarType.TEXT, t.line);
    }

    // { <trick-def> }
    private List<Ast.TrickDef> parseTricks() {
        List<Ast.TrickDef> tricks = new ArrayList<>();
        while (peekIsKeyword("DEFINE")) {
            tricks.add(parseTrickDef());
        }
        return tricks;
    }

    // <trick-def> ::= "DEFINE" "TRICK" <name> <stmt-list> "ENDTRICK"
    private Ast.TrickDef parseTrickDef() {
        Ast.TrickDef td = new Ast.TrickDef();
        td.line = peek().line;
        expectKeyword("DEFINE");
        expectKeyword("TRICK");
        if (peek().type != Token.Type.NAME) {
            throw err("expected a trick name (letters only) after DEFINE TRICK");
        }
        td.name = advance().lexeme;
        td.body = parseStmtList("ENDTRICK");
        expectKeyword("ENDTRICK");
        return td;
    }

    // ===============================================================
    //  <stmt-list> ::= <stmt> { <stmt> }   (must contain >= 1 statement)
    // ===============================================================
    private List<Ast.Stmt> parseStmtList(String whatCloses) {
        List<Ast.Stmt> list = new ArrayList<>();
        if (!isStmtStart()) {
            throw err("expected at least one statement before '" + whatCloses + "'");
        }
        while (isStmtStart()) {
            list.add(parseStmt());
        }
        return list;
    }

    private boolean isStmtStart() {
        Token t = peek();
        if (t.type == Token.Type.NUM_ID || t.type == Token.Type.TEXT_ID) return true;
        return t.type == Token.Type.KEYWORD && STMT_STARTERS.contains(t.lexeme);
    }

    private Ast.Stmt parseStmt() {
        Token t = peek();
        if (t.type == Token.Type.NUM_ID || t.type == Token.Type.TEXT_ID) return parseAssignment();
        switch (t.lexeme) {
            case "GRIND":   return parseGrind();
            case "JOURNEY": return parseJourney();
            case "DECIDE":  return parseDecide();
            case "CHOOSE":  return parseChoose();
            case "ASK":     return parseAsk();
            case "SAY":     return parseSay();
            case "TRADE":   return parseTrade();
            case "PERFORM": return parsePerform();
            case "DRAW":    return parseDraw();
            default:        throw err("unexpected token '" + t.lexeme + "'");
        }
    }

    // <assignment> ::= <num-id> "=" <expr> | <text-id> "=" <text-assign-expr>
    private Ast.Stmt parseAssignment() {
        Token id = advance();
        int line = id.line;
        expectPunct("=");
        if (id.type == Token.Type.NUM_ID) {
            Ast.AssignNum a = new Ast.AssignNum();
            a.line = line; a.target = id.lexeme; a.value = parseExpr();
            return a;
        } else {
            Ast.AssignText a = new Ast.AssignText();
            a.line = line; a.target = id.lexeme; a.parts = parseTextAssignExpr();
            return a;
        }
    }

    // <loop> first form(s): GRIND
    private Ast.Stmt parseGrind() {
        int line = peek().line;
        expectKeyword("GRIND");

        // Try the fixed-count form:  expr TIMES ... ENDGRIND
        int save = pos;
        try {
            Ast.Expr count = parseExpr();
            if (peekIsKeyword("TIMES")) {
                advance();
                Ast.GrindTimes g = new Ast.GrindTimes();
                g.line = line; g.count = count;
                g.body = parseStmtList("ENDGRIND");
                expectKeyword("ENDGRIND");
                return g;
            }
            throw err("expected TIMES");           // not the TIMES form -> backtrack
        } catch (ParseException ex) {
            pos = save;                             // restore and try the UNTIL form
        }

        // Condition-controlled form:  ... UNTIL condition
        Ast.GrindUntil g = new Ast.GrindUntil();
        g.line = line;
        g.body = parseStmtList("UNTIL");
        expectKeyword("UNTIL");
        g.until = parseCondition();
        return g;
    }

    // JOURNEY FROM expr TO expr ... ENDJOURNEY
    private Ast.Stmt parseJourney() {
        Ast.Journey j = new Ast.Journey();
        j.line = peek().line;
        expectKeyword("JOURNEY");
        expectKeyword("FROM");
        j.from = parseExpr();
        expectKeyword("TO");
        j.to = parseExpr();
        j.body = parseStmtList("ENDJOURNEY");
        expectKeyword("ENDJOURNEY");
        return j;
    }

    // DECIDE condition ... [ OTHERWISE ... ] ENDDECIDE
    private Ast.Stmt parseDecide() {
        Ast.Decide d = new Ast.Decide();
        d.line = peek().line;
        expectKeyword("DECIDE");
        d.cond = parseCondition();
        d.thenBody = parseStmtList("OTHERWISE/ENDDECIDE");
        if (peekIsKeyword("OTHERWISE")) {
            advance();
            d.elseBody = parseStmtList("ENDDECIDE");
        }
        expectKeyword("ENDDECIDE");
        return d;
    }

    // CHOOSE expr OPTION n: ... { OPTION n: ... } [ OTHERWISE ... ] ENDCHOOSE
    private Ast.Stmt parseChoose() {
        Ast.Choose c = new Ast.Choose();
        c.line = peek().line;
        expectKeyword("CHOOSE");
        c.selector = parseExpr();
        c.options = new ArrayList<>();
        if (!peekIsKeyword("OPTION")) {
            throw err("a CHOOSE block must contain at least one OPTION");
        }
        while (peekIsKeyword("OPTION")) {
            c.options.add(parseOption());
        }
        if (peekIsKeyword("OTHERWISE")) {
            advance();
            c.defaultBody = parseStmtList("ENDCHOOSE");
        }
        expectKeyword("ENDCHOOSE");
        return c;
    }

    // <option> ::= "OPTION" <integer> ":" <stmt-list>
    private Ast.Option parseOption() {
        Ast.Option o = new Ast.Option();
        o.line = peek().line;
        expectKeyword("OPTION");
        if (peek().type != Token.Type.NUMBER || peek().lexeme.contains(".")) {
            throw err("expected an integer label after OPTION");
        }
        o.label = Integer.parseInt(advance().lexeme);
        expectPunct(":");
        o.body = parseStmtList("OPTION/OTHERWISE/ENDCHOOSE");
        return o;
    }

    // ASK <text-literal> "," <id>
    private Ast.Stmt parseAsk() {
        Ast.Ask a = new Ast.Ask();
        a.line = peek().line;
        expectKeyword("ASK");
        if (peek().type != Token.Type.STRING) {
            throw err("expected a prompt string after ASK");
        }
        a.prompt = advance().lexeme;
        expectPunct(",");
        a.target = expectIdentifier().lexeme;
        return a;
    }

    // SAY <text-expr>
    private Ast.Stmt parseSay() {
        Ast.Say s = new Ast.Say();
        s.line = peek().line;
        expectKeyword("SAY");
        s.parts = parseTextExpr();
        return s;
    }

    // TRADE <id> "," <id>
    private Ast.Stmt parseTrade() {
        Ast.Trade tr = new Ast.Trade();
        tr.line = peek().line;
        expectKeyword("TRADE");
        tr.a = expectIdentifier().lexeme;
        expectPunct(",");
        tr.b = expectIdentifier().lexeme;
        return tr;
    }

    // PERFORM <name>
    private Ast.Stmt parsePerform() {
        Ast.Perform pf = new Ast.Perform();
        pf.line = peek().line;
        expectKeyword("PERFORM");
        if (peek().type != Token.Type.NAME) {
            throw err("expected a trick name after PERFORM");
        }
        pf.name = advance().lexeme;
        return pf;
    }

    // DRAW <shape> <expr>
    private Ast.Stmt parseDraw() {
        Ast.Draw d = new Ast.Draw();
        d.line = peek().line;
        expectKeyword("DRAW");
        if (!(peekIsKeyword("STAR") || peekIsKeyword("BOX") || peekIsKeyword("TRIANGLE"))) {
            throw err("expected a shape (STAR, BOX or TRIANGLE) after DRAW");
        }
        d.shape = advance().lexeme;
        d.size = parseExpr();
        return d;
    }

    // ===============================================================
    //  Text expressions
    // ===============================================================
    // <text-expr> ::= <text-item> { "&" <text-item> }
    private List<Ast.TextItem> parseTextExpr() {
        List<Ast.TextItem> items = new ArrayList<>();
        items.add(parseTextItem());
        while (peekIsPunct("&")) { advance(); items.add(parseTextItem()); }
        return items;
    }

    // <text-item> ::= <text-literal> | <text-id> | <expr>
    private Ast.TextItem parseTextItem() {
        Token t = peek();
        if (t.type == Token.Type.STRING) {
            advance();
            Ast.TextLiteral lit = new Ast.TextLiteral();
            lit.line = t.line; lit.value = t.lexeme; return lit;
        }
        if (t.type == Token.Type.TEXT_ID) {
            advance();
            Ast.TextVarRef v = new Ast.TextVarRef();
            v.line = t.line; v.name = t.lexeme; return v;
        }
        Ast.TextExprItem e = new Ast.TextExprItem();
        e.line = t.line; e.expr = parseExpr(); return e;
    }

    // <text-assign-expr> ::= <text-assign-item> { "&" <text-assign-item> }
    // <text-assign-item> ::= <text-literal> | <text-id>
    // (A numeric id is also accepted here so the SEMANTIC phase can report a
    //  clear STAT/TALE type-mismatch instead of a confusing syntax error.)
    private List<Ast.TextItem> parseTextAssignExpr() {
        List<Ast.TextItem> items = new ArrayList<>();
        items.add(parseTextAssignItem());
        while (peekIsPunct("&")) { advance(); items.add(parseTextAssignItem()); }
        return items;
    }

    private Ast.TextItem parseTextAssignItem() {
        Token t = peek();
        if (t.type == Token.Type.STRING) {
            advance();
            Ast.TextLiteral lit = new Ast.TextLiteral();
            lit.line = t.line; lit.value = t.lexeme; return lit;
        }
        if (t.type == Token.Type.TEXT_ID) {
            advance();
            Ast.TextVarRef v = new Ast.TextVarRef();
            v.line = t.line; v.name = t.lexeme; return v;
        }
        if (t.type == Token.Type.NUM_ID) {        // wrong type, kept for semantic check
            advance();
            Ast.TextVarRef v = new Ast.TextVarRef();
            v.line = t.line; v.name = t.lexeme; return v;
        }
        throw err("a text assignment may only use string literals, text variables and '&'");
    }

    // ===============================================================
    //  Conditions
    //  <condition>     ::= <or-condition>
    //  <or-condition>  ::= <and-condition> { "OR" <and-condition> }
    //  <and-condition> ::= <not-condition> { "AND" <not-condition> }
    //  <not-condition> ::= "NOT" <not-condition> | "(" <condition> ")" | <relation>
    // ===============================================================
    private Ast.Cond parseCondition() { return parseOr(); }

    private Ast.Cond parseOr() {
        Ast.Cond left = parseAnd();
        while (peekIsKeyword("OR")) {
            int line = advance().line;
            Ast.LogicalBin lb = new Ast.LogicalBin();
            lb.line = line; lb.op = "OR"; lb.left = left; lb.right = parseAnd();
            left = lb;
        }
        return left;
    }

    private Ast.Cond parseAnd() {
        Ast.Cond left = parseNot();
        while (peekIsKeyword("AND")) {
            int line = advance().line;
            Ast.LogicalBin lb = new Ast.LogicalBin();
            lb.line = line; lb.op = "AND"; lb.left = left; lb.right = parseNot();
            left = lb;
        }
        return left;
    }

    private Ast.Cond parseNot() {
        if (peekIsKeyword("NOT")) {
            int line = advance().line;
            Ast.NotCond n = new Ast.NotCond();
            n.line = line; n.inner = parseNot();
            return n;
        }
        // A '(' here is ambiguous: it may open a grouped condition
        // "(" condition ")", or it may be the start of a relation whose left
        // expression is parenthesised, e.g. (aa1 + 1) > 2.
        if (peekIsPunct("(")) {
            int save = pos;
            try {
                advance();                          // consume '('
                Ast.Cond inner = parseCondition();
                if (peekIsPunct(")")) {
                    advance();
                    // If a relational operator follows, the '(' actually
                    // belonged to an expression, so backtrack to the relation.
                    if (isRelop(peek())) { pos = save; return parseRelation(); }
                    return inner;                   // genuine grouped condition
                }
                pos = save; return parseRelation();
            } catch (ParseException ex) {
                pos = save; return parseRelation();
            }
        }
        return parseRelation();
    }

    // <relation> ::= <expr> <relop> <expr>
    private Ast.Cond parseRelation() {
        Ast.Expr left = parseExpr();
        if (!isRelop(peek())) {
            throw err("expected a relational operator (==, <>, <, >, <=, >=)");
        }
        String op = advance().lexeme;
        Ast.Relation r = new Ast.Relation();
        r.line = left.line; r.left = left; r.op = op; r.right = parseExpr();
        return r;
    }

    private boolean isRelop(Token t) {
        return t.type == Token.Type.OPERATOR &&
               (t.lexeme.equals("==") || t.lexeme.equals("<>") || t.lexeme.equals("<")
             || t.lexeme.equals(">") || t.lexeme.equals("<=") || t.lexeme.equals(">="));
    }

    // ===============================================================
    //  Numeric expressions
    //  <expr>   ::= <term> { ("+"|"-") <term> }
    //  <term>   ::= <factor> { ("*"|"/") <factor> }
    //  <factor> ::= <num-id> | <number> | "PI" | "(" <expr> ")" | <builtin-call>
    // ===============================================================
    private Ast.Expr parseExpr() {
        Ast.Expr left = parseTerm();
        while (peekIsPunct("+") || peekIsPunct("-")) {
            String op = advance().lexeme;
            Ast.BinOp b = new Ast.BinOp();
            b.line = left.line; b.op = op; b.left = left; b.right = parseTerm();
            left = b;
        }
        return left;
    }

    private Ast.Expr parseTerm() {
        Ast.Expr left = parseFactor();
        while (peekIsPunct("*") || peekIsPunct("/")) {
            String op = advance().lexeme;
            Ast.BinOp b = new Ast.BinOp();
            b.line = left.line; b.op = op; b.left = left; b.right = parseFactor();
            left = b;
        }
        return left;
    }

    private Ast.Expr parseFactor() {
        Token t = peek();

        if (t.type == Token.Type.NUM_ID || t.type == Token.Type.TEXT_ID) {
            advance();
            Ast.VarRef v = new Ast.VarRef();
            v.line = t.line; v.name = t.lexeme; v.lexicalText = (t.type == Token.Type.TEXT_ID);
            return v;
        }
        if (t.type == Token.Type.NUMBER) {
            advance();
            Ast.NumLit n = new Ast.NumLit();
            n.line = t.line; n.text = t.lexeme; return n;
        }
        if (t.isKeyword("PI")) {
            advance();
            Ast.PiConst pi = new Ast.PiConst(); pi.line = t.line; return pi;
        }
        if (peekIsPunct("(")) {
            advance();
            Ast.Expr inner = parseExpr();
            expectPunct(")");
            return inner;
        }
        if (isBuiltin(t)) {
            return parseBuiltinCall();
        }
        throw err("expected a number, variable, PI, '(' or a built-in function");
    }

    private boolean isBuiltin(Token t) {
        if (t.type != Token.Type.KEYWORD) return false;
        switch (t.lexeme) {
            case "LUCK": case "ROOT": case "ROUND":
            case "ABS": case "BIGGER": case "SMALLER": return true;
            default: return false;
        }
    }

    // <builtin-call> with fixed arity: ROOT/ROUND/ABS take 1 arg; LUCK/BIGGER/SMALLER take 2.
    private Ast.Expr parseBuiltinCall() {
        Token name = advance();
        Ast.BuiltinCall call = new Ast.BuiltinCall();
        call.line = name.line; call.name = name.lexeme; call.args = new ArrayList<>();
        int arity = (name.lexeme.equals("ROOT") || name.lexeme.equals("ROUND")
                  || name.lexeme.equals("ABS")) ? 1 : 2;
        expectPunct("(");
        call.args.add(parseExpr());
        for (int i = 1; i < arity; i++) {
            expectPunct(",");
            call.args.add(parseExpr());
        }
        expectPunct(")");
        return call;
    }

    // ===============================================================
    //  Token helpers
    // ===============================================================
    private Token peek()    { return tokens.get(pos); }
    private Token advance() { return tokens.get(pos++); }

    private boolean peekIsKeyword(String w) { return peek().isKeyword(w); }
    private boolean peekIsPunct(String s)   { return peek().isPunct(s); }

    private void expectKeyword(String w) {
        if (!peekIsKeyword(w)) throw err("expected '" + w + "' but found '" + peek().lexeme + "'");
        advance();
    }

    private void expectPunct(String s) {
        if (!peekIsPunct(s)) throw err("expected '" + s + "' but found '" + peek().lexeme + "'");
        advance();
    }

    private Token expectIdentifier() {
        if (!peek().isIdentifier()) {
            throw err("expected a variable name but found '" + peek().lexeme + "'");
        }
        return advance();
    }

    private ParseException err(String msg) {
        Token t = peek();
        String where = (t.type == Token.Type.EOF) ? "end of file" : "'" + t.lexeme + "'";
        return new ParseException("Syntax error (line " + t.line + "): " + msg
                + " [found " + where + "]");
    }
}
