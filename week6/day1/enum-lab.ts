export {};

// Task 1: Default numbering
enum Direction {
    Up,
    Down,
    Left,
    Right,
}

console.log("1.", Direction.Up, Direction.Down, Direction.Left, Direction.Right);

// Task 2: Setting your own numbers
enum Priority {
  Low = 1,
  Medium,
  High,
}

enum HttpStatus {
    Ok = 200,
    NotFound = 404,
    ServerError = 500,
}

console.log("2.", Priority.Low, Priority.Medium, Priority.High, "|", HttpStatus.NotFound);

// Task 3: Reverse mapping
console.log("3.", Direction[2]);

const savedValue: number = 3;
console.log("3. Saved value", savedValue, "means:", Priority[savedValue]);

// Task 4: Using a numeric enum in a function
function isUrgent(priority: Priority): boolean {
  return priority >= Priority.High;
}

console.log("4.", isUrgent(Priority.Low), isUrgent(Priority.High));

// Task 5: A string enum
enum OrderStatus {
    Pending = "PENDING",
    Shipped = "SHIPPED",
    Delivered = "DELIVERED",
}

let status: OrderStatus = OrderStatus.Pending;
status = OrderStatus.Shipped;
console.log("5.", status);

// Task 6: A switch over a string enum
function getMessage(s: OrderStatus): string {
  switch (s) {
    case OrderStatus.Pending:
      return "Your order is being prepared";
    case OrderStatus.Shipped:
      return "Your order is on the way";
    case OrderStatus.Delivered:
      return "Your order has arrived";
  }
}

console.log("6.", getMessage(OrderStatus.Shipped));

// Task 7: Listing the values
console.log("7.", Object.values(OrderStatus));
console.log("7.", Object.keys(Direction));
console.log("7.", Object.keys(Direction).filter((key) => isNaN(Number(key))));

// Task 8: Checking a plain string
function toOrderStatus(input: string): OrderStatus | undefined {
  return Object.values(OrderStatus).find((value) => value === input);
}

console.log("8.", toOrderStatus("DELIVERED"), toOrderStatus("LOST"));

/*
 * Think about it: numeric or string enum?
 *
 * Numeric enum: when the values have an order or are real numeric codes.
 * In Task 4, priority >= Priority.High works because the members are numbers.
 * HTTP status codes are also naturally numeric. Reverse mapping (Task 3) can
 * turn a stored number back into its name. The downside is that a log or API
 * response shows only 3, which means little without the enum definition.
 *
 * String enum: when the value will be read in logs, API responses or a
 * database. "SHIPPED" is clear on its own, and adding or reordering members
 * does not change the existing values. There is no reverse mapping, and a
 * plain string must be checked before use (Task 8).
 */