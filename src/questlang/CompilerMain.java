package questlang;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * CompilerMain.java  (THE DRIVER)
 * -------------------------------
 * Ties the four phases together and writes the demonstration outputs.
 *
 * Usage:
 *   java questlang.CompilerMain <source.quest> [ClassName]
 *       Compile one QuestLang file.
 *   java questlang.CompilerMain --all
 *       Compile every *.quest file in samples/valid and samples/invalid.
 *
 * For every source file the driver writes:
 *   outputs/tokens/<name>.txt            the token stream (scanner output)
 *   outputs/compile_results/<name>.txt   phase-by-phase compilation report
 *   outputs/generated_java/<Class>.java  generated Java (only when valid)
 */
public class CompilerMain {

    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.out.println("Usage: java questlang.CompilerMain <source.quest> [ClassName]");
            System.out.println("       java questlang.CompilerMain --all");
            return;
        }

        if (args[0].equals("--all")) {
            compileAll();
            return;
        }

        Path src = Paths.get(args[0]);
        String className = (args.length >= 2) ? args[1] : toClassName(baseName(src));
        compileFile(src, className);
    }

    /** Compile every sample under samples/valid and samples/invalid. */
    private static void compileAll() throws IOException {
        List<Path> files = new ArrayList<>();
        addQuestFiles(Paths.get("samples", "valid"), files);
        addQuestFiles(Paths.get("samples", "invalid"), files);

        System.out.println("Compiling " + files.size() + " sample program(s)...\n");
        for (Path f : files) {
            compileFile(f, toClassName(baseName(f)));
            System.out.println();
        }
    }

    private static void addQuestFiles(Path dir, List<Path> out) throws IOException {
        if (!Files.isDirectory(dir)) return;
        Files.list(dir)
             .filter(p -> p.toString().endsWith(".quest"))
             .sorted()
             .forEach(out::add);
    }

    /**
     * Run all four phases on a single file and write the output artifacts.
     * @return true if compilation succeeded (Java was generated).
     */
    public static boolean compileFile(Path src, String className) throws IOException {
        String name = baseName(src);
        System.out.println("==== " + src + " ====");
        String source = new String(Files.readAllBytes(src), StandardCharsets.UTF_8);

        StringBuilder report = new StringBuilder();
        report.append("Compilation report for: ").append(src).append("\n");
        report.append("Target Java class     : ").append(className).append("\n");
        report.append("------------------------------------------------------------\n");

        // ---------- PHASE 1: LEXICAL ANALYSIS ----------
        Lexer lexer = new Lexer(source);
        List<Token> tokens = lexer.tokenize();
        writeTokenFile(name, tokens, lexer.getErrors());

        report.append("PHASE 1  Lexical analysis : ");
        if (!lexer.getErrors().isEmpty()) {
            report.append("FAILED\n");
            for (String e : lexer.getErrors()) report.append("   - ").append(e).append("\n");
            finish(report, false);
            writeReport(name, report.toString());
            System.out.println("  Lexical analysis FAILED (" + lexer.getErrors().size() + " error(s)).");
            return false;
        }
        report.append("OK (").append(tokens.size() - 1).append(" tokens)\n");

        // ---------- PHASE 2: SYNTAX ANALYSIS ----------
        Ast.Program program;
        report.append("PHASE 2  Syntax analysis  : ");
        try {
            program = new Parser(tokens).parseProgram();
            report.append("OK\n");
        } catch (Parser.ParseException ex) {
            report.append("FAILED\n   - ").append(ex.getMessage()).append("\n");
            finish(report, false);
            writeReport(name, report.toString());
            System.out.println("  Syntax analysis FAILED: " + ex.getMessage());
            return false;
        }

        // ---------- PHASE 3: SEMANTIC ANALYSIS ----------
        SemanticAnalyzer sem = new SemanticAnalyzer();
        sem.analyze(program);
        report.append("PHASE 3  Semantic analysis: ");
        if (!sem.getErrors().isEmpty()) {
            report.append("FAILED\n");
            for (String e : sem.getErrors()) report.append("   - ").append(e).append("\n");
            finish(report, false);
            writeReport(name, report.toString());
            System.out.println("  Semantic analysis FAILED (" + sem.getErrors().size() + " error(s)).");
            return false;
        }
        report.append("OK\n");

        // ---------- PHASE 4: CODE GENERATION ----------
        String javaCode = new CodeGenerator().generate(program, className, sem.getSymbols());
        Path javaOut = Paths.get("outputs", "generated_java", className + ".java");
        writeFile(javaOut, javaCode);
        report.append("PHASE 4  Code generation  : OK -> ").append(javaOut).append("\n");

        finish(report, true);
        writeReport(name, report.toString());
        System.out.println("  SUCCESS -> " + javaOut);
        return true;
    }

    private static void finish(StringBuilder report, boolean ok) {
        report.append("------------------------------------------------------------\n");
        report.append("RESULT: ").append(ok ? "COMPILATION SUCCESSFUL" : "COMPILATION FAILED").append("\n");
    }

    // ---------- output writers ----------
    private static void writeTokenFile(String name, List<Token> tokens, List<String> errors)
            throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("TOKENS produced by the QuestLang scanner\n");
        sb.append("========================================\n");
        sb.append(String.format("%-4s %-4s %-9s %s%n", "Ln", "Col", "Type", "Lexeme"));
        sb.append("------------------------------------------------\n");
        for (Token t : tokens) {
            sb.append(String.format("%-4d %-4d %-9s %s%n", t.line, t.col, t.type, "'" + t.lexeme + "'"));
        }
        if (!errors.isEmpty()) {
            sb.append("\nLEXICAL ERRORS:\n");
            for (String e : errors) sb.append("  - ").append(e).append("\n");
        }
        writeFile(Paths.get("outputs", "tokens", name + ".txt"), sb.toString());
    }

    private static void writeReport(String name, String content) throws IOException {
        writeFile(Paths.get("outputs", "compile_results", name + ".txt"), content);
    }

    private static void writeFile(Path path, String content) throws IOException {
        if (path.getParent() != null) Files.createDirectories(path.getParent());
        Files.write(path, content.getBytes(StandardCharsets.UTF_8));
    }

    // ---------- name helpers ----------
    private static String baseName(Path p) {
        String fn = p.getFileName().toString();
        int dot = fn.lastIndexOf('.');
        return (dot >= 0) ? fn.substring(0, dot) : fn;
    }

    /** Convert a file base name such as "simple_calculator" to "SimpleCalculator". */
    private static String toClassName(String base) {
        StringBuilder sb = new StringBuilder();
        boolean up = true;
        for (char c : base.toCharArray()) {
            if (c == '_' || c == '-' || c == ' ') { up = true; continue; }
            sb.append(up ? Character.toUpperCase(c) : c);
            up = false;
        }
        if (sb.length() == 0 || !Character.isLetter(sb.charAt(0))) sb.insert(0, "Program");
        return sb.toString();
    }
}
