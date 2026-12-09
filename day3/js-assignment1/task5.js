// Task 5: Factorial of a Number
// Returns n! using a loop (0! = 1)
function factorial(n) {
  if (n < 0) return undefined; // factorial is not defined for negatives
  let result = 1;
  for (let i = 2; i <= n; i++) {
    result *= i;
  }
  return result;
}

console.log("factorial(5) =", factorial(5)); // 120
console.log("factorial(0) =", factorial(0)); // 1
