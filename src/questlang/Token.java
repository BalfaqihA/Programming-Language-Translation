package questlang;

/**
 * Token.java
 * ----------
 * A single lexical token produced by the Lexer (scanner).
 *
 * Each token records:
 *   - its category (type)
 *   - the exact text that was matched (lexeme)
 *   - the line and column where it starts (used for clear error messages)
 *
 * This class is intentionally simple so it is easy to explain in the report:
 * the scanner turns raw QuestLang source text into a list of Token objects,
 * and every later phase (parser, semantic analyzer) works on tokens only.
 */
public class Token {

    /** The categories of tokens that QuestLang recognises. */
    public enum Type {
        KEYWORD,   // reserved words such as HERO, STAT, SAY, DECIDE ...
        NUM_ID,    // numeric identifier: two letters + one digit, e.g. aa1
        TEXT_ID,   // text identifier:    two letters + '$',       e.g. ms$
        NAME,      // a plain name (letters only) used for HERO and TRICK names
        NUMBER,    // numeric literal, e.g. 12 or 3.14
        STRING,    // text literal inside double quotes, e.g. "Hello"
        OPERATOR,  // = + - * / & == <> < > <= >=
        SYMBOL,    // , : ( )
        EOF,       // end of input marker
        INVALID    // a lexeme that does not belong to the language
    }

    public final Type type;     // which category this token is
    public final String lexeme; // the matched source text
    public final int line;      // 1-based line number
    public final int col;       // 1-based column number
    /** For INVALID tokens this explains what went wrong (otherwise null). */
    public final String error;

    public Token(Type type, String lexeme, int line, int col) {
        this(type, lexeme, line, col, null);
    }

    public Token(Type type, String lexeme, int line, int col, String error) {
        this.type = type;
        this.lexeme = lexeme;
        this.line = line;
        this.col = col;
        this.error = error;
    }

    /** True if this token is a keyword equal to the given word. */
    public boolean isKeyword(String word) {
        return type == Type.KEYWORD && lexeme.equals(word);
    }

    /** True if this token is an operator/symbol equal to the given text. */
    public boolean isPunct(String text) {
        return (type == Type.OPERATOR || type == Type.SYMBOL) && lexeme.equals(text);
    }

    /** True if this token is an identifier (numeric or text variable). */
    public boolean isIdentifier() {
        return type == Type.NUM_ID || type == Type.TEXT_ID;
    }

    @Override
    public String toString() {
        return String.format("%-9s %-12s (line %d, col %d)", type, "'" + lexeme + "'", line, col);
    }
}
