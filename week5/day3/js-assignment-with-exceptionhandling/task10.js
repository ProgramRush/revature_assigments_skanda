// Task 10: Inheritance - Employee and PermanentEmployee
class Employee {
  constructor(name, id, salary) {
    if (typeof name !== "string" || name.trim() === "") {
      throw new TypeError("Employee name must be a non-empty string.");
    }
    if (!Number.isFinite(id) || !Number.isFinite(salary) || salary < 0) {
      throw new RangeError("Employee ID and salary must be finite numbers, and salary cannot be negative.");
    }

    this.name = name;
    this.id = id;
    this.salary = salary;
  }

  displayDetails() {
    console.log(`Name: ${this.name}, ID: ${this.id}, Salary: ${this.salary}`);
  }
}

// PermanentEmployee inherits from Employee
class PermanentEmployee extends Employee {
  constructor(name, id, salary, bonus) {
    super(name, id, salary); // call the parent constructor
    if (!Number.isFinite(bonus) || bonus < 0) {
      throw new RangeError("Bonus must be a finite, non-negative number.");
    }
    this.bonus = bonus;
  }

  // Override: also show bonus and total salary
  displayDetails() {
    super.displayDetails();
    console.log(`Bonus: ${this.bonus}, Total Salary: ${this.salary + this.bonus}`);
  }
}

try {
  const emp = new Employee("Ravi", 1, 30000);
  const permEmp = new PermanentEmployee("Meena", 2, 50000, 8000);

  emp.displayDetails();
  console.log("---");
  permEmp.displayDetails();
} catch (error) {
  console.error("Unable to create or display employee details:", error.message);
}
