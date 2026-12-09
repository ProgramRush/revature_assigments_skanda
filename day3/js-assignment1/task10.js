// Task 10: Inheritance - Employee and PermanentEmployee
class Employee {
  constructor(name, id, salary) {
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
    this.bonus = bonus;
  }

  // Override: also show bonus and total salary
  displayDetails() {
    super.displayDetails();
    console.log(`Bonus: ${this.bonus}, Total Salary: ${this.salary + this.bonus}`);
  }
}

const emp = new Employee("Ravi", 1, 30000);
const permEmp = new PermanentEmployee("Meena", 2, 50000, 8000);

emp.displayDetails();
console.log("---");
permEmp.displayDetails();
