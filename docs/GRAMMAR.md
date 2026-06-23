# QuestLang Grammar (EBNF)

Notation: `[ ]` optional, `{ }` zero or more, `|` alternative.

## Lexical rules

```
<letter>       ::= "A" | ... | "Z" | "a" | ... | "z"
<digit>        ::= "0" | ... | "9"
<name>         ::= <letter> { <letter> }
<integer>      ::= <digit> { <digit> }
<number>       ::= <integer> [ "." <digit> { <digit> } ]
<num-id>       ::= <letter> <letter> <digit>          (e.g. aa1)
<text-id>      ::= <letter> <letter> "$"              (e.g. ms$)
<text-literal> ::= '"' { any char except '"' or newline } '"'
<comment>      ::= "NOTE" { any char except newline }
```

## Production rules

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

<text-expr>        ::= <text-item> { "&" <text-item> }
<text-item>        ::= <text-literal> | <text-id> | <expr>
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
