# QuestLang Mini Compiler — Group Report

**Course:** CSE6334 Programming Language Translation — Mini Project (Trimester 2610)
**Topic:** A Quest-Themed Beginner Programming Language — *QuestLang*
**Group No.:** 10

| No. | Student ID   | Name                          | Role (suggested)                 |
|-----|--------------|-------------------------------|----------------------------------|
| 1   | 1211305566   | ALKATHERI SULAIMAN ALI MAHDI  | Scanner Developer                |
| 2   | 1221304386   | BALFAQIH, AHMED KHALED AHMED  | Parser & Semantic Analyser Dev.  |
| 3   | 243UC2463N   | DEHNIN, KHALED                | Code Generation Developer        |

> The compiler is written entirely in **Java** and is organised as a
> NetBeans-compatible Java project. It implements all four classic compiler
> phases — **lexical analysis, syntax analysis, semantic analysis and code
> generation** — and translates a QuestLang program into a ready-to-run
> **Java** program.

---

## 1. Programming Language Specification

QuestLang is a small, quest-themed language for beginners. A program has four
parts, in this fixed order:

1. **Identification** — `HERO <name>` with an optional `BADGE <integer>`.
2. **Declarations** — one or more `STAT` (numeric) or `TALE` (text) lines.
3. **Tricks (optional)** — reusable named blocks (`DEFINE TRICK … ENDTRICK`).
4. **Statements** — the body of the program, ending with `THEEND`.

### Variable types and identifier shapes

| Type            | Keyword | Identifier shape                 | Example | Maps to Java |
|-----------------|---------|----------------------------------|---------|--------------|
| Numeric         | `STAT`  | exactly **two letters + one digit** | `aa1` | `double`     |
| Text            | `TALE`  | exactly **two letters + `$`**       | `ms$` | `String`     |

A *name* (used for the hero and for trick names) is one or more letters only,
e.g. `Sulaiman`, `banner`.

### Statement kinds

* **Assignment** — `aa1 = aa1 + 1`, `ms$ = "Hi " & nm$`
* **Input** — `ASK "prompt", aa1`
* **Output** — `SAY "Sum = " & cc1`
* **Decision** — `DECIDE <condition> … OTHERWISE … ENDDECIDE`
* **Multi-way** — `CHOOSE <expr> OPTION 1: … OTHERWISE … ENDCHOOSE`
* **Loops** —
  * count: `GRIND <expr> TIMES … ENDGRIND`
  * condition: `GRIND … UNTIL <condition>`
  * counting: `JOURNEY FROM <expr> TO <expr> … ENDJOURNEY`
* **Swap** — `TRADE aa1, bb1` (two declared variables of the same type)
* **Reusable block** — `DEFINE TRICK name … ENDTRICK` called with `PERFORM name`
* **Drawing** — `DRAW STAR n`, `DRAW BOX n`, `DRAW TRIANGLE n`
* **Built-in functions** — `LUCK(a,b)`, `ROOT(x)`, `ROUND(x)`, `ABS(x)`,
  `BIGGER(a,b)`, `SMALLER(a,b)`, and the constant `PI`.

Expressions are numeric (arithmetic on numbers, numeric variables and function
calls). Conditions combine relations with `AND`, `OR`, `NOT`. Text is built by
concatenating literals, text variables and (in `SAY`) numbers with the `&`
operator. `NOTE` starts a comment that runs to the end of the line.

---

## 2. Grammar

### 2.1 Lexical rules (EBNF)

```
<letter>       ::= "A" | ... | "Z" | "a" | ... | "z"
<digit>        ::= "0" | ... | "9"
<name>         ::= <letter> { <letter> }
<integer>      ::= <digit> { <digit> }
<number>       ::= <integer> [ "." <digit> { <digit> } ]
<num-id>       ::= <letter> <letter> <digit>
<text-id>      ::= <letter> <letter> "$"
<text-literal> ::= '"' { any char except '"' or newline } '"'
<comment>      ::= "NOTE" { any char except newline }
```

### 2.2 Production rules (EBNF)

```
<program>      ::= <id-section> <decl-section> { <trick-def> } <stmt-list> "THEEND"
<id-section>   ::= "HERO" <name> [ "BADGE" <integer> ]
<decl-section> ::= <decl> { <decl> }
<decl>         ::= "STAT" <num-id-list> | "TALE" <text-id-list>
<num-id-list>  ::= <num-id> { "," <num-id> }
<text-id-list> ::= <text-id> { "," <text-id> }
<trick-def>    ::= "DEFINE" "TRICK" <name> <stmt-list> "ENDTRICK"
<stmt-list>    ::= <stmt> { <stmt> }
<stmt>         ::= <assignment> | <loop> | <decision> | <choose>
                 | <ask> | <say> | <trade> | <perform> | <draw>
<assignment>   ::= <num-id> "=" <expr> | <text-id> "=" <text-assign-expr>
<loop>         ::= "GRIND" <expr> "TIMES" <stmt-list> "ENDGRIND"
                 | "GRIND" <stmt-list> "UNTIL" <condition>
                 | "JOURNEY" "FROM" <expr> "TO" <expr> <stmt-list> "ENDJOURNEY"
<decision>     ::= "DECIDE" <condition> <stmt-list> [ "OTHERWISE" <stmt-list> ] "ENDDECIDE"
<choose>       ::= "CHOOSE" <expr> <option> { <option> } [ "OTHERWISE" <stmt-list> ] "ENDCHOOSE"
<option>       ::= "OPTION" <integer> ":" <stmt-list>
<ask>          ::= "ASK" <text-literal> "," <id>
<say>          ::= "SAY" <text-expr>
<trade>        ::= "TRADE" <id> "," <id>
<perform>      ::= "PERFORM" <name>
<draw>         ::= "DRAW" <shape> <expr>
<shape>        ::= "STAR" | "BOX" | "TRIANGLE"
<id>           ::= <num-id> | <text-id>
<condition>    ::= <or-condition>
<or-condition> ::= <and-condition> { "OR" <and-condition> }
<and-condition>::= <not-condition> { "AND" <not-condition> }
<not-condition>::= "NOT" <not-condition> | "(" <condition> ")" | <relation>
<relation>     ::= <expr> <relop> <expr>
<relop>        ::= "==" | "<>" | "<" | ">" | "<=" | ">="
<text-expr>    ::= <text-item> { "&" <text-item> }
<text-item>    ::= <text-literal> | <text-id> | <expr>
<text-assign-expr> ::= <text-assign-item> { "&" <text-assign-item> }
<text-assign-item> ::= <text-literal> | <text-id>
<expr>         ::= <term> { ( "+" | "-" ) <term> }
<term>         ::= <factor> { ( "*" | "/" ) <factor> }
<factor>       ::= <num-id> | <number> | "PI" | "(" <expr> ")" | <builtin-call>
<builtin-call> ::= "LUCK" "(" <expr> "," <expr> ")"
                 | "ROOT" "(" <expr> ")"
                 | "ROUND" "(" <expr> ")"
                 | "ABS" "(" <expr> ")"
                 | "BIGGER" "(" <expr> "," <expr> ")"
                 | "SMALLER" "(" <expr> "," <expr> ")"
```

### 2.3 Static semantic rules (checked after parsing)

1. Every variable must be declared before it is used.
2. A variable name cannot be declared more than once.
3. `STAT` variables are numeric and `TALE` variables are text; the two types
   cannot be mixed in an assignment or expression.
4. A text assignment may use only text literals and text variables (with `&`).
5. `SAY` may concatenate text literals, text variables and numeric expressions.
6. `TRADE` requires two declared variables of the **same** type.
7. `PERFORM` requires a previously defined `TRICK` name.
8. A `TRICK` may not directly perform itself (no recursion).
9. Each `CHOOSE` has at least one `OPTION`, and the `OPTION` labels are unique.
10. Built-in functions use the correct number of arguments (1 for `ROOT`,
    `ROUND`, `ABS`; 2 for `LUCK`, `BIGGER`, `SMALLER`).
11. Every statement list contains at least one statement.

---

## 3. Symbol / Operator Table

### 3.1 Keywords (41 reserved words, case-sensitive)

`HERO BADGE STAT TALE DEFINE TRICK ENDTRICK PERFORM GRIND TIMES UNTIL ENDGRIND
JOURNEY FROM TO ENDJOURNEY DECIDE OTHERWISE ENDDECIDE CHOOSE OPTION ENDCHOOSE
ASK SAY TRADE DRAW STAR BOX TRIANGLE LUCK ROOT ROUND ABS BIGGER SMALLER PI AND
OR NOT THEEND NOTE`

### 3.2 Operators and symbols

| Symbol | Token type | Meaning                                   |
|--------|------------|-------------------------------------------|
| `=`    | OPERATOR   | assignment                                |
| `+`    | OPERATOR   | addition                                  |
| `-`    | OPERATOR   | subtraction                               |
| `*`    | OPERATOR   | multiplication                            |
| `/`    | OPERATOR   | division                                  |
| `&`    | OPERATOR   | text concatenation                        |
| `==`   | OPERATOR   | equal to                                  |
| `<>`   | OPERATOR   | not equal to                              |
| `<`    | OPERATOR   | less than                                 |
| `>`    | OPERATOR   | greater than                              |
| `<=`   | OPERATOR   | less than or equal                        |
| `>=`   | OPERATOR   | greater than or equal                     |
| `,`    | SYMBOL     | list / argument separator                 |
| `:`    | SYMBOL     | follows an `OPTION` label                 |
| `(`    | SYMBOL     | open parenthesis                          |
| `)`    | SYMBOL     | close parenthesis                         |
| `"`    | —          | delimits a text literal                   |

### 3.3 Token categories produced by the scanner

`KEYWORD, NUM_ID, TEXT_ID, NAME, NUMBER, STRING, OPERATOR, SYMBOL, EOF, INVALID`

---

## 4. Lexical Analyser (Scanner)

**File:** `src/questlang/Lexer.java` — produces `src/questlang/Token.java`.

The scanner reads the source text character by character and produces a flat
list of `Token` objects (each with a type, lexeme, line and column). It:

* skips spaces, tabs and newlines, and skips `NOTE` comments to end of line;
* reads a maximal run of letters/digits/`$` and **classifies** it as a keyword,
  a plain `NAME`, a numeric id `aa1`, a text id `aa$`, or — if it fits none of
  those shapes (e.g. `aa12`, `aaa$`) — an **INVALID** token;
* reads numbers (`12`, `3.14`), string literals (`"..."`), and the one- and
  two-character operators (`<=`, `<>`, `==`, `>=`, etc.);
* records a clear message with a line/column for every invalid token (e.g. a
  stray `@`, a bad identifier, or an unterminated string) instead of stopping
  at the first error.

The full token stream of each sample is written to `outputs/tokens/<name>.txt`.

---

## 5. Syntax Analyser (Parser)

**File:** `src/questlang/Parser.java` — builds the AST in `src/questlang/Ast.java`.

The parser is a hand-written **recursive-descent** parser whose methods mirror
the grammar (`parseProgram`, `parseDecl`, `parseStmt`, `parseExpr`, …). It
consumes the token list and builds an **Abstract Syntax Tree (AST)**. On any
mismatch it throws a `ParseException` carrying a clear message **and the line
number**, e.g.

```
Syntax error (line 13): expected 'ENDDECIDE' but found 'THEEND'
```

Two places need one token of look-ahead with light **backtracking** (easy here
because the whole token list is in memory):

* `GRIND` has two forms (`… TIMES …` vs `… UNTIL …`): the parser tries the
  count form first and backtracks to the condition form if `TIMES` is absent.
* a `(` may start either a grouped **condition** or a grouped **expression**
  inside a relation; the parser disambiguates by checking what follows the `)`.

---

## 6. Semantic Analyser

**File:** `src/questlang/SemanticAnalyzer.java`.

The analyser walks the AST with a **symbol table** (variable → type) and a set
of trick names, and **collects every error** (it does not stop at the first).
It enforces the static semantic rules of §2.3, including:

* undeclared variables and duplicate declarations;
* `STAT`/`TALE` type mismatches (e.g. a text variable used in a numeric
  expression, or a numeric variable used in a text assignment);
* `TRADE` between different types;
* `PERFORM` of an undefined trick, and a trick performing itself;
* `CHOOSE` with no `OPTION` or with duplicate `OPTION` labels.

Example messages:

```
Semantic error (line 6):  duplicate declaration of variable 'aa1'
Semantic error (line 10): use of undeclared variable 'bb1'
Semantic error (line 12): type mismatch: text variable 'nm$' cannot be used in a numeric expression
```

---

## 7. Code Generator

**File:** `src/questlang/CodeGenerator.java`.

The generator walks the validated AST and emits an equivalent **Java** program
as text. The mapping is direct and easy to follow:

| QuestLang                         | Generated Java                                  |
|-----------------------------------|-------------------------------------------------|
| `STAT aa1`                        | `static double aa1 = 0;`                        |
| `TALE ms$`                        | `static String ms$ = "";`                       |
| `aa1 = aa1 + 1`                   | `aa1 = (aa1 + 1.0);`                            |
| `ASK "x", aa1`                    | `System.out.print("x"); aa1 = Double.parseDouble(__in.nextLine().trim());` |
| `SAY "n=" & aa1`                  | `System.out.println("n=" + fmt(aa1));`         |
| `DECIDE c … OTHERWISE … ENDDECIDE`| `if (c) { … } else { … }`                       |
| `GRIND e TIMES … ENDGRIND`        | `for (int i=0; i<(int)e; i++) { … }`            |
| `GRIND … UNTIL c`                 | `do { … } while (!(c));`                        |
| `JOURNEY FROM a TO b … ENDJOURNEY`| `for (double j=a; j<=b; j++) { … }`             |
| `CHOOSE e OPTION 1: …`            | `int s=(int)e; if (s==1) { … } …`               |
| `DEFINE TRICK t … ENDTRICK`       | `static void trick_t() { … }`                   |
| `PERFORM t`                       | `trick_t();`                                    |
| `TRADE aa1, bb1`                  | `{ double tmp=aa1; aa1=bb1; bb1=tmp; }`         |
| `DRAW STAR n`                     | `drawStar((int)n);`                             |
| `ROOT(x)` / `LUCK(a,b)` / `PI`    | `Math.sqrt(x)` / `luck(a,b)` / `Math.PI`        |

Helper methods (`fmt`, `luck`, `drawStar`, `drawBox`, `drawTriangle`) are added
to every generated program. `fmt` prints whole numbers without a trailing
`.0`, so `SAY 5` prints `5`, while `12.5` still prints `12.5`. Because `aa1`
and `ms$` are already legal Java identifiers, no name mangling is needed.

The generated files are written to `outputs/generated_java/<Class>.java` and
compile and run with a normal `javac`/`java` (or directly inside any IDE).

---

## 8. Sample Programs

### 8.1 Valid programs (`samples/valid/`)

| File                         | Demonstrates                                                        |
|------------------------------|---------------------------------------------------------------------|
| `simple_calculator.quest`    | ASK, arithmetic, SAY, `DECIDE/OTHERWISE`, relational `<>`           |
| `multiplication_table.quest` | `JOURNEY` loop, manual counter, number+text concatenation           |
| `student_grade.quest`        | nested `DECIDE`, text assignment, logical `AND`                     |
| `shopping_bill.quest`        | `GRIND … TIMES`, running total, decimal literal, discount decision  |
| `hero_adventure.quest`       | `TRICK`/`PERFORM`, `DRAW`, built-ins, `TRADE`, `GRIND … UNTIL`, `CHOOSE` |

### 8.2 Invalid programs (`samples/invalid/`)

| File                          | Error demonstrated | Caught by |
|-------------------------------|--------------------|-----------|
| `invalid_token.quest`         | `@` and bad id `aa12` | Lexical analyser |
| `undeclared_variable.quest`   | use of undeclared `bb1` | Semantic analyser |
| `duplicate_declaration.quest` | `aa1` declared twice | Semantic analyser |
| `type_mismatch.quest`         | text `nm$` in a numeric expression | Semantic analyser |
| `syntax_error.quest`          | missing `ENDDECIDE` | Syntax analyser |

---

## 9. Compilation Process & Results

Running `java questlang.CompilerMain --all` (or the `build_and_run` script)
compiles every sample and writes, for each one:

* `outputs/tokens/<name>.txt` — the token stream,
* `outputs/compile_results/<name>.txt` — a phase-by-phase report,
* `outputs/generated_java/<Class>.java` — the generated Java (valid programs).

**Valid programs** all report:

```
PHASE 1  Lexical analysis : OK
PHASE 2  Syntax analysis  : OK
PHASE 3  Semantic analysis: OK
PHASE 4  Code generation  : OK -> outputs/generated_java/<Class>.java
RESULT: COMPILATION SUCCESSFUL
```

**Invalid programs** are rejected at exactly the right phase, for example:

```
# invalid_token.quest
PHASE 1  Lexical analysis : FAILED
   - Lexical error (line 11, col 9): Invalid character '@'
   - Lexical error (line 12, col 7): Invalid identifier 'aa12'. ...

# syntax_error.quest
PHASE 2  Syntax analysis  : FAILED
   - Syntax error (line 13): expected 'ENDDECIDE' but found 'THEEND'

# type_mismatch.quest
PHASE 3  Semantic analysis: FAILED
   - Semantic error (line 12): type mismatch: text variable 'nm$' cannot be used in a numeric expression
```

---

## 10. Generated Programs & Their Execution Results

Each generated Java program is compiled with `javac` and run with a prepared
input file; the console output is saved in `outputs/run_results/<name>.txt`.

**Simple Calculator** (input `12`, `4`):

```
Enter the first number: Enter the second number: Sum        = 16
Difference = 8
Product    = 48
Quotient   = 3
```

**Multiplication Table** (input `7`):

```
7 x 1 = 7
7 x 2 = 14
...
7 x 10 = 70
End of table.
```

**Student Grade Checker** (input `85`):

```
Grade  = B
Status = PASS
```

**Shopping Bill Calculator** (input `3`, then `40 35 50`):

```
Subtotal     = 125
Discount 10% = 12.5
Total to pay = 112.5
Thank you for shopping with QuestMart!
```

**Hero Adventure (bonus)** prints a star banner, square roots, a random dice
roll, a `TRADE` swap, a countdown loop, a `CHOOSE` result and a triangle —
demonstrating the full feature set. (The dice value is random, so it varies
between runs.)

These outputs confirm the complete pipeline: **QuestLang source → tokens →
parse tree → semantic check → generated Java → compiled & executed program.**
