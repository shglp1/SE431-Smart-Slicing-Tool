# Smart Program Slicing Tool
## SE431 Software Maintenance and Evolution Project

**Disclaimer**: NO API KEY REQUIRED - Completely Standalone!

### 📋 Overview
A Java-based program slicing tool that performs:
- **Static Backward Slicing** - Find which lines affect a variable
- **Static Forward Slicing** - Find which lines are affected by a variable
- **Dynamic Slicing** - Simulate execution with specific inputs

### 🚀 Quick Start

#### Compile
```bash
javac SmartSlicingTool.java
```

#### Run
```bash
java SmartSlicingTool
```

### 💡 Features
✅ NO API KEY needed
✅ Standalone tool
✅ Analyzes Java code
✅ Interactive menu
✅ Save results to file
✅ Automatic dependency detection

### 📖 How to Use

1. **Start the program**
```bash
   java SmartSlicingTool
```

2. **Load Code** (Option 1)
   - Choose option 1
   - Paste your Java code
   - Type "END" when done

3. **Perform Slicing** (Options 2-4)
   - **Backward Slice**: Shows lines that AFFECT your variable
   - **Forward Slice**: Shows lines AFFECTED BY your variable
   - **Dynamic Slice**: Simulates execution with input value

4. **View Results**
   - Display on screen
   - Save to file (Option 6)

### 📝 Example
```java
public void addStudent(Scanner scanner) {
    String name = readValidName(scanner);
    GradesEnum grade = readGrade(scanner);
    Student student = new Student(name, grade);
    students.add(student);
}
```

**Backward Slice** (Line 5, Variable: student):
```
2 | String name = readValidName(scanner);
3 | GradesEnum grade = readGrade(scanner);
4 | Student student = new Student(name, grade);
5 | students.add(student);
```

### 🛠️ Requirements
- Java 8 or higher
- No external libraries needed

### 📚 Project Details
- **Course**: SE431 - Software Maintenance and Evolution
- **University**: University of Prince Mugrin
- **Semester**: Fall 2025

### 👥 Team
- Salem
- Ammar
- Saifudin
- Malik

### 📄 License
Educational Purpose - SE431 Project

### 📞 Support
For issues or improvements, please contact the team.

---

**Last Updated**: December 2025
```

---

### **Step 5: Create .gitignore**

Create a file named `.gitignore`:
```
# Compiled Java files
*.class

# IDE
.idea/
.vscode/
*.swp
*.swo
*~

# OS
.DS_Store
Thumbs.db

# Output files
*.txt
*.log