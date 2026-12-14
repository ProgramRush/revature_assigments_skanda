export {};

// Task 1: A basic class
class Book {
    title: string;
    author: string;

    constructor(title: string, author: string) {
    this.title = title;
    this.author = author;
    }

    getInfo(): string {
        return `${this.title} by ${this.author}`;
    }
}

const book = new Book("Typescript basics", "Asha");
console.log("1.", book.getInfo());

// Task 2: Access modifiers and readonly
class LibaryMember {
    readonly memberId : string;
    private borrowedCount = 0;

    constructor(memberId: string) {
    this.memberId = memberId;
    }

    borrow(): void {
        if (this.borrowedCount >= 3) {
            console.log("2. Limit reached: you can borrow only 3 books");
            return;
        }
        this.borrowedCount++;
    }

    getBorrowedCount() : number {
        return this.borrowedCount;
    }
}

const member = new LibaryMember("M-101");
member.borrow();
member.borrow();
member.borrow();
member.borrow();
console.log("2.", member.memberId, "has borrowed", member.getBorrowedCount());

// member.memberId = "M-102";
// Error: Cannot assign to 'memberId' because it is a read-only property.

// console.log(member.borrowedCount);
// Error: Property 'borrowedCount' is private and only accessible within class 'LibraryMember'.

// Task 3: Parameter properties
class Laptop {
    constructor(public brand: string, private price: number) {}

    priceAfterDiscount(percent: number): number {
        return this.price - (this.price * percent) / 100;
    }
}

const laptop = new Laptop("Dell", 50000);
console.log("3.", `${laptop.brand} after 10% discount: ${laptop.priceAfterDiscount(10)}`);

// Task 4: Getters and setters
class Result {
    private _score = 0;

    set score(value: number) {
        if (value < 0 || value > 100) {
            console.log(`4. Invalid score: ${value}`);
            return;
        }
        this._score = value;
    }

    get grade(): string {
        if (this._score >= 90) return "A";
        if (this._score >= 75) return "B";
        if (this._score >= 50) return "C";
        return "F";
    }
}

const result = new Result();
result.score = 120;
result.score = 82;
console.log("4. Grade:", result.grade);

// Task 5: Static members
class IdGenerator {
    static nextId = 1;
    static generate(): string {
        return `EMP-${IdGenerator.nextId++}`;
    }
}
console.log("5.", IdGenerator.generate(), IdGenerator.generate(), IdGenerator.generate());

// Task 6: Inheritance with extends and super
class Employee {
    constructor(public name: string, public salary: number) {}

    describe(): string {
        return `${this.name} earns ₹${this.salary}`;
    }
}

class Manager extends Employee {
    constructor(name: string, salary: number, public teamSize: number) {
        super(name, salary);
    }

    override describe(): string {
        return `${super.describe()} and manages ${this.teamSize} people`;
    }
}

console.log("6.", new Employee("Ravi", 40000).describe());
console.log("6.", new Manager("Meera", 90000, 5).describe());

// Task 7: Abstract classes
abstract class Vehicle {
    constructor(public name: string) {}

    abstract wheels(): number;

    info() : string {
        return `${this.name} has ${this.wheels()} wheels`;
    }
}

class Car extends Vehicle {
    override wheels(): number {
        return 4;
    }
}

class Bike extends Vehicle {
    override wheels(): number {
        return 2;
    }
}

const vehicles: Vehicle[] = [new Car("Swift"), new Bike("Pulsar")];

for (const vehicle of vehicles) {
  console.log("7.", vehicle.info());
}

// new Vehicle("Test");
// Error: Cannot create an instance of an abstract class.

// Task 8: Implementing an interface
interface Payable {
    pay(amount: number): string;
}

class UpiPayment implements Payable {
    constructor(private upiID : string) {}
    
    pay(amount: number): string {
        return `Paid ₹${amount} using UPI (${this.upiID})`;
    }
}

class CardPayment implements Payable {
    constructor(private lastFourDigits: string) {}

    pay(amount: number): string {
        return `Paid ₹${amount} using card ending ${this.lastFourDigits}`;
    }
}

const payments: Payable[] = [new UpiPayment("asha@okbank"), new CardPayment("4321")];
for (const payment of payments) {
    console.log("8.", payment.pay(500));
}

/*
 * Think about it: abstract class vs interface
 *
 * An abstract class can contain real code (fields, a constructor and finished
 * methods such as info()) as well as abstract methods that subclasses must
 * write. An interface only describes what a class must have; it contains no
 * code and does not exist when the program runs.
 *
 * A class can extend only one class (abstract or not), but it can implement
 * many interfaces. Use an abstract class to share code between related
 * classes, and an interface to give a common shape to any classes.
 */
