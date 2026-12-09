// Task 5: Factorial of a Number
// Returns n! using a loop (0! = 1)
function factorial(n) {
  if (!Number.isInteger(n)) {
    throw new TypeError("The factorial input must be an integer.");
  }
  if (n < 0) {
    throw new RangeError("The factorial input cannot be negative.");
  }

  let result = 1;
  for (let i = 2; i <= n; i++) {
    result *= i;
  }
  return result;
}

try {
  console.log("factorial(5) =", factorial(5)); // 120
  console.log("factorial(0) =", factorial(0)); // 1
} catch (error) {
  console.error("Unable to calculate factorial:", error.message);
}
