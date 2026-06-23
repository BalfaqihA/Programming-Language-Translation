# QuestLang Symbol / Operator Table

## 1. Keywords (41 reserved words, case-sensitive)

| #  | Keyword   | Description                                                    |
|----|-----------|----------------------------------------------------------------|
| 1  | HERO      | Starts the identification section; introduces the hero name.   |
| 2  | BADGE     | Optional; followed by the programmer/student number (integer). |
| 3  | STAT      | Declares numeric variables (form `aa1`).                       |
| 4  | TALE      | Declares text variables (form `aa$`).                          |
| 5  | DEFINE    | Begins a reusable block when used with TRICK.                  |
| 6  | TRICK     | Names a reusable block: `DEFINE TRICK name ... ENDTRICK`.      |
| 7  | ENDTRICK  | Closes a TRICK definition.                                     |
| 8  | PERFORM   | Calls a previously defined TRICK.                              |
| 9  | GRIND     | Starts a loop (`... TIMES ...` or `... UNTIL ...`).            |
| 10 | TIMES     | Marks the fixed-count form of a GRIND loop.                    |
| 11 | UNTIL     | Supplies the stopping condition of a GRIND loop.               |
| 12 | ENDGRIND  | Closes a `GRIND ... TIMES` loop.                               |
| 13 | JOURNEY   | Starts a counting loop from one expression to another.         |
| 14 | FROM      | Introduces the starting expression in a JOURNEY loop.          |
| 15 | TO        | Introduces the ending expression in a JOURNEY loop.            |
| 16 | ENDJOURNEY| Closes a JOURNEY loop.                                         |
| 17 | DECIDE    | Starts a conditional statement (like `if`).                    |
| 18 | OTHERWISE | Alternative branch for DECIDE / default branch for CHOOSE.     |
| 19 | ENDDECIDE | Closes a DECIDE statement.                                     |
| 20 | CHOOSE    | Starts a multi-way selection (like `switch`).                  |
| 21 | OPTION    | Introduces one numeric case label inside CHOOSE.               |
| 22 | ENDCHOOSE | Closes a CHOOSE statement.                                     |
| 23 | ASK       | Displays a prompt and reads input into a variable.             |
| 24 | SAY       | Outputs text, variables or numeric expressions.                |
| 25 | TRADE     | Swaps two declared variables of the same type.                 |
| 26 | DRAW      | Calls a built-in ASCII drawing command.                        |
| 27 | STAR      | Shape used with DRAW (a line of stars).                        |
| 28 | BOX       | Shape used with DRAW (a square box).                           |
| 29 | TRIANGLE  | Shape used with DRAW (a triangle).                             |
| 30 | LUCK      | Random integer between two expressions.                        |
| 31 | ROOT      | Square root of one expression.                                 |
| 32 | ROUND     | Rounds one expression.                                         |
| 33 | ABS       | Absolute value of one expression.                              |
| 34 | BIGGER    | Larger of two expressions.                                     |
| 35 | SMALLER   | Smaller of two expressions.                                    |
| 36 | PI        | Built-in numeric constant pi.                                  |
| 37 | AND       | Logical conjunction in conditions.                             |
| 38 | OR        | Logical disjunction in conditions.                             |
| 39 | NOT       | Logical negation in conditions.                                |
| 40 | THEEND    | Marks the end of the main program.                             |
| 41 | NOTE      | Line comment marker (ignored to end of line).                  |

## 2. Operators and symbols

| Symbol | Token type | Meaning                       |
|--------|------------|-------------------------------|
| `=`    | OPERATOR   | assignment                    |
| `+`    | OPERATOR   | addition                      |
| `-`    | OPERATOR   | subtraction                   |
| `*`    | OPERATOR   | multiplication                |
| `/`    | OPERATOR   | division                      |
| `&`    | OPERATOR   | text concatenation            |
| `==`   | OPERATOR   | equal to                      |
| `<>`   | OPERATOR   | not equal to                  |
| `<`    | OPERATOR   | less than                     |
| `>`    | OPERATOR   | greater than                  |
| `<=`   | OPERATOR   | less than or equal to         |
| `>=`   | OPERATOR   | greater than or equal to      |
| `,`    | SYMBOL     | list / argument separator     |
| `:`    | SYMBOL     | follows an OPTION label       |
| `(`    | SYMBOL     | open parenthesis              |
| `)`    | SYMBOL     | close parenthesis             |
| `"`    | —          | delimits a text literal       |

## 3. Identifier forms

| Kind         | Pattern                       | Example | Java type |
|--------------|-------------------------------|---------|-----------|
| Numeric id   | 2 letters + 1 digit           | `aa1`   | `double`  |
| Text id      | 2 letters + `$`               | `ms$`   | `String`  |
| Name         | one or more letters           | `banner`| (method / hero name) |

## 4. Token categories produced by the scanner

`KEYWORD, NUM_ID, TEXT_ID, NAME, NUMBER, STRING, OPERATOR, SYMBOL, EOF, INVALID`
