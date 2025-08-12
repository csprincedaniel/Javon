import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Transpile {
    List<String> lines;
    int idx = 0;
    PrintWriter out;

    Stack<Integer> indentStack = new Stack<>();
    List<String> functions = new ArrayList<>(); // Store functions to write later
    boolean inMainMethod = true;

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.err.println("Usage: java Transpile <source>");
            System.exit(1);
        }
        Transpile transpiler = new Transpile();
        transpiler.run(args[0]);
    }

    void run(String file) throws Exception {
        lines = Files.readAllLines(Paths.get(file));
        out = new PrintWriter(new FileWriter("execute.java"));
        
        // First pass: collect all functions
        collectFunctions();
        
        // Reset for main parsing
        idx = 0;
        indentStack.clear();
        
        writeHeader();
        indentStack.push(0);

        while (idx < lines.size()) {
            String line = lines.get(idx);
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                idx++;
                continue;
            }
            
            // Skip function definitions in main pass
            if (trimmed.startsWith("def ")) {
                skipFunction();
                continue;
            }
            
            int currIndent = leadingSpaces(line) / 4;

            // Handle else specially - it stays at same indentation as if
            if (trimmed.equals("else:")) {
                // Don't change indentation stack for else
                emitStmt(trimmed, indentStack.peek() * 4 + 8);
                idx++;
                continue;
            }

            // Close blocks if indentation decreased
            while (currIndent < indentStack.peek()) {
                indentStack.pop();
                out.println(indent(indentStack.peek() * 4 + 8) + "}");
            }

            // Open block if indentation increased
            if (currIndent > indentStack.peek()) {
                indentStack.push(currIndent);
            }

            emitStmt(trimmed, indentStack.peek() * 4 + 8);
            idx++;
        }

        // Close any remaining open blocks
        while (indentStack.size() > 1) {
            indentStack.pop();
            out.println(indent(indentStack.peek() * 4 + 8) + "}");
        }

        // Close main method
        out.println("    }");
        
        // Write all collected functions
        for (String func : functions) {
            out.println(func);
        }
        
        // Close class
        out.println("}");
        
        out.close();
        System.out.println("Wrote execute.java");
    }
    
    void collectFunctions() {
        int tempIdx = 0;
        while (tempIdx < lines.size()) {
            String line = lines.get(tempIdx);
            String trimmed = line.trim();
            if (trimmed.startsWith("def ")) {
                StringBuilder funcBuilder = new StringBuilder();
                String funcCode = parseFunctionToString(tempIdx);
                functions.add(funcCode);
                tempIdx = this.idx; // parseFunctionToString updates this.idx
            } else {
                tempIdx++;
            }
        }
    }
    
    void skipFunction() {
        idx++; // Skip def line
        while (idx < lines.size()) {
            String line = lines.get(idx);
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                idx++;
                continue;
            }
            int indent = leadingSpaces(line) / 4;
            if (indent <= 0) break; // End of function
            idx++;
        }
    }

    void writeHeader() {
        out.println("import java.util.*;");
        out.println("public class execute {");
        out.println("    public static void main(String[] args) {");
    }

    int leadingSpaces(String line) {
        int count = 0;
        for (char c : line.toCharArray()) {
            if (c != ' ') break;
            count++;
        }
        return count;
    }

    String parseFunctionToString(int startIdx) {
        this.idx = startIdx;
        String line = lines.get(idx);
        String trimmed = line.trim();
        
        Matcher m = Pattern.compile("def\\s+(\\w+)\\s*\\(([^)]*)\\)\\s*:").matcher(trimmed);
        if (!m.find()) {
            System.err.println("Invalid function definition: " + line);
            return "";
        }
        String funcName = m.group(1);
        String paramsRaw = m.group(2).trim();
        String[] params = paramsRaw.isEmpty() ? new String[0] : paramsRaw.split("\\s*,\\s*");

        StringBuilder funcBuilder = new StringBuilder();
        funcBuilder.append("    public static void ").append(funcName).append("(");
        for (int i = 0; i < params.length; i++) {
            if (i > 0) funcBuilder.append(", ");
            funcBuilder.append("String ").append(params[i]);
        }
        funcBuilder.append(") {\n");

        idx++;
        Stack<Integer> funcIndentStack = new Stack<>();
        funcIndentStack.push(1);

        while (idx < lines.size()) {
            String l = lines.get(idx);
            String trimmedLine = l.trim();
            if (trimmedLine.isEmpty() || trimmedLine.startsWith("#")) {
                idx++;
                continue;
            }

            int indent = leadingSpaces(l) / 4;
            if (indent <= 0) break;

            while (!funcIndentStack.isEmpty() && indent < funcIndentStack.peek()) {
                funcIndentStack.pop();
                if (!funcIndentStack.isEmpty()) {
                    funcBuilder.append(indent(funcIndentStack.peek() * 4 + 8)).append("}\n");
                }
            }

            if (funcIndentStack.isEmpty() || indent > funcIndentStack.peek()) {
                funcIndentStack.push(indent);
            }

            funcBuilder.append(indent(indent * 4 + 8)).append(stmtToJava(trimmedLine)).append("\n");
            idx++;
        }

        while (!funcIndentStack.isEmpty() && funcIndentStack.peek() > 0) {
            funcIndentStack.pop();
            if (!funcIndentStack.isEmpty()) {
                funcBuilder.append(indent(funcIndentStack.peek() * 4 + 8)).append("}\n");
            }
        }

        funcBuilder.append("    }");
        return funcBuilder.toString();
    }

    void emitStmt(String stmt, int indent) {
        out.println(indent(indent) + stmtToJava(stmt));
    }

    String indent(int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) sb.append(' ');
        return sb.toString();
    }

    Map<String, String> varTypes = new HashMap<>();

    String inferType(String expr) {
        expr = expr.trim();
        if (expr.matches("-?\\d+")) return "int";
        if (expr.matches("-?\\d*\\.\\d+")) return "double";
        if ((expr.startsWith("\"") && expr.endsWith("\"")) || (expr.startsWith("'") && expr.endsWith("'"))) return "String";
        if (expr.startsWith("[") && expr.endsWith("]")) return "ArrayList<String>";
        return "String";
    }

    String stmtToJava(String stmt) {
        if (stmt.startsWith("print(") && stmt.endsWith(")")) {
            String inside = stmt.substring(6, stmt.length() - 1);
            String[] args = splitArgs(inside);
            StringBuilder joined = new StringBuilder();
            for (int i = 0; i < args.length; i++) {
                if (i > 0) joined.append(" + \" \" + ");
                joined.append(exprToJava(args[i]));
            }
            return "System.out.println(" + joined.toString() + ");";
        } else if (stmt.contains("=") && !stmt.contains("==")) {
            String[] parts = stmt.split("=", 2);
            String var = parts[0].trim();
            String val = parts[1].trim();
            
            // Check if variable already exists
            if (varTypes.containsKey(var)) {
                return var + " = " + exprToJava(val) + ";";
            } else {
                String type = inferType(val);
                varTypes.put(var, type);
                return type + " " + var + " = " + exprToJava(val) + ";";
            }
        } else if (stmt.startsWith("if ") && stmt.endsWith(":")) {
            String cond = stmt.substring(3, stmt.length() - 1).trim();
            return "if (" + boolExprToJava(cond) + ") {";
        } else if (stmt.equals("else:")) {
            return "} else {";
        } else if (stmt.startsWith("elif ") && stmt.endsWith(":")) {
            String cond = stmt.substring(5, stmt.length() - 1).trim();
            return "} else if (" + boolExprToJava(cond) + ") {";
        } else if (stmt.startsWith("while ") && stmt.endsWith(":")) {
            String cond = stmt.substring(6, stmt.length() - 1).trim();
            return "while (" + boolExprToJava(cond) + ") {";
        } else if (stmt.equals("pass")) {
            return "// pass";
        } else if (stmt.equals("break")) {
            return "break;";
        } else if (stmt.equals("continue")) {
            return "continue;";
        } else if (stmt.startsWith("for ") && stmt.contains(" in ") && stmt.endsWith(":")) {
            Matcher m = Pattern.compile("for\\s+(\\w+)\\s+in\\s+range\\(([^)]*)\\)\\s*:").matcher(stmt);
            if (m.find()) {
                String var = m.group(1);
                String rangeArgs = m.group(2);
                String[] parts = rangeArgs.split(",");
                if (parts.length == 1) {
                    String end = parts[0].trim();
                    varTypes.put(var, "int");
                    return "for (int " + var + " = 0; " + var + " < " + end + "; " + var + "++) {";
                } else if (parts.length == 2) {
                    String start = parts[0].trim();
                    String end = parts[1].trim();
                    varTypes.put(var, "int");
                    return "for (int " + var + " = " + start + "; " + var + " < " + end + "; " + var + "++) {";
                } else if (parts.length == 3) {
                    String start = parts[0].trim();
                    String end = parts[1].trim();
                    String step = parts[2].trim();
                    varTypes.put(var, "int");
                    return "for (int " + var + " = " + start + "; " + var + " < " + end + "; " + var + " += " + step + ") {";
                }
            }
        }
        return exprToJava(stmt) + ";";
    }

    String boolExprToJava(String expr) {
        expr = expr.trim();
        
        // Handle logical operators
        if (expr.contains(" and ")) {
            String[] parts = expr.split(" and ");
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < parts.length; i++) {
                if (i > 0) result.append(" && ");
                result.append("(").append(boolExprToJava(parts[i].trim())).append(")");
            }
            return result.toString();
        }
        
        if (expr.contains(" or ")) {
            String[] parts = expr.split(" or ");
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < parts.length; i++) {
                if (i > 0) result.append(" || ");
                result.append("(").append(boolExprToJava(parts[i].trim())).append(")");
            }
            return result.toString();
        }
        
        if (expr.startsWith("not ")) {
            return "!(" + boolExprToJava(expr.substring(4).trim()) + ")";
        }
        
        // Handle comparison operators
        String[] ops = {"==", "!=", "<=", ">=", "<", ">"};
        for (String op : ops) {
            int opIdx = expr.indexOf(op);
            if (opIdx != -1) {
                String left = expr.substring(0, opIdx).trim();
                String right = expr.substring(opIdx + op.length()).trim();
                return exprToJava(left) + " " + op + " " + exprToJava(right);
            }
        }
        return exprToJava(expr);
    }

    String exprToJava(String expr) {
        expr = expr.trim();
        
        // Handle arithmetic expressions
        if (containsArithmeticOp(expr)) {
            return handleArithmeticExpr(expr);
        }
        
        if (expr.matches("-?\\d+")) return expr;
        if (expr.matches("-?\\d*\\.\\d+")) return expr;
        if ((expr.startsWith("\"") && expr.endsWith("\"")) || (expr.startsWith("'") && expr.endsWith("'"))) {
            return expr;
        }
        if (expr.startsWith("[") && expr.endsWith("]")) {
            String inside = expr.substring(1, expr.length() - 1).trim();
            if (inside.isEmpty()) return "new ArrayList<String>()";
            String[] items = splitArgs(inside);
            StringBuilder sb = new StringBuilder("new ArrayList<String>(Arrays.asList(");
            for (int i = 0; i < items.length; i++) {
                sb.append(exprToJava(items[i]));
                if (i < items.length - 1) sb.append(", ");
            }
            sb.append("))");
            return sb.toString();
        }
        
        // Function calls
        Matcher m = Pattern.compile("(\\w+)\\s*\\((.*)\\)").matcher(expr);
        if (m.find()) {
            String func = m.group(1);
            String argsRaw = m.group(2).trim();
            String[] args = argsRaw.isEmpty() ? new String[0] : splitArgs(argsRaw);
            StringBuilder sb = new StringBuilder(func + "(");
            for (int i = 0; i < args.length; i++) {
                if (i > 0) sb.append(", ");
                sb.append(exprToJava(args[i]));
            }
            sb.append(")");
            return sb.toString();
        }
        return expr;
    }
    
    boolean containsArithmeticOp(String expr) {
        String[] ops = {"+", "-", "*", "/", "%"};
        for (String op : ops) {
            if (expr.contains(op)) {
                return true;
            }
        }
        return false;
    }
    
    String handleArithmeticExpr(String expr) {
        // Simple handling - just return the expression as-is for arithmetic
        // This preserves the arithmetic nature rather than converting to string concatenation
        return expr;
    }

    String[] splitArgs(String args) {
        List<String> result = new ArrayList<>();
        int depth = 0;
        boolean inQuotes = false;
        char quoteChar = 0;
        StringBuilder sb = new StringBuilder();
        
        for (int i = 0; i < args.length(); i++) {
            char c = args.charAt(i);
            if (!inQuotes && (c == '"' || c == '\'')) {
                inQuotes = true;
                quoteChar = c;
            } else if (inQuotes && c == quoteChar) {
                inQuotes = false;
            }
            
            if (!inQuotes) {
                if (c == '(' || c == '[') depth++;
                else if (c == ')' || c == ']') depth--;
                else if (c == ',' && depth == 0) {
                    result.add(sb.toString().trim());
                    sb.setLength(0);
                    continue;
                }
            }
            sb.append(c);
        }
        if (sb.length() > 0) result.add(sb.toString().trim());
        return result.toArray(new String[0]);
    }
}