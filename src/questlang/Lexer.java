package questlang;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Lexer.java  (PHASE 1: LEXICAL ANALYSIS / SCANNER)
 * -------------------------------------------------
 * Turns the raw QuestLang source text into a flat list of Token objects.
 *
 * Responsibilities:
 *   - skip white-space and NOTE line comments
 *   - recognise keywords, identifiers (numeric aa1 / text aa$ / plain names),
 *     numbers, string literals, operators and symbols
 *   - detect INVALID tokens (e.g. "aa12", "9z", a lone '$', unterminated string)
 *     and collect a clear error message with a line number for each one
 *
 * The scanner never stops on the first bad character: it records every lexical
 * error so the report can show them all, and still produces a token stream
 * (bad pieces become INVALID tokens) for inspection.
 */
public class Lexer {

    /** The 41 reserved words of QuestLang (40 grammar keywords + NOTE comment). */
    public static final Set<String> KEYWORDS = new HashSet<>(Arrays.asList(
        "HERO", "BADGE", "STAT", "TALE", "DEFINE", "TRICK", "ENDTRICK", "PERFORM",
        "GRIND", "TIMES", "UNTIL", "ENDGRIND", "JOURNEY", "FROM", "TO", "ENDJOURNEY",
        "DECIDE", "OTHERWISE", "ENDDECIDE", "CHOOSE", "OPTION", "ENDCHOOSE",
        "ASK", "SAY", "TRADE", "DRAW", "STAR", "BOX", "TRIANGLE",
        "LUCK", "ROOT", "ROUND", "ABS", "BIGGER", "SMALLER", "PI",
        "AND", "OR", "NOT", "THEEND", "NOTE"
    ));

    private final String src;          // full source text
    private int pos = 0;               // current index into src
    private int line = 1;              // current line  (1-based)
    private int col = 1;               // current column (1-based)

    private final List<Token> tokens = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();

    public Lexer(String source) {
        // Normalise line endings so column/line tracking is consistent.
        this.src = source.replace("\r\n", "\n").replace("\r", "\n");
    }

    public List<String> getErrors() {
        return errors;
    }

    /** Main entry point: scan the whole input and return the token list. */
    public List<Token> tokenize() {
        while (!atEnd()) {
            char c = peek();

            // 1) White-space ------------------------------------------------
            if (c == ' ' || c == '\t') { advance(); continue; }
            if (c == '\n') { advance(); continue; }

            // 2) Identifiers / keywords (must start with a letter) ----------
            if (isLetter(c)) { scanWord(); continue; }

            // 3) Numbers ----------------------------------------------------
            if (isDigit(c)) { scanNumber(); continue; }

            // 4) String literals --------------------------------------------
            if (c == '"') { scanString(); continue; }

            // 5) Operators and symbols --------------------------------------
            if (scanOperatorOrSymbol()) { continue; }

            // 6) Anything else is an invalid character ----------------------
            int startCol = col;
            advance();
            addInvalid(String.valueOf(c), line, startCol,
                    "Invalid character '" + c + "'");
        }

        tokens.add(new Token(Token.Type.EOF, "<EOF>", line, col));
        return tokens;
    }

    // ------------------------------------------------------------------
    //  Word: keyword, plain name, numeric id (aa1) or text id (aa$)
    // ------------------------------------------------------------------
    private void scanWord() {
        int startLine = line, startCol = col;
        StringBuilder sb = new StringBuilder();
        // Read a maximal run of letters, digits and '$' so that bad shapes
        // like "aa12" or "aaa$" are captured whole and reported as one error.
        while (!atEnd() && (isLetter(peek()) || isDigit(peek()) || peek() == '$')) {
            sb.append(peek());
            advance();
        }
        String w = sb.toString();

        if (w.matches("[A-Za-z]+")) {                 // letters only
            if (w.equals("NOTE")) {                   // line comment: skip rest of line
                while (!atEnd() && peek() != '\n') advance();
                return;
            }
            if (KEYWORDS.contains(w)) {
                tokens.add(new Token(Token.Type.KEYWORD, w, startLine, startCol));
            } else {
                tokens.add(new Token(Token.Type.NAME, w, startLine, startCol));
            }
        } else if (w.matches("[A-Za-z]{2}[0-9]")) {   // exactly 2 letters + 1 digit
            tokens.add(new Token(Token.Type.NUM_ID, w, startLine, startCol));
        } else if (w.matches("[A-Za-z]{2}\\$")) {     // exactly 2 letters + '$'
            tokens.add(new Token(Token.Type.TEXT_ID, w, startLine, startCol));
        } else {
            addInvalid(w, startLine, startCol,
                    "Invalid identifier '" + w + "'. Numeric ids are 2 letters + 1 digit "
                  + "(e.g. aa1); text ids are 2 letters + '$' (e.g. aa$).");
        }
    }

    // ------------------------------------------------------------------
    //  Number: <integer> [ '.' <digit> { <digit> } ]
    // ------------------------------------------------------------------
    private void scanNumber() {
        int startLine = line, startCol = col;
        StringBuilder sb = new StringBuilder();
        while (!atEnd() && isDigit(peek())) { sb.append(peek()); advance(); }

        // Optional fractional part, but only if a digit really follows the dot.
        if (!atEnd() && peek() == '.' && isDigit(peekNext())) {
            sb.append(peek()); advance();                 // consume '.'
            while (!atEnd() && isDigit(peek())) { sb.append(peek()); advance(); }
        }

        // A digit immediately glued to letters, e.g. "12abc", is malformed.
        if (!atEnd() && (isLetter(peek()) || peek() == '$')) {
            StringBuilder bad = new StringBuilder(sb);
            while (!atEnd() && (isLetter(peek()) || isDigit(peek()) || peek() == '$')) {
                bad.append(peek()); advance();
            }
            addInvalid(bad.toString(), startLine, startCol,
                    "Invalid number/identifier '" + bad + "'.");
            return;
        }
        tokens.add(new Token(Token.Type.NUMBER, sb.toString(), startLine, startCol));
    }

    // ------------------------------------------------------------------
    //  String literal: "..." (no newline inside)
    // ------------------------------------------------------------------
    private void scanString() {
        int startLine = line, startCol = col;
        advance();                                        // consume opening quote
        StringBuilder sb = new StringBuilder();
        while (!atEnd() && peek() != '"' && peek() != '\n') {
            sb.append(peek());
            advance();
        }
        if (atEnd() || peek() == '\n') {                  // never closed on this line
            addInvalid("\"" + sb, startLine, startCol,
                    "Unterminated string literal (missing closing '\"').");
            return;
        }
        advance();                                        // consume closing quote
        // The stored lexeme is the text WITHOUT the surrounding quotes.
        tokens.add(new Token(Token.Type.STRING, sb.toString(), startLine, startCol));
    }

    // ------------------------------------------------------------------
    //  Operators and symbols (handles two-character operators first)
    // ------------------------------------------------------------------
    private boolean scanOperatorOrSymbol() {
        int startLine = line, startCol = col;
        char c = peek();
        char n = peekNext();

        // Two-character relational operators
        if (c == '=' && n == '=') { advance(); advance(); addOp("==", startLine, startCol); return true; }
        if (c == '<' && n == '>') { advance(); advance(); addOp("<>", startLine, startCol); return true; }
        if (c == '<' && n == '=') { advance(); advance(); addOp("<=", startLine, startCol); return true; }
        if (c == '>' && n == '=') { advance(); advance(); addOp(">=", startLine, startCol); return true; }

        switch (c) {
            case '=': case '+': case '-': case '*': case '/':
            case '&': case '<': case '>':
                advance(); addOp(String.valueOf(c), startLine, startCol); return true;
            case ',': case ':': case '(': case ')':
                advance();
                tokens.add(new Token(Token.Type.SYMBOL, String.valueOf(c), startLine, startCol));
                return true;
            default:
                return false;
        }
    }

    // ------------------------------------------------------------------
    //  Small helpers
    // ------------------------------------------------------------------
    private void addOp(String op, int l, int c) {
        tokens.add(new Token(Token.Type.OPERATOR, op, l, c));
    }

    private void addInvalid(String lex, int l, int c, String msg) {
        tokens.add(new Token(Token.Type.INVALID, lex, l, c, msg));
        errors.add("Lexical error (line " + l + ", col " + c + "): " + msg);
    }

    private boolean atEnd()       { return pos >= src.length(); }
    private char peek()           { return atEnd() ? '\0' : src.charAt(pos); }
    private char peekNext()       { return (pos + 1 >= src.length()) ? '\0' : src.charAt(pos + 1); }

    private void advance() {
        if (peek() == '\n') { line++; col = 1; } else { col++; }
        pos++;
    }

    private static boolean isLetter(char c) { return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z'); }
    private static boolean isDigit(char c)  { return c >= '0' && c <= '9'; }
}
