# =====================================================================
#  build_and_run.ps1  (Windows PowerShell)
#  One-click demonstration of the whole QuestLang compiler pipeline.
#
#  Steps:
#    1. Compile the QuestLang compiler (src/questlang/*.java).
#    2. Run it on every sample (.quest) program  ->  tokens, compile
#       reports and generated Java in outputs/.
#    3. Compile every generated Java program.
#    4. Run each valid generated program with its prepared input and
#       save the console output in outputs/run_results/.
#
#  Usage (from the PROJECT folder):   .\build_and_run.ps1
# =====================================================================
$ErrorActionPreference = "Stop"
Set-Location -Path $PSScriptRoot

Write-Host "==> [1/4] Compiling the QuestLang compiler..." -ForegroundColor Cyan
New-Item -ItemType Directory -Force -Path build\classes | Out-Null
javac -d build\classes (Get-ChildItem src\questlang\*.java | ForEach-Object FullName)

Write-Host "==> [2/4] Compiling all sample QuestLang programs..." -ForegroundColor Cyan
java -cp build\classes questlang.CompilerMain --all

Write-Host "==> [3/4] Compiling the generated Java programs..." -ForegroundColor Cyan
New-Item -ItemType Directory -Force -Path build\gen | Out-Null
$gen = Get-ChildItem outputs\generated_java\*.java -ErrorAction SilentlyContinue
if ($gen) { javac -d build\gen ($gen | ForEach-Object FullName) }

Write-Host "==> [4/4] Running the generated programs with sample input..." -ForegroundColor Cyan
$map = @{
    "SimpleCalculator"    = "simple_calculator"
    "MultiplicationTable" = "multiplication_table"
    "StudentGrade"        = "student_grade"
    "ShoppingBill"        = "shopping_bill"
    "HeroAdventure"       = "hero_adventure"
}
New-Item -ItemType Directory -Force -Path outputs\run_results | Out-Null
foreach ($cls in $map.Keys) {
    $base = $map[$cls]
    $inp  = "samples\inputs\$base.txt"
    $out  = "outputs\run_results\$base.txt"
    if (-not (Test-Path "build\gen\$cls.class")) { continue }
    # Write a small header, then let cmd.exe feed the input file as raw bytes
    # (a PowerShell 5.1 pipe would prepend a UTF-8 BOM and break number input).
    $header = @(
        "Execution result of generated program: $cls.java",
        "Source QuestLang program: samples\valid\$base.quest",
        "Run command: java $cls < $inp",
        "============================================================",
        "PROGRAM OUTPUT:",
        "------------------------------------------------------------"
    )
    Set-Content -Path $out -Value $header -Encoding ascii
    cmd /c "java -cp build\gen $cls < `"$inp`" >> `"$out`" 2>&1"
    Write-Host "    ran $cls -> $out"
}

Write-Host "`nDone. See the outputs\ folder for tokens, compile reports," -ForegroundColor Green
Write-Host "generated Java and execution results." -ForegroundColor Green
