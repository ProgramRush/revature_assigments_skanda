// Task 9: Student Object
const student = {
  name: "Asha",
  rollNo: 101,
  marks: [78, 85, 92], // 3 subject marks

  // Returns the average of the marks
  getAverage() {
    let total = 0;
    for (const m of this.marks) total += m;
    return total / this.marks.length;
  }
};

console.log("Name:", student.name);
console.log("Roll No:", student.rollNo);
console.log("Marks:", student.marks);
console.log("Average:", student.getAverage().toFixed(2));
