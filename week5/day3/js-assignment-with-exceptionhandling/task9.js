// Task 9: Student Object
try {
  const student = {
    name: "Asha",
    rollNo: 101,
    marks: [78, 85, 92], // 3 subject marks

    // Returns the average of the marks
    getAverage() {
      if (!Array.isArray(this.marks) || this.marks.length === 0 || !this.marks.every(Number.isFinite)) {
        throw new TypeError("Marks must be a non-empty array of finite numbers.");
      }

      let total = 0;
      for (const m of this.marks) total += m;
      return total / this.marks.length;
    }
  };

  console.log("Name:", student.name);
  console.log("Roll No:", student.rollNo);
  console.log("Marks:", student.marks);
  console.log("Average:", student.getAverage().toFixed(2));
} catch (error) {
  console.error("Unable to display student details:", error.message);
}
