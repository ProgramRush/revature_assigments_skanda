// Task 4: Grade Calculator
try {
  const marks = 82; // expected range: 0-100
  let grade;

  if (!Number.isFinite(marks)) {
    throw new TypeError("Marks must be a finite number.");
  }

  if (marks < 0 || marks > 100) {
    grade = "Invalid marks";
  } else if (marks >= 90) {
    grade = "A";
  } else if (marks >= 75) {
    grade = "B";
  } else if (marks >= 50) {
    grade = "C";
  } else {
    grade = "Fail";
  }


  console.log("Marks:", marks);
  console.log("Grade:", grade);
} catch (error) {
  console.error("Unable to calculate the grade:", error.message);
}
