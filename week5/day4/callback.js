function addition(a, b) {
  return a + b;
}

function subtraction(a, b) {
  return a - b;
}

function multiplication(a, b) {
  return a * b;
}

function division(a, b) {
  if (b === 0) {
    throw new RangeError("Cannot divide by zero.");
  }

  return a / b;
}

function calculator(a, b, operation) {
  if (!Number.isFinite(a) || !Number.isFinite(b)) {
    throw new TypeError("Both operands must be finite numbers.");
  }

  if (typeof operation !== "function") {
    throw new TypeError("Operation must be a callback function.");
  }

  return operation(a, b);
}

console.log("Addition:", calculator(20, 10, addition));
console.log("Subtraction:", calculator(20, 10, subtraction));
console.log("Multiplication:", calculator(20, 10, multiplication));
console.log("Division:", calculator(20, 10, division));

if (typeof module !== "undefined" && module.exports) {
  module.exports = {
    addition,
    subtraction,
    multiplication,
    division,
    calculator,
  };
}
