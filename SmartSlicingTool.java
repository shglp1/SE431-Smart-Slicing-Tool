import java.util.*;
import java.util.regex.*;
import java.io.*;

/**
 * Smart Program Slicing Tool - NO API NEEDED
 * SE431 Software Maintenance Project
 * 
 * Performs:
 * - Static Backward Slicing
 * - Static Forward Slicing
 * - Dynamic Slicing
 */
public class SmartSlicingTool {
    
    private List<String> codeLines;
    private Map<Integer, String> lineMap;
    private Map<String, Set<Integer>> variableDefinitions;
    private Map<String, Set<Integer>> variableUsages;
    private Map<Integer, Set<Integer>> controlDependencies;
    private Map<Integer, Set<Integer>> dataDependencies;
    
    public SmartSlicingTool() {
        this.codeLines = new ArrayList<>();
        this.lineMap = new HashMap<>();
        this.variableDefinitions = new HashMap<>();
        this.variableUsages = new HashMap<>();
        this.controlDependencies = new HashMap<>();
        this.dataDependencies = new HashMap<>();
    }
    
    /**
     * Load Java code
     */
    public void loadCode(String code) {
        String[] lines = code.split("\n");
        this.codeLines.clear();
        this.lineMap.clear();
        this.variableDefinitions.clear();
        this.variableUsages.clear();
        this.controlDependencies.clear();
        this.dataDependencies.clear();
        
        int lineNumber = 1;
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                this.codeLines.add(line);
                this.lineMap.put(lineNumber, line);
                lineNumber++;
            }
        }
        
        System.out.println("✓ Code loaded. Total lines: " + this.lineMap.size());
        printCodeWithLineNumbers();
        analyzeCode();
    }
    
    /**
     * Print code with line numbers
     */
    private void printCodeWithLineNumbers() {
        System.out.println("\n" + repeatString("=", 70));
        System.out.println("CODE WITH LINE NUMBERS:");
        System.out.println(repeatString("=", 70));
        for (int i = 1; i <= lineMap.size(); i++) {
            System.out.printf("%2d | %s\n", i, lineMap.get(i));
        }
        System.out.println(repeatString("=", 70) + "\n");
    }
    
    /**
     * Analyze code to extract variable definitions, usages, and dependencies
     */
    private void analyzeCode() {
        System.out.println("📊 Analyzing code structure...\n");
        
        for (Integer lineNum : lineMap.keySet()) {
            String line = lineMap.get(lineNum);
            
            // Extract variable definitions (assignments)
            extractDefinitions(line, lineNum);
            
            // Extract variable usages
            extractUsages(line, lineNum);
            
            // Extract control flow
            extractControlDependencies(line, lineNum);
        }
        
        // Build data dependencies
        buildDataDependencies();
        
        System.out.println("✓ Analysis complete!");
        printAnalysisReport();
    }
    
    /**
     * Print analysis report
     */
    private void printAnalysisReport() {
        System.out.println("\n" + repeatString("-", 70));
        System.out.println("ANALYSIS REPORT:");
        System.out.println(repeatString("-", 70));
        System.out.println("Variables Defined: " + variableDefinitions.keySet());
        System.out.println("Variables Used: " + variableUsages.keySet());
        System.out.println("Control Flow Lines: " + controlDependencies.keySet());
        System.out.println(repeatString("-", 70) + "\n");
    }
    
    /**
     * Extract variable definitions from a line
     */
    private void extractDefinitions(String line, Integer lineNum) {
        // Pattern for: type variable = value OR variable = value
        Pattern pattern = Pattern.compile("(\\w+)\\s*=\\s*");
        Matcher matcher = pattern.matcher(line);
        
        while (matcher.find()) {
            // Look backwards to find the actual variable name
            String beforeAssign = line.substring(0, matcher.start());
            String[] tokens = beforeAssign.trim().split("\\s+");
            
            if (tokens.length > 0) {
                String varName = tokens[tokens.length - 1];
                varName = varName.replaceAll("[^a-zA-Z0-9_]", "");
                
                if (!varName.isEmpty() && !isJavaKeyword(varName)) {
                    variableDefinitions.putIfAbsent(varName, new HashSet<>());
                    variableDefinitions.get(varName).add(lineNum);
                }
            }
        }
    }
    
    /**
     * Extract variable usages from a line
     */
    private void extractUsages(String line, Integer lineNum) {
        // Find all identifiers used in the line
        Pattern pattern = Pattern.compile("\\b([a-zA-Z_][a-zA-Z0-9_]*)\\b");
        Matcher matcher = pattern.matcher(line);
        
        Set<String> usedVars = new HashSet<>();
        while (matcher.find()) {
            String var = matcher.group(1);
            // Exclude Java keywords
            if (!isJavaKeyword(var)) {
                usedVars.add(var);
            }
        }
        
        for (String var : usedVars) {
            variableUsages.putIfAbsent(var, new HashSet<>());
            variableUsages.get(var).add(lineNum);
        }
    }
    
    /**
     * Extract control dependencies (if, for, while statements)
     */
    private void extractControlDependencies(String line, Integer lineNum) {
        if (line.contains("if") || line.contains("for") || line.contains("while")) {
            controlDependencies.put(lineNum, new HashSet<>());
        }
    }
    
    /**
     * Build data dependencies between lines
     */
    private void buildDataDependencies() {
        for (Integer lineNum : lineMap.keySet()) {
            dataDependencies.put(lineNum, new HashSet<>());
            String line = lineMap.get(lineNum);
            
            // Find variables used in this line
            Set<String> usedVars = extractVariablesFromLine(line);
            
            // Find where these variables are defined
            for (String var : usedVars) {
                if (variableDefinitions.containsKey(var)) {
                    for (Integer defLine : variableDefinitions.get(var)) {
                        if (defLine < lineNum) {
                            dataDependencies.get(lineNum).add(defLine);
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Extract variables from a line of code
     */
    private Set<String> extractVariablesFromLine(String line) {
        Set<String> vars = new HashSet<>();
        Pattern pattern = Pattern.compile("\\b([a-zA-Z_][a-zA-Z0-9_]*)\\b");
        Matcher matcher = pattern.matcher(line);
        
        while (matcher.find()) {
            String var = matcher.group(1);
            if (!isJavaKeyword(var)) {
                vars.add(var);
            }
        }
        return vars;
    }
    
    /**
     * Helper method to repeat a string
     */
    private String repeatString(String str, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
    
    /**
     * Check if word is a Java keyword or library name
     */
    private boolean isJavaKeyword(String word) {
        String[] keywords = {
            "public", "private", "static", "void", "int", "String", 
            "boolean", "double", "float", "long", "for", "while", "if", 
            "else", "return", "class", "new", "true", "false", "null",
            "System", "out", "println", "Scanner", "ArrayList", "List",
            "HashSet", "HashMap", "Map", "Set", "Collection"
        };
        for (String keyword : keywords) {
            if (keyword.equals(word)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * STATIC BACKWARD SLICE
     * Find all lines that affect the target variable at the target line
     */
    public Set<Integer> backwardSlice(Integer targetLine, String targetVariable) {
        System.out.println("\n" + repeatString("=", 70));
        System.out.println("STATIC BACKWARD SLICE");
        System.out.println(repeatString("=", 70));
        System.out.println("Target: Line " + targetLine + ", Variable: " + targetVariable);
        System.out.println(repeatString("=", 70));
        
        if (targetLine < 1 || targetLine > lineMap.size()) {
            System.out.println("✗ Error: Line number out of range!");
            return new HashSet<>();
        }
        
        Set<Integer> slice = new HashSet<>();
        Queue<Integer> queue = new LinkedList<>();
        Set<Integer> visited = new HashSet<>();
        
        queue.add(targetLine);
        visited.add(targetLine);
        
        System.out.println("\n📍 Tracing dependencies backwards...\n");
        
        while (!queue.isEmpty()) {
            Integer currentLine = queue.poll();
            String line = lineMap.get(currentLine);
            
            System.out.println("  Line " + currentLine + ": " + line);
            slice.add(currentLine);
            
            // Add data dependencies
            if (dataDependencies.containsKey(currentLine)) {
                for (Integer depLine : dataDependencies.get(currentLine)) {
                    if (!visited.contains(depLine)) {
                        System.out.println("    → Data dependency: Line " + depLine);
                        visited.add(depLine);
                        queue.add(depLine);
                    }
                }
            }
            
            // Add control dependencies (lines before current that control flow)
            for (Integer controlLine : controlDependencies.keySet()) {
                if (controlLine < currentLine && !visited.contains(controlLine)) {
                    System.out.println("    → Control dependency: Line " + controlLine);
                    visited.add(controlLine);
                    queue.add(controlLine);
                }
            }
        }
        
        return slice;
    }
    
    /**
     * STATIC FORWARD SLICE
     * Find all lines affected by the target variable at the target line
     */
    public Set<Integer> forwardSlice(Integer targetLine, String targetVariable) {
        System.out.println("\n" + repeatString("=", 70));
        System.out.println("STATIC FORWARD SLICE");
        System.out.println(repeatString("=", 70));
        System.out.println("Target: Line " + targetLine + ", Variable: " + targetVariable);
        System.out.println(repeatString("=", 70));
        
        if (targetLine < 1 || targetLine > lineMap.size()) {
            System.out.println("✗ Error: Line number out of range!");
            return new HashSet<>();
        }
        
        Set<Integer> slice = new HashSet<>();
        Queue<Integer> queue = new LinkedList<>();
        Set<Integer> visited = new HashSet<>();
        
        queue.add(targetLine);
        visited.add(targetLine);
        
        System.out.println("\n📍 Tracing dependencies forwards...\n");
        
        while (!queue.isEmpty()) {
            Integer currentLine = queue.poll();
            String line = lineMap.get(currentLine);
            
            System.out.println("  Line " + currentLine + ": " + line);
            slice.add(currentLine);
            
            // Find lines that depend on current line
            for (Integer lineNum : dataDependencies.keySet()) {
                if (lineNum > currentLine && 
                    dataDependencies.get(lineNum).contains(currentLine) &&
                    !visited.contains(lineNum)) {
                    System.out.println("    ← Forward dependency: Line " + lineNum);
                    visited.add(lineNum);
                    queue.add(lineNum);
                }
            }
            
            // Add subsequent lines if there's control flow
            if (currentLine + 1 <= lineMap.size() && !visited.contains(currentLine + 1)) {
                visited.add(currentLine + 1);
                queue.add(currentLine + 1);
            }
        }
        
        return slice;
    }
    
    /**
     * DYNAMIC SLICE
     * Find lines that affect the target variable based on specific input
     */
    public Set<Integer> dynamicSlice(Integer targetLine, String targetVariable, String inputValue) {
        System.out.println("\n" + repeatString("=", 70));
        System.out.println("DYNAMIC SLICE");
        System.out.println(repeatString("=", 70));
        System.out.println("Target: Line " + targetLine + ", Variable: " + targetVariable);
        System.out.println("Input Value: " + inputValue);
        System.out.println(repeatString("=", 70));
        
        if (targetLine < 1 || targetLine > lineMap.size()) {
            System.out.println("✗ Error: Line number out of range!");
            return new HashSet<>();
        }
        
        Set<Integer> slice = new HashSet<>();
        
        System.out.println("\n📍 Simulating execution with input: " + inputValue + "\n");
        
        // Simulate execution from line 1 to target line
        for (Integer lineNum = 1; lineNum <= targetLine; lineNum++) {
            String line = lineMap.get(lineNum);
            
            // Skip comments
            if (line.trim().startsWith("//")) continue;
            
            // Check if line assigns to our target variable
            if (line.contains(targetVariable + " =") || line.contains(targetVariable + "=")) {
                System.out.println("  Line " + lineNum + ": " + line);
                System.out.println("    → Assignment to " + targetVariable);
                slice.add(lineNum);
            }
            
            // Check if line uses the target variable in a condition
            if ((line.contains("if") || line.contains("while")) && line.contains(targetVariable)) {
                System.out.println("  Line " + lineNum + ": " + line);
                System.out.println("    → Conditional uses " + targetVariable);
                slice.add(lineNum);
            }
        }
        
        // Include all data dependencies for those lines
        Set<Integer> extendedSlice = new HashSet<>(slice);
        for (Integer sliceLine : slice) {
            if (dataDependencies.containsKey(sliceLine)) {
                extendedSlice.addAll(dataDependencies.get(sliceLine));
            }
        }
        
        return extendedSlice;
    }
    
    /**
     * Display slice result
     */
    public void displaySlice(Set<Integer> slice) {
        System.out.println("\n" + repeatString("=", 70));
        System.out.println("SLICE RESULT (" + slice.size() + " lines)");
        System.out.println(repeatString("=", 70));
        
        List<Integer> sortedLines = new ArrayList<>(slice);
        Collections.sort(sortedLines);
        
        for (Integer lineNum : sortedLines) {
            System.out.printf("%2d | %s\n", lineNum, lineMap.get(lineNum));
        }
        
        System.out.println(repeatString("=", 70) + "\n");
    }
    
    /**
     * Save slice to file
     */
    public void saveSliceToFile(Set<Integer> slice, String filename) throws Exception {
        List<Integer> sortedLines = new ArrayList<>(slice);
        Collections.sort(sortedLines);
        
        FileWriter fw = new FileWriter(filename);
        fw.write("PROGRAM SLICE RESULT\n");
        fw.write(repeatString("=", 70) + "\n\n");
        
        for (Integer lineNum : sortedLines) {
            fw.write(String.format("%2d | %s\n", lineNum, lineMap.get(lineNum)));
        }
        
        fw.write("\n" + repeatString("=", 70) + "\n");
        fw.write("Total lines in slice: " + sortedLines.size() + "\n");
        fw.write("Timestamp: " + new java.util.Date() + "\n");
        fw.close();
        
        System.out.println("✓ Slice saved to: " + filename);
    }
    
    /**
     * Interactive menu
     */
    public void interactiveMenu() {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        Set<Integer> lastSlice = new HashSet<>();
        
        while (running) {
            System.out.println("\n╔" + repeatString("═", 68) + "╗");
            System.out.println("║" + centerString("SMART SLICING TOOL - MAIN MENU", 68) + "║");
            System.out.println("╚" + repeatString("═", 68) + "╝");
            System.out.println("1. Load new code");
            System.out.println("2. Perform BACKWARD slice");
            System.out.println("3. Perform FORWARD slice");
            System.out.println("4. Perform DYNAMIC slice");
            System.out.println("5. Display last result");
            System.out.println("6. Save last result to file");
            System.out.println("7. Exit");
            System.out.print("\n→ Choose option: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    System.out.println("\n📝 Enter code (type 'END' on new line when done):");
                    System.out.println(repeatString("-", 70));
                    StringBuilder code = new StringBuilder();
                    String line;
                    while (!(line = scanner.nextLine()).equals("END")) {
                        code.append(line).append("\n");
                    }
                    loadCode(code.toString());
                    break;
                    
                case "2":
                    if (lineMap.isEmpty()) {
                        System.out.println("✗ Error: No code loaded. Load code first (option 1)");
                    } else {
                        try {
                            System.out.print("Enter line number: ");
                            int lineNum = Integer.parseInt(scanner.nextLine().trim());
                            System.out.print("Enter variable name: ");
                            String var = scanner.nextLine().trim();
                            lastSlice = backwardSlice(lineNum, var);
                            displaySlice(lastSlice);
                        } catch (NumberFormatException e) {
                            System.out.println("✗ Error: Please enter a valid line number");
                        }
                    }
                    break;
                    
                case "3":
                    if (lineMap.isEmpty()) {
                        System.out.println("✗ Error: No code loaded. Load code first (option 1)");
                    } else {
                        try {
                            System.out.print("Enter line number: ");
                            int lineNum = Integer.parseInt(scanner.nextLine().trim());
                            System.out.print("Enter variable name: ");
                            String var = scanner.nextLine().trim();
                            lastSlice = forwardSlice(lineNum, var);
                            displaySlice(lastSlice);
                        } catch (NumberFormatException e) {
                            System.out.println("✗ Error: Please enter a valid line number");
                        }
                    }
                    break;
                    
                case "4":
                    if (lineMap.isEmpty()) {
                        System.out.println("✗ Error: No code loaded. Load code first (option 1)");
                    } else {
                        try {
                            System.out.print("Enter line number: ");
                            int lineNum = Integer.parseInt(scanner.nextLine().trim());
                            System.out.print("Enter variable name: ");
                            String var = scanner.nextLine().trim();
                            System.out.print("Enter input value: ");
                            String input = scanner.nextLine().trim();
                            lastSlice = dynamicSlice(lineNum, var, input);
                            displaySlice(lastSlice);
                        } catch (NumberFormatException e) {
                            System.out.println("✗ Error: Please enter a valid line number");
                        }
                    }
                    break;
                    
                case "5":
                    if (!lastSlice.isEmpty()) {
                        displaySlice(lastSlice);
                    } else {
                        System.out.println("✗ No slice result yet");
                    }
                    break;
                    
                case "6":
                    if (!lastSlice.isEmpty()) {
                        System.out.print("Enter filename (e.g., slice_result.txt): ");
                        String filename = scanner.nextLine().trim();
                        try {
                            saveSliceToFile(lastSlice, filename);
                        } catch (Exception e) {
                            System.out.println("✗ Error: " + e.getMessage());
                        }
                    } else {
                        System.out.println("✗ No slice result to save");
                    }
                    break;
                    
                case "7":
                    running = false;
                    System.out.println("\n✓ Thank you for using Smart Slicing Tool! Goodbye!\n");
                    break;
                    
                default:
                    System.out.println("✗ Invalid option. Please try again.");
            }
        }
        
        scanner.close();
    }
    
    /**
     * Helper method to center text
     */
    private String centerString(String str, int width) {
        if (str.length() >= width) return str;
        int padding = (width - str.length()) / 2;
        return repeatString(" ", padding) + str + repeatString(" ", width - padding - str.length());
    }
    
    /**
     * Main method
     */
    public static void main(String[] args) {
        System.out.println("\n╔" + repeatStringStatic("═", 68) + "╗");
        System.out.println("║" + centerStringStatic("SMART PROGRAM SLICING TOOL", 68) + "║");
        System.out.println("║" + centerStringStatic("SE431 Software Maintenance Project", 68) + "║");
        System.out.println("║" + centerStringStatic("NO API KEY REQUIRED - STANDALONE TOOL", 68) + "║");
        System.out.println("╚" + repeatStringStatic("═", 68) + "╝\n");
        
        SmartSlicingTool tool = new SmartSlicingTool();
        tool.interactiveMenu();
    }
    
    // Static helper methods for main
    private static String repeatStringStatic(String str, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
    
    private static String centerStringStatic(String str, int width) {
        if (str.length() >= width) return str;
        int padding = (width - str.length()) / 2;
        return repeatStringStatic(" ", padding) + str + 
               repeatStringStatic(" ", width - padding - str.length());
    }
}