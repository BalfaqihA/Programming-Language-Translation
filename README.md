# QuestLangCompiler

A complete **mini compiler** for the beginner language **QuestLang**, written
in Java for **CSE6334 Programming Language Translation** (Group 10). It
implements all four compiler phases and generates runnable **Java** code.

```
QuestLang source  ──►  Lexer  ──►  Parser  ──►  Semantic Analyzer  ──►  Code Generator  ──►  Java
                      (tokens)    (AST)        (symbol table)          (.java file)
```

## Project layout

```
PROJECT/
├── build.xml                      NetBeans Ant build file
├── manifest.mf
├── nbproject/                     NetBeans project metadata
├── build_and_run.ps1              one-click demo (Windows PowerShell)
├── build_and_run.sh               one-click demo (Linux/macOS/Git-Bash)
├── README.md
├── REPORT.md                      report-ready write-up (all 4 phases + results)
├── docs/
│   ├── GRAMMAR.md                 the EBNF grammar
│   └── SYMBOL_TABLE.md            keywords + operator/symbol table
├── src/questlang/
│   ├── Token.java                 a lexical token
│   ├── Lexer.java                 PHASE 1: scanner
│   ├── Ast.java                   AST node definitions
│   ├── Parser.java                PHASE 2: recursive-descent parser
│   ├── SemanticAnalyzer.java      PHASE 3: static semantic checks
│   ├── CodeGenerator.java         PHASE 4: Java code generator
│   └── CompilerMain.java          driver (writes all outputs)
├── samples/
│   ├── valid/                     4 required programs + 1 bonus
│   ├── invalid/                   invalid-token, undeclared, duplicate, type-mismatch, syntax
│   └── inputs/                    stdin used when running generated programs
└── outputs/
    ├── tokens/                    scanner output per sample
    ├── compile_results/           phase-by-phase compile report per sample
    ├── generated_java/            generated Java programs
    └── run_results/               execution output of the generated programs
```

## How to run

### Option A — one-click script (recommended for the demo)

**Windows (PowerShell)** — from the `PROJECT` folder:

```powershell
.\build_and_run.ps1
```

**Linux / macOS / Git-Bash:**

```bash
bash build_and_run.sh
```

This compiles the compiler, compiles every sample, compiles the generated Java
and runs each valid program with its sample input, refreshing everything in
`outputs/`.

### Option B — by hand (any OS)

```bash
# 1. build the compiler
javac -d build/classes src/questlang/*.java

# 2. compile every sample (or a single file)
java -cp build/classes questlang.CompilerMain --all
java -cp build/classes questlang.CompilerMain samples/valid/simple_calculator.quest

# 3. compile and run a generated program
javac -d build/gen outputs/generated_java/SimpleCalculator.java
java -cp build/gen SimpleCalculator
```

### Option C — NetBeans

1. **File → Open Project** and select this `PROJECT` folder
   (NetBeans recognises `nbproject/` and regenerates `build-impl.xml` on open).
2. Set `questlang.CompilerMain` as the main class (already configured).
3. Run with argument `--all`, **or** open a generated file from
   `outputs/generated_java/` in any Java project and click **Run** to see the
   program execute.

## Requirements

* JDK 17 or newer (developed and tested on JDK 21).

## Group 10

| Student ID  | Name                          | Role                              |
|-------------|-------------------------------|-----------------------------------|
| 1211305566  | ALKATHERI SULAIMAN ALI MAHDI  | Scanner Developer                 |
| 1221304386  | BALFAQIH, AHMED KHALED AHMED  | Parser & Semantic Analyser Dev.   |
| 243UC2463N  | DEHNIN, KHALED                | Code Generation Developer         |

See **REPORT.md** for the full specification, grammar, phase descriptions and
sample results.
