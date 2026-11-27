public class Student {
    private String rollNo;
    private String name;
    private String semester;
    private int[] marks;
    private int total;
    private double percentage;
    private String grade;
    private String result;

    public Student(String rollNo, String name, String semester, int[] marks) {
        this.rollNo = rollNo;
        this.name = name;
        this.semester = semester;
        this.marks = new int[5];
        for (int i = 0; i < 5; i++) {
            this.marks[i] = marks[i];
        }
        calculateResult();
    }

    public void calculateResult() {
        total = 0;
        boolean passedAll = true;
        for (int i = 0; i < marks.length; i++) {
            total += marks[i];
            if (marks[i] < 40) {
                passedAll = false;
            }
        }
        percentage = total / 5.0;

        if (!passedAll) {
            result = "FAIL";
            grade = "F";
        } else {
            result = "PASS";
            if (percentage >= 90) {
                grade = "A+";
            } else if (percentage >= 80) {
                grade = "A";
            } else if (percentage >= 65) {
                grade = "B";
            } else if (percentage >= 50) {
                grade = "C";
            } else {
                grade = "D";
            }
        }
    }

    public String getRollNo() {
        return rollNo;
    }

    public String getName() {
        return name;
    }

    public String getSemester() {
        return semester;
    }

    public int[] getMarks() {
        return marks;
    }

    public int getTotal() {
        return total;
    }

    public double getPercentage() {
        return percentage;
    }

    public String getGrade() {
        return grade;
    }

    public String getResult() {
        return result;
    }

    public String toFileLine() {
        return rollNo + "," + name + "," + semester + ","
                + marks[0] + "," + marks[1] + "," + marks[2] + "," + marks[3] + "," + marks[4] + ","
                + total + "," + String.format("%.2f", percentage) + "," + grade + "," + result;
    }

    public static Student fromFileLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }
        String[] parts = line.split(",");
        if (parts.length < 8) {
            return null;
        }
        String roll = parts[0].trim();
        String name = parts[1].trim();
        String sem = parts[2].trim();
        if (roll.isEmpty() || name.isEmpty() || sem.isEmpty()) {
            return null;
        }
        try {
            int[] m = new int[5];
            for (int i = 0; i < 5; i++) {
                m[i] = Integer.parseInt(parts[3 + i].trim());
                if (m[i] < 0 || m[i] > 100) {
                    return null;
                }
            }
            return new Student(roll, name, sem, m);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
