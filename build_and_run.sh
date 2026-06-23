#!/usr/bin/env bash
# =====================================================================
#  build_and_run.sh  (Linux / macOS / Git-Bash)
#  One-click demonstration of the whole QuestLang compiler pipeline.
#  See build_and_run.ps1 for the Windows PowerShell equivalent.
#
#  Usage (from the PROJECT folder):   bash build_and_run.sh
# =====================================================================
set -e
cd "$(dirname "$0")"

echo "==> [1/4] Compiling the QuestLang compiler..."
mkdir -p build/classes
javac -d build/classes src/questlang/*.java

echo "==> [2/4] Compiling all sample QuestLang programs..."
java -cp build/classes questlang.CompilerMain --all

echo "==> [3/4] Compiling the generated Java programs..."
mkdir -p build/gen
if ls outputs/generated_java/*.java >/dev/null 2>&1; then
    javac -d build/gen outputs/generated_java/*.java
fi

echo "==> [4/4] Running the generated programs with sample input..."
mkdir -p outputs/run_results
declare -A MAP=(
    [SimpleCalculator]=simple_calculator
    [MultiplicationTable]=multiplication_table
    [StudentGrade]=student_grade
    [ShoppingBill]=shopping_bill
    [HeroAdventure]=hero_adventure
)
for cls in "${!MAP[@]}"; do
    base="${MAP[$cls]}"
    inp="samples/inputs/$base.txt"
    out="outputs/run_results/$base.txt"
    [ -f "build/gen/$cls.class" ] || continue
    {
        echo "Execution result of generated program: $cls.java"
        echo "Source QuestLang program: samples/valid/$base.quest"
        echo "Run command: java $cls < $inp"
        echo "============================================================"
        echo "PROGRAM OUTPUT:"
        echo "------------------------------------------------------------"
        if [ -s "$inp" ]; then java -cp build/gen "$cls" < "$inp" 2>&1
        else java -cp build/gen "$cls" 2>&1; fi
    } > "$out"
    echo "    ran $cls -> $out"
done

echo
echo "Done. See the outputs/ folder for tokens, compile reports,"
echo "generated Java and execution results."
